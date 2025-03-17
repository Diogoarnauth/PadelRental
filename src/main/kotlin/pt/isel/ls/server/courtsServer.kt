package pt.isel.ls.http

import CourtsRoutes
import RentalRoutes
import ClubRoutes
import UserService
import UserWebApi
import org.http4k.routing.routes
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.slf4j.LoggerFactory
import userDataMem

private val logger = LoggerFactory.getLogger("pt.isel.ls.server.courtsServer")

fun main() {

    val userDataMem = userDataMem()
    val userService = UserService(userDataMem())
    val userWebApi = UserWebApi(userService)


    val app =
        routes(
            ClubRoutes.clubRoutes,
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
