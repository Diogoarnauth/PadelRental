package pt.isel.ls.data.dataMem

import AlreadyExistsException
import InvalidParameterException
import NotFoundException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import pt.isel.ls.webApi.model.*
import java.util.*
import java.util.regex.Pattern

val users =
    mutableListOf(
        User(1, "51454620-c5f7-4a03-9661-b8c3a3af5afc","Carolina", "carolcoelho@gmail.com"),
        User(2, "282b0bdb-7e1a-469e-a024-c8ef4cdc3a1f","Renata", "renatacastanheira@gmail.com"),
        User(3, "5e0f835d-da06-4440-91b9-04a9fd0b40fe","Diogo", "diogoleitao@gmail.com"),
    )

val clubs =
    mutableListOf<Club>(
        Club(1, "Macaquinhos",1),
        Club(2, "ClubeDosBenfiquistas",2),
        Club(3, "PADDEL_IS_THE_BEST",3),
    )

var courts = mutableListOf(
    Court("A24", 1,1),
    Court("A90", 1,2),
    Court("ahhh", 2,3),
    Court("bhhhh", 1,4),
    Court("A24ahah", 1,5),
    Court("A9hahaha0", 1,6)
)

val rentals =
    mutableListOf(
        Rental(1, 1,1, 1, LocalDateTime(2027, 4, 12, 14, 0), 2),
        Rental(2, 2,1, 1, LocalDateTime(2026, 3, 12, 14, 0), 2),
        Rental(3, 1,1, 1, LocalDateTime(2026, 3, 12, 17, 0), 2),
    )

class PadelDataMem : IUserData, IClubData, ICourtsData, IRentalData {

    override fun getUser(userId: Int): User? {

        val userSearched = users.find { it.uid == userId } // se ñ houver é null

        return userSearched
    }

    override fun newUser(name: String, email: String): List<String> { //

        val searchEmail = users.filter { it.email == email }
        if (searchEmail.isNotEmpty()) {
            throw AlreadyExistsException("User already exists")
        }

        val token = UUID.randomUUID().toString()
        val user = User(users.last().uid + 1, token, name, email)

        users.add(user)

        val idAndToken = listOf(token, user.uid.toString())

        return idAndToken

    }

    override fun validateToken(token: String?): User? {
        return users.find { it.token == token }

    }

    override fun getClub(clubId: Int): Club? {

        val clubSearched = clubs.find { it.cid == clubId } // se ñ houver é null
        return clubSearched

    }

    override fun getAllClubs(skip: Int, limit: Int): MutableList<Club> {

        if (skip < 0 || skip !in 0 until clubs.size) throw InvalidParameterException("Skip not valid")
        if (limit <= 0) throw InvalidParameterException("Limit not valid")

        val mList = mutableListOf(clubs[skip]) //cria já com o inicial

        for (i in 1 until limit) {
            if (skip + i >= clubs.size) {
                break
            }
            mList.add(clubs[skip + i])
        }
        return mList
    }

    override fun newClub(name: String, owner: Int): Int {

        val club = Club(clubs.last().cid + 1, name, owner)

        val searchClubs = clubs.filter { it.name == club.name }
        val searchIfClubALreadyExists = courts.filter { it.name == name }

        if (searchClubs.isNotEmpty()) throw AlreadyExistsException("Club already exists")
        if (searchIfClubALreadyExists.isNotEmpty()) throw AlreadyExistsException("Club already exists")

        clubs.add(club)

        return clubs.last().cid
    }

    override fun newCourt(name: String, cid: Int): Int {

        val searchForEqualCrid = courts.filter { it.name == name && it.cid == cid }

        if (searchForEqualCrid.isNotEmpty()) throw AlreadyExistsException("Court already exists")

        courts.add(Court(name, cid, courts.last().crid + 1))
        return courts.last().crid
    }

    override fun getInfoOfACourt(crid: Int): Court? {
        val court = courts.find { it.crid == crid }
        return court
    }

    override fun getTheCourtsInAGivenClub(cid: Int, skip: Int, limit: Int): List<Court>? {

        if (skip < 0 || skip !in 0 until courts.size) throw InvalidParameterException("Skip not valid")
        if (limit <= 0) throw InvalidParameterException("Limit not valid")

        var list = emptyList<Court>() //cria já com o inicial

        for (i in 0 until courts.size) {

            if (list.size == skip + limit) break


            if (courts[i].cid == cid) list = list + courts[i]

        }
        if (list.size < skip) return null

        println("list $list")

        return list.drop(skip)

    }


    override fun deleteRental(rentalId: Int): Int? {

        val indice = rentals.indexOfFirst { it.id == rentalId  }// se ñ houver é null

        if(indice != -1){
            rentals.removeAt(indice)
            return indice
        }
         return null
    }

