package br.com.cnbsdiary.game

import org.springframework.data.jpa.repository.JpaRepository

interface GameRepository : JpaRepository<Game, Long> {
    fun findTop24ByNameContainingIgnoreCaseOrderByNameAsc(name: String): List<Game>
}
