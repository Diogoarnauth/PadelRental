package pt.isel.ls.http

import ClubService
import ClubWebApi
import CourtsDataMem
import CourtsService
import CourtsWebApi
import RentalDataMem
import RentalService
import RentalWebApi
//import RentalWebApi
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

    val clubService = ClubService(clubDataMem(), userDataMem())
    val clubWebApi = ClubWebApi(clubService)

    val rentalService = RentalService(RentalDataMem(),userDataMem(), clubDataMem(), CourtsDataMem())
    val rentalWebApi = RentalWebApi(rentalService)

    val courtService = CourtsService(CourtsDataMem(), clubDataMem())
    val courtsWebApi = CourtsWebApi(courtService)

    val app =
        routes(
            clubWebApi.clubRoutes,
            courtsWebApi.courtsRoutes,
            rentalWebApi.rentalRoutes,
            userWebApi.userRoutes
        )

    val jettyServer = app.asServer(Jetty(8080)).start()
    logger.info("server started listening")

    readln()
    jettyServer.stop()

    logger.info("leaving Main")
}
