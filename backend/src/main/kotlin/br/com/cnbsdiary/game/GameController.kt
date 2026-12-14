package br.com.cnbsdiary.game

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/games")
class GameController(private val gameService: GameService) {
    @GetMapping
    fun search(@RequestParam(defaultValue = "") query: String): List<GameResponse> = gameService.search(query)

    @GetMapping("/{id}")
    fun findById(@PathVariable id: Long): GameResponse = gameService.findById(id)
}
