package pt.isel.ls.data.postgres



import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.postgresql.jdbc.EscapedFunctions.USER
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
                "INSERT INTO users (token, name, email) VALUES (?, ?, ?) RETURNING uid", // por conta do RETURNING, rs vai guardar o valor de uid criado ao ser inserido um novo utilizador na tabela
                token,
                name,
                email
                )
            rs.next()
            val newId = rs.getInt(1)
            val idAndToken = listOf(token, newId.toString())
            idAndToken
        }



    override fun validateToken(token: String?): User? =
        dbOperation {
            if (token == null)  null
            val rs = executeQuery(it, "SELECT * FROM users WHERE token = ?", token!!)
            if (rs.next())
                User(rs.getInt("uid"),
                    rs.getString("token"),
                    rs.getString("name"),
                    rs.getString("email")
                )
            else null
        }



    override fun getClub(clubId: Int): Club? =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM clubs WHERE cid = ?", clubId)
            rs.next()
            val club =
                Club(rs.getInt("cid"),
                    rs.getString("name"),
                    rs.getInt("owner")
                )
             club
        }

    override fun getAllClubs(skip: Int, limit: Int): MutableList<Club> =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM clubs OFFSET ? LIMIT ?", skip, limit)
            val list = mutableListOf<Club>()
            while (rs.next()) {
                list.add(
                    Club(rs.getInt("cid"),
                        rs.getString("name"),
                        rs.getInt("owner")
                    )
                )
            }
            list
        }

    override fun newClub(name: String, owner: Int): Int =
        dbOperation {
            val  rs = executeQuery(it,
                "INSERT INTO clubs ( name, owner) VALUES ( ?, ?) RETURNING cid",
                name,
                owner
            )
            rs.next()
            val cid = rs.getInt(1)
             cid

        }

    override fun newCourt(name: String, cid: Int): Int =
        dbOperation {
            val  rs = executeQuery(it,
                "INSERT INTO courts ( name, club) VALUES ( ?, ?) RETURNING crid",
                name,
                cid
            )
            rs.next()
            val crid = rs.getInt(1)
             crid
        }

    override fun getInfoOfACourt(crid: Int): Court? =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM courts WHERE crid = ?", crid)
            if (rs.next())
                Court(rs.getString("name"),
                    rs.getInt("club"),
                    rs.getInt("crid")
                )
            else null
        }



    override fun getTheCourtsInAGivenClub(cid: Int, skip: Int, limit: Int): List<Court>? =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM courts WHERE club = ? OFFSET ? LIMIT ?", cid, skip, limit)
            val list = mutableListOf<Court>()
            while (rs.next()) {
                list.add(
                    Court(rs.getString("name"),
                        rs.getInt("club"),
                        rs.getInt("crid")
                    )
                )
            }
            list
        }

    override fun getRental(rentalId: Int): Rental? =
        dbOperation {
            val rs = executeQuery(it,"SELECT * FROM rentals WHERE rid = ?", rentalId)
            if (rs.next())
                Rental(rs.getInt("rid"),
                    rs.getInt("uid"),
                    0,
                    rs.getInt("cid"),
                    LocalDateTime.parse(rs.getString("date")),
                    rs.getInt("duration")
                )
            else null
        }

    override fun newRental(user: Int, cid: Int, crid: Int, date: LocalDateTime, duration: Int): Int =
        dbOperation {
            val rs = executeQuery(it, "INSERT INTO rentals (user_id, court_id, date, duration) VALUES (?, ?, ?, ?) RETURNING rid", user, crid, date.toString(), duration)
            rs.next()
            val rid = rs.getInt("rid")
            rid
        }

    override fun getListOfRentalsByUser(userId: Int, skip: Int, limit: Int): List<Rental> =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM rentals WHERE user_id = ? OFFSET ? LIMIT ?", userId, skip, limit)
            val list = mutableListOf<Rental>()
            while (rs.next()) {
                list.add(
                    Rental(rs.getInt("rid"),
                        rs.getInt("uid"),
                        0,
                        rs.getInt("cid"),
                        LocalDateTime.parse(rs.getString("date")),
                        rs.getInt("duration")
                    )
                )
            }
            list
        }

    override fun getAvailableHours(cid: Int, crid: Int, date: LocalDate): List<Int> =
        dbOperation {
            val rs = executeQuery(it, "SELECT EXTRACT(HOUR FROM date) as hour FROM rentals WHERE court_id = ? AND DATE(date) = ?", crid, date.toString())
            val bookedHours = mutableListOf<Int>()
            while (rs.next()) {
                bookedHours.add(rs.getInt("hour"))
            }
           val hours = (0..23).filterNot { it in bookedHours }
            hours
        }

    override fun getRentalsByDate(cid: Int, crid: Int, date: LocalDate?, skip: Int, limit: Int): List<Rental> =
        dbOperation {
            val query = if (date != null) "SELECT * FROM rentals WHERE court_id = ? AND DATE(date) = ? OFFSET ? LIMIT ?" else "SELECT * FROM rentals WHERE court_id = ? OFFSET ? LIMIT ?"
            val rs = if (date != null)
                executeQuery(it, query, crid, date.toString(), skip, limit)
            else
                executeQuery(it, query, crid, skip, limit)

            val list = mutableListOf<Rental>()
            while (rs.next()) {
                list.add(
                    Rental(rs.getInt("rid"),
                        rs.getInt("uid"),
                        0,
                        rs.getInt("cid"),
                        LocalDateTime.parse(rs.getString("date")),
                        rs.getInt("duration")
                    )
                )
            }
            list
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