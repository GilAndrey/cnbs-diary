package br.com.cnbsdiary.game

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDate

data class GameResponse(val id: Long, val name: String, val image: String?, val released: LocalDate?)

private fun Game.toResponse() = GameResponse(id, name, backgroundImage, released)

@Service
class GameService(private val repository: GameRepository, private val provider: GameCatalogProvider) {
    @Transactional
    fun search(query: String): List<GameResponse> {
        val normalized = query.trim().take(100)
        if (normalized.isBlank()) return repository.findTop24ByNameContainingIgnoreCaseOrderByNameAsc("").map { it.toResponse() }
        provider.search(normalized).forEach { external ->
            val cached = repository.findById(external.id).orElse(null)
            val game = cached ?: Game(external.id, external.name)
            game.name = external.name
            game.backgroundImage = external.image
            game.released = external.released?.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            game.updatedAt = Instant.now()
            repository.save(game)
        }
        return repository.findTop24ByNameContainingIgnoreCaseOrderByNameAsc(normalized).map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun findById(id: Long): GameResponse = repository.findById(id).orElseThrow {
        org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Jogo nao encontrado")
    }.toResponse()
}
