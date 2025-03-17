import kotlinx.serialization.Serializable

@Serializable
data class USER(val uid : Int, val name: String, val email: String)

class userDataMem() {

    //var nextId = 3

    val users =
        mutableListOf(
            USER(1, "Carolina", "carolcoelho@gmail.com"),
            USER(2, "Renata", "renatacastanheira@gmail.com"),
            USER(3, "Diogo", "diogoleitao@gmail.com"),
        )

    fun getUser(userId: Int): USER? {

        val userSearched = users.find { it.uid == userId } // se ñ houver é null

        return userSearched
    }
}
