import kotlinx.serialization.Serializable

@Serializable
data class CLUB(val cid : Int, val name: String)

class clubDataMem() {

    //var nextId = 3

    val clubs =
        mutableListOf(
            CLUB(1, "Macaquinhos"),
            CLUB(2, ""),
            CLUB(3, "Diogo"),
        )

    fun getClub(clubId: Int): CLUB? {
        val clubSearched = clubs.find { it.cid == clubId } // se ñ houver é null
        return clubSearched
    }

    fun getClubs(): MutableList<CLUB> {
        return clubs
    }
}