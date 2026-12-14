package br.com.cnbsdiary.game

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.Optional

class GameServiceTest {
    private val repository = org.mockito.kotlin.mock<GameRepository>()
    private val provider = org.mockito.kotlin.mock<GameCatalogProvider>()
    private val service = GameService(repository, provider)

    @Test
    fun `imports provider results into local cache`() {
        whenever(provider.search("zelda")).thenReturn(listOf(ExternalGame(1, "The Legend of Zelda", "image", "1986-02-21")))
        whenever(repository.findById(1)).thenReturn(Optional.empty())
        whenever(repository.save(any())).thenAnswer { it.arguments[0] as Game }
        whenever(repository.findTop24ByNameContainingIgnoreCaseOrderByNameAsc("zelda")).thenReturn(listOf(Game(1, "The Legend of Zelda")))

        val result = service.search("zelda")

        assertEquals(1, result.single().id)
        assertEquals("The Legend of Zelda", result.single().name)
        verify(repository).save(any())
    }

    @Test
    fun `uses cached games when query is blank`() {
        whenever(repository.findTop24ByNameContainingIgnoreCaseOrderByNameAsc("")).thenReturn(listOf(Game(2, "Celeste")))

        val result = service.search("   ")

        assertEquals("Celeste", result.single().name)
    }
}
