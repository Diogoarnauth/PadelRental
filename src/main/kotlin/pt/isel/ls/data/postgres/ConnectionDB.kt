package pt.isel.ls.data.postgres

import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection

class ConnectionDB { // classe responsável pela conexão á BD
    companion object {
        // tenta obter a URL da BD através da variável de ambiente
        private val dbUrl =
            "jdbc:postgresql://localhost:5434/postgres?user=bichosBonitos&password=bichosBonitos"
                ?: throw IllegalStateException("Database URL is not set")

        private val dataSource by lazy {
            // O lazy faz com que a variável seja inicializada apenas na primeira vez que for utilizada
            PGSimpleDataSource().apply {
                // criação e configuração de uma fonte de dados PGSimpleDataSource, para conectar ao PostgresSQL
                setURL(dbUrl)
            }
        }
    }

    fun getCon(): Connection = dataSource.connection // abrir uma nova conexão com o banco de dados
}
