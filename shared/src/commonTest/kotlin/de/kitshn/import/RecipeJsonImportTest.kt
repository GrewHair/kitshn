package de.kitshn.import

import de.kitshn.ui.dialog.recipe.import.findRecipeJson
import de.kitshn.ui.dialog.recipe.import.rewriteIngredient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class RecipeJsonImportTest {

    @Test
    fun rewritesLinesForTandoorsParser() {
        listOf(
            "2 ст. л. рисового уксуса" to "2 ст.л. рисового уксуса",
            "Соль — 0.5 ч. л." to "0.5 ч.л. Соль",
            "Гречневая крупа — 1,5 мультистакана" to "1,5 мультистакана Гречневая крупа",
            "Свинина (лопатка или шея) — 400 г" to "400 г Свинина (лопатка или шея)",
            "Зеленый лук — 100-150 г (большой пучок)" to "100-150 г Зеленый лук (большой пучок)",
            "Сметана — 200 г для заливки" to "200 г Сметана (для заливки)",
            "Яйца — 3" to "3 шт. Яйца",
            "Соль — по вкусу" to "Соль, по вкусу",
            "черный перец по вкусу" to "черный перец, по вкусу",
            "Растительное масло для смазывания формы" to "Растительное масло, для смазывания формы",
            "150 г креветки, очищенные" to "150 г креветки, очищенные",
            "1 ст лимонного сока" to "1 ст лимонного сока"
        ).forEach { (line, expected) -> assertEquals(expected, rewriteIngredient(line)) }
    }

    @Test
    fun findsJsonInsideChatAnswer() {
        assertNotNull(findRecipeJson("Вот рецепт:\n```json\n{\"recipeInstructions\": []}\n```\nПриятного аппетита!"))
        assertNull(findRecipeJson("Смешать {всё} и подать"))
        assertNull(findRecipeJson("Просто текст"))
    }
}
