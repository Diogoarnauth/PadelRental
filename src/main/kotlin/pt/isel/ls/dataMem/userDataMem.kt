import kotlinx.serialization.Serializable
import java.util.*

@Serializable
data class USER(val uid : Int, val token: String, val name: String, val email: String)

class userDataMem() {

    var nextId = 1

    val users =
        mutableListOf(
            USER(1, UUID.randomUUID().toString(),"Carolina", "carolcoelho@gmail.com"),
            USER(2, UUID.randomUUID().toString(),"Renata", "renatacastanheira@gmail.com"),
            USER(3, UUID.randomUUID().toString(),"Diogo", "diogoleitao@gmail.com"),
        )

    fun getUser(userId: Int): USER? {

        val userSearched = users.find { it.uid == userId } // se ñ houver é null

        return userSearched
    }

    fun newUser(name: String, email: String): Int{
        nextId+= 1
        val token =  UUID.randomUUID().toString()
        val user = USER(nextId,token, name, email)

        users.add(user)

        return nextId
    }
}
