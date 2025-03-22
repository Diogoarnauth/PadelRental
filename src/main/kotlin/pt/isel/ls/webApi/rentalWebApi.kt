import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.http4k.core.Method
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.NOT_FOUND
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.bind
import org.http4k.routing.path
import org.http4k.routing.routes
import org.http4k.routing.to

@Serializable
data class NewRentalRequest(
    val user: Int,
    val cid: Int,
    val crid: Int,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")  // Formato esperado
    val date: LocalDateTime,
    val duration: Int
)

@Serializable
data class getRentalsByDateRequest(
    val cid: Int,
    val crid: Int,
    @JsonFormat(pattern = "yyyy-MM-dd")
    val date: LocalDateTime,
// Formato esperado
)

annotation class JsonFormat(val pattern: String)

class RentalWebApi(private val rentalService: RentalService) {

        val rentalRoutes = routes(
            "rental/{id}" bind GET to ::getRental,
            "rental" bind Method.POST to ::newRental,
            "rental/List/{userId}" bind GET to ::getListOfRentalsByUser,
            "rental/{cid}/{crid}" bind GET to ::getRentalsByDate,

        )


    fun getRental(req: Request): Response {
        println("getRental")

        val rentalId = req.path("id")?.toIntOrNull()
            ?: return Response(BAD_REQUEST).body("Missing or invalid rental ID")

        return try {
            val rental = rentalService.getRental(rentalId)
            Response(OK).body(rental.toString())
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun newRental(req: Request): Response {
        println("newRental")

        //n está a funcionar
        val rentalReq = Json.decodeFromString<NewRentalRequest>(req.bodyString())
        println(rentalReq)

        return try {
            val newRent = rentalService.newRental(rentalReq.user, rentalReq.cid,rentalReq.crid,rentalReq.date,rentalReq.duration)
            Response(OK)
                .header("Content-Type", "application/json")
                .body("Your rent was created :${newRent}")
        }catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }

    }

    fun getListOfRentalsByUser(req: Request): Response{

        val userId = req.path("userId")?.toIntOrNull() ?: return Response(BAD_REQUEST).body("Missing or invalid rental ID")

       return try {
           val ListOfRents = rentalService.getListOfRentalsByUser(userId)
           println("ListOfRents $ListOfRents")
           Response(OK)
               .header("Content-Type", "application/json")
               .body("List of Rents :${ListOfRents}")
       }
       catch(e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun getRentalsByDate(req: Request): Response{ // perguntar ao professor a questão do uri

        val cid = req.path("cid")?.toIntOrNull() ?: return Response(BAD_REQUEST).body("Missing or invalid club ID")

        val crid = req.path("crid")?.toIntOrNull() ?: return Response(BAD_REQUEST).body("Missing or invalid court ID")

        val date = req.query("date") // "2025-03-22"

        return try {
            val RentalsByDate = rentalService.getRentalsByDate(cid, crid, date)
            Response(OK)
                .header("Content-Type", "application/json")
                .body("List of Rents By Date :${RentalsByDate}")

        }catch(e: ServiceException){

            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }


    }
/*

    fun getAvailableHours(req: Request): Response{

        courtsDataMem.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubDataMem.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        return rentalDataMem.getAvailableHours(cid, crid, date)

    }
    */

}
