package pt.isel.ls.data.postgres



import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.dataMem.IRentalData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.webApi.model.Club
import pt.isel.ls.webApi.model.Court
import pt.isel.ls.webApi.model.Rental
import pt.isel.ls.webApi.model.User
import java.sql.Connection
import java.sql.ResultSet
import java.sql.SQLException
import java.util.*

class PostgresData : IUserData, IClubData, ICourtsData, IRentalData {
    private val connection = ConnectionDB()

    private fun <T> dbOperation(fn: (con: Connection) -> T): T {
        val con = connection.getCon() //pedir uma ligação à base de dados
        con.autoCommit = false // desativa o autocommit
        try {
            val result = fn(con)
            con.commit()
            return result
        } catch (ex: SQLException) {
            con.rollback()
            throw ex
        } finally {
            con.autoCommit = true
            con.close()
        }
    }


    override fun getUser(userId: Int): User =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM users WHERE uid = ?", userId)
            rs.next()
            val user =
                User(rs.getInt("uid"),
                    rs.getString("token"),
                    rs.getString("name"),
                    rs.getString("email")
                )
            user
        }


    override fun newUser(name: String, email: String): List<String> =
        dbOperation {
            val token = UUID.randomUUID().toString()
            val  rs = executeQuery(it,
                "INSERT INTO users (token, name, email) VALUES (?, ?, ?) RETURNING uid",
                token,
                name,
                email
                )
            rs.next()
            val newId = rs.getInt(1)
            val idAndToken = listOf(token, newId.toString())
            return@dbOperation idAndToken
        }



    override fun validateToken(token: String?): User? {
        TODO("Not yet implemented")
    }

    override fun getClub(clubId: Int): Club? {
        TODO("Not yet implemented")
    }

    override fun getAllClubs(skip: Int, limit: Int): MutableList<Club> {
        TODO("Not yet implemented")
    }

    override fun newClub(name: String, owner: Int): Int {
        TODO("Not yet implemented")
    }

    override fun newCourt(name: String, cid: Int): Int {
        TODO("Not yet implemented")
    }

    override fun getInfoOfACourt(crid: Int): Court? {
        TODO("Not yet implemented")
    }

    override fun getTheCourtsInAGivenClub(cid: Int, skip: Int, limit: Int): List<Court>? {
        TODO("Not yet implemented")
    }

    override fun getRental(rentalId: Int): Rental? {
        TODO("Not yet implemented")
    }

    override fun newRental(user: Int, cid: Int, crid: Int, date: LocalDateTime, duration: Int): Int {
        TODO("Not yet implemented")
    }

    override fun getListOfRentalsByUser(userId: Int, skip: Int, limit: Int): List<Rental> {
        TODO("Not yet implemented")
    }

    override fun getAvailableHours(cid: Int, crid: Int, date: LocalDate): List<Int> {
        TODO("Not yet implemented")
    }

    override fun getRentalsByDate(cid: Int, crid: Int, date: LocalDate?, skip: Int, limit: Int): List<Rental> {
        TODO("Not yet implemented")
    }

    private fun executeQuery(
        con: Connection,
        query: String,
        vararg params: Any,
    ): ResultSet {
        val stmt = con.prepareStatement(query)
        params.forEachIndexed { index, param ->
            when (param) {
                is Int -> stmt.setInt(index + 1, param)
                is String -> stmt.setString(index + 1, param)
            }
        }
        return stmt.executeQuery()
    }

}