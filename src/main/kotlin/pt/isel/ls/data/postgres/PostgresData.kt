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


    override fun newUser(name: String, email: String): List<String> =  //feito
        dbOperation {

            val rsCheck = executeQuery(it, "SELECT COUNT(*) FROM users WHERE email = ?", email)
            rsCheck.next()
            if (rsCheck.getInt(1) > 0) {
                throw AlreadyExistsException("User already exists")
            }


            val token = UUID.randomUUID().toString()
            val rs = executeQuery(
                it,
                "INSERT INTO users (token, name, email) VALUES (?, ?, ?) RETURNING uid",
                token,
                name,
                email
            )
            rs.next()
            val newId = rs.getInt(1)
            listOf(token, newId.toString())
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

    override fun newClub(name: String, owner: Int): Int =
        dbOperation {
            val rs = executeQuery(
                it,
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
            val rs = executeQuery(
                it,
                "INSERT INTO courts ( name, cid) VALUES ( ?, ?) RETURNING crid",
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

    override fun updateRental(rentalId: Int, date: LocalDateTime?, duration: Int?): Rental? =
        dbOperation {
            // Prepara a consulta SQL para atualização
            val query = buildString {
                append("UPDATE rentals SET ")
                var fields = mutableListOf<String>()
                var params = mutableListOf<Any>()

                // Se a data for fornecida, adiciona a cláusula SET para 'date'
                if (date != null) {
                    fields.add("date = ?")
                    params.add(date.toJavaLocalDateTime())
                }

                // Se a duração for fornecida, adiciona a cláusula SET para 'duration'
                if (duration != null) {
                    fields.add("duration = ?")
                    params.add(duration)
                }

                // Se não houver campos para atualizar, retorna null
                if (fields.isEmpty()) {
                    return@dbOperation null
                }

                // Junta os campos para atualizar e adiciona a condição WHERE
                append(fields.joinToString(", "))
                append(" WHERE rid = ? RETURNING rid, uid, cid, crid, date, duration")
                params.add(rentalId)  // Adiciona o parâmetro 'rentalId' para o WHERE
            }

            // Executa a query com os parâmetros fornecidos
            val rs = executeQuery(it, query, *params.toTypedArray())

            // Se a consulta retornar um resultado, construa e retorne o objeto Rental atualizado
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
                null  // Se não encontrar o aluguel, retorna null
            }
        }



    override fun newRental(user: Int, cid: Int, crid: Int, date: LocalDateTime, duration: Int): Int =
        dbOperation {
            val javaDate = date.toJavaLocalDateTime()

            val rs = executeQuery(
                it,
                "INSERT INTO rentals (uid, cid, crid, date, duration) VALUES (?, ?, ?, ?, ?) RETURNING rid",
                user,
                cid,
                crid,
                javaDate,
                duration
            )

            rs.next()
            rs.getInt("rid")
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