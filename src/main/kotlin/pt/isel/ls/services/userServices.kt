import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.webApi.model.User

class UserService(private val userData: IUserData){
    fun getUser(userId: Int?): User {
        if (userId == null) throw MissingParameterException("Missing or invalid club ID")

        val user = userData.getUser(userId) ?: throw NotFoundException("User Not Found")

        return user
    }

    fun newUser(name: String, email: String): List<String> {
        println("services")
            val newUser = userData.newUser(name, email)
            return newUser
    }


}

