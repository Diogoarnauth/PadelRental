import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class CLUB(val cid : Int, val name: String)

class clubDataMem() {

    var nextId = 1

    val clubs =
        mutableListOf(
            CLUB(1, "Macaquinhos"),
            CLUB(2, "ClubeDosBenfiquistas"),
            CLUB(3, "PADDEL_IS_THE_BEST"),
        )

    fun getClub(clubId: Int): CLUB? {
        val clubSearched = clubs.find { it.cid == clubId } // se ñ houver é null
        return clubSearched
    }

    fun getClubs(): MutableList<CLUB> {
        return clubs
    }

    fun newClub(name: String ): Int{

        nextId+= 1
        val club = CLUB(nextId, name)

        clubs.add(club)

        return nextId
    }
}