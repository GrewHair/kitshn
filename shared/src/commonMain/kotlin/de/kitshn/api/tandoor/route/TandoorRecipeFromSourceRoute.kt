package de.kitshn.api.tandoor.route

import de.kitshn.api.tandoor.TandoorClient
import de.kitshn.api.tandoor.model.recipe.TandoorRecipeFromSource
import de.kitshn.api.tandoor.postObject
import de.kitshn.util.json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement

class TandoorRecipeFromSourceRoute(client: TandoorClient) : TandoorBaseRoute(client) {

    suspend fun fetch(url: String) = fetch(url = url, data = "")

    /** Imports a schema.org recipe given as JSON or HTML. */
    suspend fun fetchData(data: String) = fetch(url = "", data = data)

    private suspend fun fetch(url: String, data: String): TandoorRecipeFromSource {
        val data = buildJsonObject {
            put("url", JsonPrimitive(url))
            put("data", JsonPrimitive(data))
        }

        val recipeFromSource = json.decodeFromJsonElement<TandoorRecipeFromSource>(
            client.postObject(
                "/recipe-from-source/",
                data
            )
        )
        recipeFromSource.client = client
        return recipeFromSource
    }

}