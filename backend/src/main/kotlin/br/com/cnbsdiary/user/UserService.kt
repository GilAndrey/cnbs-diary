package br.com.cnbsdiary.user

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

data class CreateUserCommand(val username: String)

@Service
class UserService(private val userRepository: UserRepository) {
    @Transactional
    fun create(command: CreateUserCommand): User {
        val normalized = command.username.trim().lowercase()
        if (normalized.length !in 3..30 || !normalized.matches(Regex("[a-z0-9_]+"))) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Username deve ter 3 a 30 caracteres: letras, numeros ou _")
        }
        if (userRepository.existsByUsernameIgnoreCase(normalized)) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Username ja esta em uso")
        }
        return try {
            userRepository.save(User(username = normalized))
        } catch (_: DataIntegrityViolationException) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Username ja esta em uso")
        }
    }

    @Transactional(readOnly = true)
    fun findAll(): List<User> = userRepository.findAll().sortedBy { it.username }

    @Transactional(readOnly = true)
    fun findById(id: UUID): User = userRepository.findById(id).orElseThrow {
        ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario nao encontrado")
    }
}
