package pt.isel.ls.data.dataMem


import pt.isel.ls.webApi.model.USER
import java.util.*

interface IUserData {

    fun getUser(userId: Int): USER?

    fun newUser(name: String, email: String): Any

    fun validateToken(token: String?): Boolean

    fun validateEmail(email: String?): Boolean

}