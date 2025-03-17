package pt.isel.ls.http

import CourtsRoutes
import RentalRoutes
import ClubService
import ClubWebApi
import UserService
import UserWebApi
import clubDataMem
import org.http4k.routing.routes
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.slf4j.LoggerFactory
import userDataMem

private val logger = LoggerFactory.getLogger("pt.isel.ls.server.courtsServer")

fun main() {

    val userService = UserService(userDataMem())
    val userWebApi = UserWebApi(userService)
    val clubService = ClubService(clubDataMem())
    val clubWebApi = ClubWebApi(clubService)


    val app =
        routes(
            clubWebApi.clubRoutes,
            CourtsRoutes.courtsRoutes,
            RentalRoutes.rentalRoutes,
            userWebApi.userRoutes
        )

    val jettyServer = app.asServer(Jetty(8080)).start()
    logger.info("server started listening")

    readln()
    jettyServer.stop()

    logger.info("leaving Main")
}
