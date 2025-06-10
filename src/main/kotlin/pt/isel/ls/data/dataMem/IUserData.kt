package pt.isel.ls.data.dataMem


import org.eclipse.jetty.util.security.Password
import pt.isel.ls.webApi.model.User

interface IUserData {

    fun getUser(userId: Int): User?

    fun newUser(user: User, password: String)

    fun validateToken(token: String?): User?

    fun getAllUsers():MutableList<User>

    fun authenticateUser(email: String, password: String): User?

}