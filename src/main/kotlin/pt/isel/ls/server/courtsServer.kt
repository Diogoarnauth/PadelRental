package pt.isel.ls.http

import CourtsRoutes
import RentalRoutes
import ClubRoutes
import USER
import UserRoutes
import UserService
import UserWebApi
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.slf4j.LoggerFactory
import userDataMem

private val logger = LoggerFactory.getLogger("pt.isel.ls.server.courtsServer")

fun main() {

    val userDataMem = userDataMem()
    val userService = UserService(userDataMem())

    //unificar depois as class pois ambas sao do mesmo ficheiro
    val userWebApi = UserWebApi(userService)
    val userRoutes = UserRoutes(userWebApi)

    val app =
        routes(
            ClubRoutes.clubRoutes,
            CourtsRoutes.courtsRoutes,
            RentalRoutes.rentalRoutes,
            userRoutes.userRoutes
        )

    val jettyServer = app.asServer(Jetty(8080)).start()
    logger.info("server started listening")

    readln()
    jettyServer.stop()

    logger.info("leaving Main")
}
