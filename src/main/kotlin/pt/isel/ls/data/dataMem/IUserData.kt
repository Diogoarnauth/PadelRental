package pt.isel.ls.data.dataMem


import pt.isel.ls.webApi.model.User

interface IUserData {

    fun getUser(userId: Int): User?

    fun newUser(name: String, email: String): List<String>

    fun validateToken(token: String?): User?

}