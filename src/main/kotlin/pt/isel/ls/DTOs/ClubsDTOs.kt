import kotlinx.serialization.Serializable
import pt.isel.ls.webApi.model.Club

@Serializable
data class ClubRequest(val name: String, val owner: Int )

@Serializable
data class ClubResponse(val name: String, val owner: Int ) // para os gets

@Serializable
data class NewClubResponse(val cid : Int) // para os posts

fun toClubResponse(club: Club) = ClubResponse(
    club.name, club.owner
)

fun toClubsResponse(clubs: List<Club>) : List<ClubResponse> {
    return clubs.map { toClubResponse(it) }
}

fun toNewClubResponse(cid: Int) = NewClubResponse(
    cid
)