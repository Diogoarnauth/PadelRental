import kotlinx.serialization.Serializable
import kotlin.random.Random

/*
cid- club id
crid - court id
 */

@Serializable
data class COURT(val name: String, val cid: Int, val crid: Int)

class CourtsDataMem(){

    var courts = mutableListOf(
        COURT("A24", 1245,1),
        COURT("A90", 1245,2)
    )

    fun newCourt(name: String, cid: Int): Int{
        val crid = Random.nextInt(0, 10001)

        val searchForEqualCrid = courts.filter { it.crid == crid }
        if (!searchForEqualCrid.isEmpty()) return newCourt(name, cid)
        courts += COURT(name,cid,crid)
        return crid
    }

    fun getInfoOfACourt (crid: Int):COURT?{
        val court = courts.find { it.crid == crid }
        if (court == null)return null
        return court
    }

    fun getTheCourtsInAGivenClub(cid: Int): List<COURT>?{
        val courts = courts.filter { it.cid == cid }
        return courts
    }
}