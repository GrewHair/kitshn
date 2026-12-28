package de.kitshn.ui.dialog.recipe.import

import de.kitshn.api.tandoor.TandoorClient
import de.kitshn.api.tandoor.model.recipe.TandoorRecipeFromSource
import de.kitshn.api.tandoor.model.recipe.TandoorRecipeFromSourceUnit
import de.kitshn.util.json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject

/** The schema.org recipe inside a pasted chat answer, or null if there is none. */
fun findRecipeJson(text: String): JsonObject? {
    val start = text.indexOf('{')
    val end = text.lastIndexOf('}')
    if(start == -1 || end < start) return null

    return runCatching { json.parseToJsonElement(text.substring(start, end + 1)).jsonObject }
        .getOrNull()
        ?.takeIf { it["recipeInstructions"] is JsonArray }
}

/**
 * Imports a recipe without AI. The steps may have lists of "ingredients" of their own:
 * Tandoor only reads the one list of the whole recipe, so they are sent as that list,
 * and put back into their steps afterwards.
 */
suspend fun importRecipeJson(client: TandoorClient, recipe: JsonObject): TandoorRecipeFromSource {
    val recipeSteps = (recipe["recipeInstructions"] as JsonArray)
        .flatMap { ((it as? JsonObject)?.get("itemListElement") as? JsonArray) ?: listOf(it) } // sections
    val linesPerStep = recipeSteps.map { (it as? JsonObject)?.get("ingredients").toLines() }
    val isSorted = linesPerStep.any { it.isNotEmpty() }
    val lines = if(isSorted) linesPerStep.flatten() else recipe["recipeIngredient"].toLines()

    val response = client.recipeFromSource.fetchData(
        JsonObject(
            recipe.filterKeys { it != "image" } + // chat assistants make image addresses up
                    ("recipeIngredient" to JsonArray(lines.map { JsonPrimitive(it) })) +
                    // Tandoor would make a separate step of every name
                    ("recipeInstructions" to JsonArray(recipeSteps.map { (it as? JsonObject)?.minus("name")?.let(::JsonObject) ?: it }))
        ).toString()
    )

    val result = response.recipe ?: return response
    val ingredients = result.steps.flatMap { it.ingredients }.map {
        it.copy(unit = it.unit?.let { unit -> TandoorRecipeFromSourceUnit(unit.name.replace(".л.", ". л.")) })
    }

    // names and lists can only be put back if nothing was dropped or merged on the way
    val sameSteps = result.steps.size == recipeSteps.size
    val putBack = isSorted && sameSteps && ingredients.size == lines.size
    val steps = result.steps.mapIndexed { index, step ->
        step.copy(
            name = ((recipeSteps.getOrNull(index) as? JsonObject)?.get("name") as? JsonPrimitive)
                ?.contentOrNull.takeIf { sameSteps }.orEmpty().take(128),
            ingredients = if(putBack) {
                val from = linesPerStep.take(index).sumOf { it.size }
                ingredients.subList(from, from + linesPerStep[index].size)
            } else {
                if(index == 0) ingredients else listOf()
            }
        )
    }

    return response.copy(recipe = result.copy(steps = steps))
}

private fun JsonElement?.toLines() =
    (this as? JsonArray).orEmpty()
        .mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
        .filter { it.isNotBlank() }
        .map { rewriteIngredient(it) }

private val SPOON = Regex("(?<![а-яё])(ст|ч|дес)\\.?\\s*л(\\.|(?![а-яё]))", RegexOption.IGNORE_CASE)
private val AMOUNT_LAST =
    Regex("^(\\D.*?)\\s+[—–-]\\s+(\\d[\\d.,/–-]*)\\s*([^\\s(,]*)\\s*(.*)$")
private val NO_AMOUNT = Regex("^(\\D.*?)[\\s,—–-]+(по вкусу|для .*)$", RegexOption.IGNORE_CASE)

/** Words a line the way Tandoor's parser understands it: "Соль — 1 ч. л." -> "1 ч.л. Соль". */
internal fun rewriteIngredient(line: String): String {
    val text = line.trim().replace(SPOON, "$1.л.")

    AMOUNT_LAST.find(text)?.let {
        val (food, amount, unit, note) = it.destructured
        return listOf(
            amount,
            unit.ifEmpty { "шт." },
            food,
            if(note.isEmpty() || note.startsWith("(")) note else "($note)"
        ).filter { part -> part.isNotEmpty() }.joinToString(" ")
    }

    return NO_AMOUNT.replace(text, "$1, $2")
}