    override fun updateRental(rentalId: Int, date: LocalDateTime?, duration: Int?): Rental? {
        // Encontra o índice do aluguel com o rentalId na lista
        println("entrou")
        val indice = rentals.indexOfFirst { it.id == rentalId }
        println("indice $indice")
        // Se o aluguel foi encontrado
        if (indice != -1) {

            val rental = rentals[indice]

            val dateUpdate = date ?: rentals[indice].date

            val durationUpdate = duration ?: rentals[indice]. duration

            println("dateUpdate $dateUpdate")
            println("durationUpdate $durationUpdate")


            val finalDate = LocalDateTime(dateUpdate.year, dateUpdate.monthNumber, dateUpdate.dayOfMonth, dateUpdate.hour + durationUpdate, dateUpdate.minute)


            // apenas verifica se já existe alguma rental para um dado campo de um certo clube áquela hora, sem interessar o user e a duration
            if (rentals.find { it.id != rentalId && ( // verifica se n é o proprio que se esta a dar update

                        (it.cid == rental.cid && it.crid == rental.crid &&
                            it.date <= dateUpdate && dateUpdate <= LocalDateTime(
                        it.date.year,
                        it.date.monthNumber,
                        it.date.dayOfMonth,
                        it.date.hour + it.duration,
                        it.date.minute
                    ))//verifica se a nova rental começa dentro do periodo de uma rental it existente
                            ||
                            (it.cid == rental.cid && it.crid == rental.crid &&
                                    it.date >= dateUpdate && it.date <= finalDate)
                            || // verifica se uma nova rental começa fora de um periodo de qq rental existente mas com o new duration acaba por entrar dentro do periodo de uma já existente
                            (it.cid == rental.cid && it.crid == rental.crid &&
                                    it.date >= dateUpdate && finalDate >= LocalDateTime(
                                it.date.year,
                                it.date.monthNumber,
                                it.date.dayOfMonth,
                                it.date.hour + it.duration,
                                it.date.minute
                            ))) // verificar se uma nova rental excede totalmente uma qq rental existente, começa antes e acaba depois

                } != null) throw AlreadyExistsException("Court Already reserved")

                rentals[indice].date = dateUpdate


                rentals[indice].duration = durationUpdate


            // Retorna o rental atualizado
            println("rentals[indice] ${rentals[indice]}")
            return rentals[indice]

        }

        return null
    }


    override fun getRental(rentalId: Int): Rental? {
        return rentals.find { it.id == rentalId } // se ñ houver é null
    }

    override fun newRental(user: Int, cid: Int, crid: Int, date: LocalDateTime, duration: Int): Int {

        val finalDate = LocalDateTime(date.year, date.monthNumber, date.dayOfMonth, date.hour + duration, date.minute)
        // apenas verifica se já existe alguma rental para um dado campo de um certo clube áquela hora, sem interessar o user e a duration
        if (rentals.find {
                (it.cid == cid && it.crid == crid &&
                        it.date <= date && date <= LocalDateTime(
                    it.date.year,
                    it.date.monthNumber,
                    it.date.dayOfMonth,
                    it.date.hour + it.duration,
                    it.date.minute
                ))
                        ||
                        (it.cid == cid && it.crid == crid &&
                                it.date >= date && it.date <= finalDate)
                        ||
                        (it.cid == cid && it.crid == crid &&
                                it.date >= date && finalDate >= LocalDateTime(
                            it.date.year,
                            it.date.monthNumber,
                            it.date.dayOfMonth,
                            it.date.hour + it.duration,
                            it.date.minute
                        ))

            } != null) throw AlreadyExistsException("Court Already reserved")


        val rental = Rental(rentals.last().id + 1, user, cid, crid, date, duration)
        rentals.add(rental)
        return rentals.last().id
    }

    override fun getListOfRentalsByUser(userId: Int, skip: Int, limit: Int): List<Rental> {
        val rentalByUser = rentals.filter { it.user == userId }

        if (skip < 0 || skip !in 0 until rentalByUser.size) throw InvalidParameterException("Skip not valid")
        if (limit <= 0) throw InvalidParameterException("Limit not valid")

        val result = mutableListOf<Rental>()
        var count = 0

        for (rental in rentals) {
            if (rental.user == userId) {
                if (count >= skip && result.size < limit) {
                    result.add(rental)
                }
                count++
                if (result.size == limit) break
            }
        }

        if (count <= skip) return emptyList()

        return result
    }


    override fun getAvailableHours(cid: Int, crid: Int, date: LocalDate): List<Int> {
        val rentalsFiltered =
            rentals.filter { it.cid == cid && it.crid == crid && it.date.dayOfMonth == date.dayOfMonth && it.date.monthNumber == date.monthNumber && it.date.year == date.year }
        val nonAvailableHours = rentalsFiltered.flatMap { rental ->
            (rental.date.hour until rental.date.hour + rental.duration).toList()
        }.toSet()
        val allHours = (0..23).toList()
        return allHours.filterNot { it in nonAvailableHours }
    }

    override fun getRentalsByDate(cid: Int, crid: Int, date: LocalDate?, skip: Int, limit: Int): List<Rental> {
        val rentalByDate = rentals.filter { it.date.year == date?.year && it.date.dayOfMonth == date?.dayOfMonth && it.date.monthNumber == date?.monthNumber }
        val rentalByCrid = rentals.filter { it.crid == crid }

        if (date == null) {
            if (skip < 0 || skip !in 0 until rentalByCrid.size) throw InvalidParameterException("Skip not valid")
            if (limit <= 0) throw InvalidParameterException("Limit not valid")
        }else {
            if (skip < 0 || skip !in 0 until rentalByDate.size) throw InvalidParameterException("Skip not valid")
            if (limit <= 0) throw InvalidParameterException("Limit not valid")
        }

        if (date != null) {

            val result = mutableListOf<Rental>()
            var count = 0

            for (rental in rentals) {
                if (rental.cid == cid &&
                    rental.crid == crid &&
                    rental.date.dayOfMonth == date.dayOfMonth &&
                    rental.date.monthNumber == date.monthNumber &&
                    rental.date.year == date.year
                ) {


                    if (count >= skip && result.size < limit) {
                        result.add(rental)
                    }
                    count++
                    if (result.size == limit) break
                }
            }

            if (count <= skip) return emptyList()

            return result

        } else {

            val result = mutableListOf<Rental>()
            var count = 0

            for (rental in rentals) {
                if (rental.cid == cid && rental.crid == crid) {
                    if (count >= skip && result.size < limit) {
                        result.add(rental)
                    }
                    count++
                    if (result.size == limit) break
                }
            }

            if (count <= skip) return emptyList()

            return result

        }
    }
}