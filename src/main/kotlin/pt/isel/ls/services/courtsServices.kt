import org.http4k.core.Response
import org.http4k.core.Status.Companion.BAD_REQUEST

class CourtsService(private val courtsDataMem: CourtsDataMem, private val clubDataMem: clubDataMem){
    fun getCourt(crid: Int?):Any?{
        if(crid== null){
            return Response(BAD_REQUEST).body("""{"error": "Club identifier is required"}""")
        }
        return courtsDataMem.getInfoOfACourt(crid)
    }

    fun newCourt(name: String, cid: Int): Any{
        println("services")
        if (name.isBlank() || cid == null){
            return Response(BAD_REQUEST).body("""{"error": "Name and club identifier are required"}""")
        }
        return courtsDataMem.newCourt(name,cid)
    }

    fun getTheCourtsInAGivenClub(cid:Int?): Any? {
        println("courtServices")
        if (cid == null) return Response(BAD_REQUEST).body("Missing or invalid club identifier")
        clubDataMem.getClub(cid) ?: return Response(BAD_REQUEST).body("""{"error": "Club not Valid"}""")
        return courtsDataMem.getTheCourtsInAGivenClub(cid)
    }
}

