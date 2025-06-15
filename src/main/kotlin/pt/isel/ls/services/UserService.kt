import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.webApi.model.User
import java.util.UUID

class UserService(private val userData: IUserData) {
    fun getUser(userId: Int?): User {
        if (userId == null) throw MissingParameterException("Missing or invalid club ID")

        val user = userData.getUser(userId) ?: throw NotFoundException("User Not Found")

        return user
    }

    fun newUser(
        name: String,
        email: String,
        password: String,
    ): List<String> { // nova implementação
        println("services")
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            throw MissingParameterException("Missing or invalid user name or email")
        }
        val users = userData.getAllUsers()
        val searchEmail = users.filter { it.email == email }

        if (searchEmail.isNotEmpty()) throw AlreadyExistsException("User already exists.")

        val token = UUID.randomUUID().toString()
        val user = User(users.last().uid + 1, token, name, email, password)

        userData.newUser(user, password)

        val idAndToken = listOf(token, user.uid.toString())

        return idAndToken
    }

    fun authenticateUser(
        name: String,
        password: String,
    ): List<String> {
        if (name.isBlank() || password.isBlank()) {
            throw MissingParameterException("Missing or invalid user name or password")
        }

        val user = userData.getAllUsers().find { it.name == name } ?: throw NotFoundException("User not found")

        // Aqui deves verificar se a password fornecida é a correta.
        // No exemplo, estamos a verificar que a password é válida. Em produção, faz-se uma comparação segura (hashing de passwords)
        if (user.password != password) throw InvalidParameterException("Invalid password")

        return listOf(user.token, user.uid.toString()) // Retorna o token e o id
    }
}
