package pt.isel.ls.data.postgres


import AlreadyExistsException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime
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


    override fun getUser(userId: Int): User? = //feito
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM users WHERE uid = ?", userId)
            return@dbOperation if (rs.next()) {
                User(
                    rs.getInt("uid"),
                    rs.getString("token"),
                    rs.getString("name"),
                    rs.getString("email")
                )
            } else {
                null
            }
        }


    override fun newUser(user: User) {  //nova versão
        dbOperation {

            val rsCheck = executeQuery(it, "SELECT COUNT(*) FROM users WHERE email = ?", user.email)
            rsCheck.next()
            if (rsCheck.getInt(1) > 0) {
                throw AlreadyExistsException("User already exists")
            }


            val token = UUID.randomUUID().toString()
            val rs = executeQuery(
                it,
                "INSERT INTO users (token, name, email) VALUES (?, ?, ?) RETURNING uid",
                token,
                user.name,
                user.email
            )
            rs.next()

        }
    }

    override fun getAllUsers(): MutableList<User> =//nova versão
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM users")
            val userList = mutableListOf<User>()
            while (rs.next()) {
                userList.add(
                    User(
                        rs.getInt("uid"),
                        rs.getString("token"),
                        rs.getString("name"),
                        rs.getString("email")
                    )
                )
            }
            return@dbOperation userList
        }




    override fun validateToken(token: String?): User? =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM users WHERE token = ?", token!!)
            return@dbOperation if (rs.next()) {
                User(
                    rs.getInt("uid"),
                    rs.getString("token"),
                    rs.getString("name"),
                    rs.getString("email")
                )
            } else {
                null
            }
        }


    override fun getClub(clubId: Int): Club? =  //feito
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM clubs WHERE cid = ?", clubId)
            return@dbOperation if (rs.next()) {
                Club(
                    rs.getInt("cid"),
                    rs.getString("name"),
                    rs.getInt("owner")
                )
            } else {
                null
            }
        }


    override fun getAllClubs(skip: Int, limit: Int): MutableList<Club> =  //feito
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM clubs OFFSET ? LIMIT ?", skip, limit)
            val list = mutableListOf<Club>()
            while (rs.next()) {
                list.add(
                    Club(
                        rs.getInt("cid"),
                        rs.getString("name"),
                        rs.getInt("owner")
                    )
                )
            }
            list
        }

    override fun auxiliaryGetAllClubs(): MutableList<Club> =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM clubs")
            val clubsList = mutableListOf<Club>()
            while (rs.next()) {
                clubsList.add(
                    Club(
                        rs.getInt("cid"),
                        rs.getString("name"),
                        rs.getInt("owner"),
                    )
                )
            }
            return@dbOperation clubsList
        }


    override fun newClub(club : Club) {
        dbOperation {
            val rs = executeQuery(
                it,
                "INSERT INTO clubs ( name, owner) VALUES ( ?, ?) RETURNING cid",
                club.name,
                club.owner
            )
            rs.next()
        }
    }

    override fun newCourt(court: Court) {
        dbOperation {
            val rs = executeQuery(
                it,
                "INSERT INTO courts ( name, cid) VALUES ( ?, ?) RETURNING crid",
                court.name,
                court.cid
            )
            rs.next()
        }
    }

    override fun getAllCourts(): MutableList<Court> =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM courts")
            val courtsList = mutableListOf<Court>()
            while (rs.next()) {
                courtsList.add(
                    Court(
                        rs.getString("name"),
                        rs.getInt("cid"),
                        rs.getInt("crid"),
                    )
                )
            }
            return@dbOperation courtsList
        }


    override fun getInfoOfACourt(crid: Int): Court? =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM courts WHERE crid = ?", crid)
            if (rs.next())
                Court(
                    rs.getString("name"),
                    rs.getInt("cid"),
                    rs.getInt("crid")
                )
            else null
        }


    override fun getTheCourtsInAGivenClub(cid: Int, skip: Int, limit: Int): List<Court>? =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM courts WHERE cid = ? OFFSET ? LIMIT ?", cid, skip, limit)
            val list = mutableListOf<Court>()
            while (rs.next()) {
                list.add(
                    Court(
                        rs.getString("name"),
                        rs.getInt("cid"),
                        rs.getInt("crid")
                    )
                )
            }
            list
        }

    override fun getRental(rentalId: Int): Rental? =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM rentals WHERE rid = ?", rentalId)
            if (rs.next()) {
                val rawDate = rs.getString("date").replace(" ", "T")
                val date = LocalDateTime.parse(rawDate)

                Rental(
                    rs.getInt("rid"),
                    rs.getInt("uid"),
                    rs.getInt("cid"),
                    rs.getInt("crid"),
                    date,
                    rs.getInt("duration")
                )
            } else {
                null
            }
        }

    override fun deleteRental(rentalId: Int): Int? =
        dbOperation {
            // Realiza a operação de DELETE na tabela 'rentals' onde 'rid' é igual ao rentalId
            val rs = executeQuery(it, "DELETE FROM rentals WHERE rid = ? RETURNING rid", rentalId)

            // Verifica se a exclusão foi bem-sucedida
            return@dbOperation if (rs.next()) {
                // Retorna o ID do aluguel excluído (rid)
                rs.getInt("rid")
            } else {
                // Retorna null caso o aluguel não seja encontrado
                null
            }
        }

    override fun updateRental(rentalId: Int, date: LocalDateTime?, duration: Int?): Rental? {
        return dbOperation { con ->
            // Inicializa a query e a lista de parâmetros
            val query = StringBuilder("UPDATE rentals SET ")
            val params = mutableListOf<Any>()

            // Adiciona 'date' à query se for fornecido
            if (date != null) {
                query.append("date = ?, ")
                params.add(date.toJavaLocalDateTime())
            }

            // Adiciona 'duration' à query se for fornecido
            if (duration != null) {
                query.append("duration = ?, ")
                params.add(duration)
            }

            // Verifica se há alguma atualização para fazer
            if (params.isEmpty()) {
                return@dbOperation null
            }

            // Remove a última vírgula e espaço, pois foi a última coluna
            query.setLength(query.length - 2)

            // Adiciona a cláusula WHERE
            query.append(" WHERE rid = ? RETURNING rid, uid, cid, crid, date, duration")
            params.add(rentalId)

            // Prepara e executa a query
            val stmt = con.prepareStatement(query.toString())

            // Passa os parâmetros para o PreparedStatement
            params.forEachIndexed { index, param ->
                when (param) {
                    is Int -> stmt.setInt(index + 1, param)
                    is LocalDateTime -> stmt.setObject(index + 1, param)
                }
            }

            // Executa a consulta e retorna o resultado
            val rs = stmt.executeQuery()

            // Se a consulta retornar resultados, cria o objeto Rental
            return@dbOperation if (rs.next()) {
                Rental(
                    rs.getInt("rid"),
                    rs.getInt("uid"),
                    rs.getInt("cid"),
                    rs.getInt("crid"),
                    rs.getObject("date", LocalDateTime::class.java),
                    rs.getInt("duration")
                )
            } else {
                null
            }
        }
    }



    override fun getAllRentals(): List<Rental> =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM rentals")
            val rentalsList = mutableListOf<Rental>()
            while (rs.next()) {
                val rawDate = rs.getString("date").replace(" ", "T")
                val date = LocalDateTime.parse(rawDate)
                rentalsList.add(
                    Rental(
                        rs.getInt("id"),
                        rs.getInt("user"),
                        rs.getInt("cid"),
                        rs.getInt("crid"),
                        date,
                        rs.getInt("duration"),
                    )
                )
            }
            return@dbOperation rentalsList
        }



    override fun newRental(rental: Rental) {
        dbOperation {
            val javaDate = rental.date.toJavaLocalDateTime()

            val rs = executeQuery(
                it,
                "INSERT INTO rentals (uid, cid, crid, date, duration) VALUES (?, ?, ?, ?, ?) RETURNING rid",
                rental.user,
                rental.cid,
                rental.crid,
                javaDate,
                rental.duration
            )

            rs.next()

        }
    }


    override fun getListOfRentalsByUser(userId: Int, skip: Int, limit: Int): List<Rental> =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM rentals WHERE uid = ? OFFSET ? LIMIT ?", userId, skip, limit)
            val list = mutableListOf<Rental>()

            while (rs.next()) {
                val rawDate = rs.getString("date").replace(" ", "T")
                val date = LocalDateTime.parse(rawDate)

                list.add(
                    Rental(
                        rs.getInt("rid"),
                        rs.getInt("uid"),
                        rs.getInt("crid"),
                        rs.getInt("cid"),
                        date,
                        rs.getInt("duration")
                    )
                )
            }
            list
        }


    override fun getAvailableHours(cid: Int, crid: Int, date: LocalDate): List<Int> =
        dbOperation {
            val rs = executeQuery(
                it,
                "SELECT EXTRACT(HOUR FROM date) as hour FROM rentals WHERE crid = ? AND DATE(date) = ?",
                crid,
                date.toString()
            )
            val bookedHours = mutableListOf<Int>()
            while (rs.next()) {
                bookedHours.add(rs.getInt("hour"))
            }
            val hours = (0..23).filterNot { it in bookedHours }
            hours
        }

    override fun getRentalsByDate(cid: Int, crid: Int, date: LocalDate?, skip: Int, limit: Int): List<Rental> =
        dbOperation {
            val query =
                if (date != null) "SELECT * FROM rentals WHERE crid = ? AND DATE(date) = ? OFFSET ? LIMIT ?" else "SELECT * FROM rentals WHERE crid = ? OFFSET ? LIMIT ?"
            val rs = if (date != null)
                executeQuery(it, query, crid, date.toString(), skip, limit)
            else
                executeQuery(it, query, crid, skip, limit)

            val list = mutableListOf<Rental>()
            while (rs.next()) {
                val rawDate = rs.getString("date").replace(" ", "T")
                val date = LocalDateTime.parse(rawDate)


                list.add(
                    Rental(
                        rs.getInt("rid"),
                        rs.getInt("uid"),
                        0,
                        rs.getInt("cid"),
                        date,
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