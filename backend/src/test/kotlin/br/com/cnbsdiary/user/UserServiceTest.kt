package br.com.cnbsdiary.user

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.web.server.ResponseStatusException
import java.util.Optional
import java.util.UUID

class UserServiceTest {
    private val repository = org.mockito.kotlin.mock<UserRepository>()
    private val service = UserService(repository)

    @Test
    fun `normalizes username before saving`() {
        whenever(repository.existsByUsernameIgnoreCase("carlos")).thenReturn(false)
        whenever(repository.save(any())).thenAnswer { it.arguments[0] as User }

        val created = service.create(CreateUserCommand("  Carlos  "))

        assertEquals("carlos", created.username)
    }

    @Test
    fun `rejects duplicate username`() {
        whenever(repository.existsByUsernameIgnoreCase("carlos")).thenReturn(true)

        val error = assertThrows(ResponseStatusException::class.java) {
            service.create(CreateUserCommand("carlos"))
        }

        assertEquals(409, error.statusCode.value())
    }

    @Test
    fun `finds user by id`() {
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).thenReturn(Optional.of(User(id = id, username = "carlos")))

        assertEquals("carlos", service.findById(id).username)
    }
}
