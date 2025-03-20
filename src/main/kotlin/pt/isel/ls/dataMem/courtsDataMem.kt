import kotlinx.serialization.Serializable
import kotlin.random.Random

/*
cid- club id
crid - court id
 */

@Serializable
data class COURT(val name: String, val cid: Int, val crid: Int)

class CourtsDataMem(){

    var nextId = 2

    var courts = mutableListOf(
        COURT("A24", 1,1),
        COURT("A90", 1,2)
    )

    fun newCourt(name: String, cid: Int): Int{

        nextId += 1

        val searchForEqualCrid = courts.filter { it.name == name && it.cid == cid }

        if (searchForEqualCrid.isNotEmpty()) {
            nextId -= 1
            throw AlreadyExistsException("Court already exists")
        }
        courts += COURT(name,cid,nextId)
        return nextId
    }

    fun getInfoOfACourt (crid: Int):COURT?{
        val court = courts.find { it.crid == crid }
        return court
    }

    fun getTheCourtsInAGivenClub(cid: Int): List<COURT>?{
        val courts = courts.filter { it.cid == cid }
        return courts
    }
}
