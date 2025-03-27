package pt.isel.ls.data.dataMem

import AlreadyExistsException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import pt.isel.ls.webApi.model.CLUB
import pt.isel.ls.webApi.model.COURT
import pt.isel.ls.webApi.model.RENTAL
import pt.isel.ls.webApi.model.USER
import java.util.*
import java.util.regex.Pattern

val users =
    mutableListOf(
        USER(1, "51454620-c5f7-4a03-9661-b8c3a3af5afc","Carolina", "carolcoelho@gmail.com"),
        USER(2, "282b0bdb-7e1a-469e-a024-c8ef4cdc3a1f","Renata", "renatacastanheira@gmail.com"),
        USER(3, "5e0f835d-da06-4440-91b9-04a9fd0b40fe","Diogo", "diogoleitao@gmail.com"),
    )

val clubs =
    mutableListOf<CLUB>(
        CLUB(1, "Macaquinhos",1),
        CLUB(2, "ClubeDosBenfiquistas",2),
        CLUB(3, "PADDEL_IS_THE_BEST",3),
    )

var courts = mutableListOf(
    COURT("A24", 1,1),
    COURT("A90", 1,2)
)

val rentals =
    mutableListOf(
        RENTAL(1, 1,1, 1, LocalDateTime(2025, 4, 12, 14, 0), 2),
        RENTAL(2, 2,1, 1, LocalDateTime(2026, 3, 12, 14, 0), 2),
        RENTAL(3, 1,1, 1, LocalDateTime(2026, 3, 12, 17, 0), 2),
    )

class PadelDataMem : IUserData, IClubData, ICourtsData, IRentalData {

    override fun getUser(userId: Int): USER? {

        val userSearched = users.find { it.uid == userId } // se ñ houver é null

        return userSearched
    }

    override fun newUser(name: String, email: String): List<String> { //

        val searchEmail = users.filter {it.email == email}
        if(searchEmail.isNotEmpty()){
            throw AlreadyExistsException("User already exists")
        }

        val token =  UUID.randomUUID().toString()
        val user = USER(users.last().uid +1,token, name, email)

        users.add(user)

        val idAndToken = listOf(token, user.uid.toString())

        return idAndToken

    }

    override fun validateToken(token: String?): USER? {
        return users.find {it.token == token}

    }

    override fun getClub(clubId: Int): CLUB? {

        val clubSearched = clubs.find { it.cid == clubId } // se ñ houver é null
        return clubSearched

    }

    override fun getAllClubs(): MutableList<CLUB> {
        return clubs
    }

    override fun newClub(name: String, owner: Int): Any {

        val club = CLUB(clubs.last().cid +1, name, owner)

        val searchClubs = clubs.filter {it.name == club.name}
        val searchIfClubALreadyExists = courts.filter { it.name == name }

        if(searchClubs.isNotEmpty()) throw AlreadyExistsException("Club already exists")
        if(searchIfClubALreadyExists.isNotEmpty()) throw AlreadyExistsException("Club already exists")

        clubs.add(club)

        return clubs.last().cid
    }

    override fun newCourt(name: String, cid: Int): Int {

        val searchForEqualCrid = courts.filter { it.name == name && it.cid == cid }

        if (searchForEqualCrid.isNotEmpty()) throw AlreadyExistsException("Court already exists")

        courts.add(COURT(name,cid,courts.last().crid + 1))
        return  courts.last().crid
    }

    override fun getInfoOfACourt(crid: Int): COURT? {
        val court = courts.find { it.crid == crid }
        return court
    }

    override fun getTheCourtsInAGivenClub(cid: Int): List<COURT>? {
        val courts = courts.filter { it.cid == cid }
        return courts
    }

    override fun getRental(rentalId: Int): RENTAL? {
        return rentals.find { it.id == rentalId } // se ñ houver é null
    }

    override fun newRental(user: Int, cid: Int, crid: Int, date: LocalDateTime, duration: Int): Int {

        val finalDate =  LocalDateTime(date.year, date.monthNumber, date.dayOfMonth,date.hour + duration, date.minute)
        // apenas verifica se já existe alguma rental para um dado campo de um certo clube áquela hora, sem interessar o user e a duration
        if(rentals.find {
                (it.cid == cid && it.crid == crid &&
                        it.date < date &&  date < LocalDateTime(it.date.year, it.date.monthNumber, it.date.dayOfMonth,it.date.hour + duration, it.date.minute))
                        ||
                (it.cid == cid && it.crid == crid &&
                        it.date > date && it.date < finalDate)
                        ||
                (it.cid == cid && it.crid == crid &&
                        it.date > date && finalDate > LocalDateTime(it.date.year, it.date.monthNumber, it.date.dayOfMonth,it.date.hour + duration, it.date.minute))

        } != null) throw AlreadyExistsException("Court Already reserved")


        val rental = RENTAL(rentals.last().id +1, user ,cid, crid, date, duration)
        rentals.add(rental)
        return rentals.last().id
    }

    override fun getListOfRentalsByUser(userId: Int): List<RENTAL> {
        return rentals.filter { it.user == userId }
    }

    override fun getAvailableHours(cid: Int, crid: Int, date: LocalDate): List<Int> {
        val rentalsFiltered = rentals.filter {it.cid == cid && it.crid == crid && it.date.dayOfMonth == date.dayOfMonth && it.date.monthNumber == date.monthNumber && it.date.year == date.year }
        val nonAvailableHours = rentalsFiltered.flatMap { rental ->
            (rental.date.hour until rental.date.hour + rental.duration).toList()
        }.toSet()
        val allHours = (0..23).toList()
        return allHours.filterNot { it in nonAvailableHours }
    }

    override fun getRentalsByDate(cid: Int, crid: Int, date: LocalDate?): List<RENTAL> {
        if (date != null) return rentals.filter {it.cid == cid && it.crid == crid && it.date.dayOfMonth == date.dayOfMonth && it.date.monthNumber == date.monthNumber && it.date.year == date.year }
        return rentals.filter {it.cid == cid && it.crid == crid }
    }


}