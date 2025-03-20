import kotlinx.serialization.Serializable
import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST

@Serializable
data class CLUB(val cid : Int, val name: String, val owner: Int)

class clubDataMem() {

    var nextId = 3

    val clubs =
        mutableListOf<CLUB>(
            CLUB(1, "Macaquinhos",1),
            CLUB(2, "ClubeDosBenfiquistas",2),
            CLUB(3, "PADDEL_IS_THE_BEST",3),
        )

    fun getClub(clubId: Int): CLUB? {
        val clubSearched = clubs.find { it.cid == clubId } // se ñ houver é null
        return clubSearched
    }

    fun getAllClubs(): MutableList<CLUB> {
        return clubs
    }

    fun newClub(name: String, owner: Int ): Any{
        nextId+= 1
        val club = CLUB(nextId, name, owner)

        val searchClubs = clubs.filter {it.name == club.name}
        if(searchClubs.isNotEmpty()){
            nextId -= 1
            return Response(BAD_REQUEST).body("""{"error": "Club name already in use"}""")
        }
        clubs.add(club)

        return nextId
    }
}