package pt.isel.ls.data.dataMem

import USER
import java.util.*

interface IUserData {

    fun getUser(userId: Int): USER?

    fun newUser(name: String, email: String): Any

}