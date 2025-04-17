package pt.isel.ls.data.dataMem


import pt.isel.ls.webApi.model.User

interface IUserData {

    fun getUser(userId: Int): User?

    fun newUser(user: User)

    fun validateToken(token: String?): User?

    fun getAllUsers():MutableList<User>

    //fun validateEmail(email: String?): Boolean //não se precisa disto pq o require do user já vai verificar isto

}