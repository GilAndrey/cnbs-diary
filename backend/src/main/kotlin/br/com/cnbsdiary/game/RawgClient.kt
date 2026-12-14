package br.com.cnbsdiary.game

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

data class ExternalGame(val id: Long, val name: String, val image: String?, val released: String?)

interface GameCatalogProvider {
    fun search(query: String): List<ExternalGame>
}

@Component
class RawgClient(@Value("\${rawg.api-key}") private val apiKey: String) : GameCatalogProvider {
    private val client = RestClient.builder().baseUrl("https://api.rawg.io/api").build()

    override fun search(query: String): List<ExternalGame> {
        if (apiKey.isBlank()) return emptyList()
        val response = client.get().uri {
            it.path("/games").queryParam("key", apiKey).queryParam("search", query).queryParam("page_size", 24).build()
        }.retrieve().body(JsonNode::class.java) ?: return emptyList()
        return response.path("results").mapNotNull { node ->
            val id = node.path("id").takeIf { it.isIntegralNumber }?.asLong() ?: return@mapNotNull null
            ExternalGame(id, node.path("name").asText(), node.path("background_image").asText(null), node.path("released").asText(null))
        }
    }
}
