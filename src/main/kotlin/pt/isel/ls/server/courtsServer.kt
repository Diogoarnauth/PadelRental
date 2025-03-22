package pt.isel.ls.http

import ClubService
import ClubWebApi
import CourtsService
import CourtsWebApi
import RentalService
import RentalWebApi
import UserService
import UserWebApi
import org.http4k.routing.routes
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.slf4j.LoggerFactory
import pt.isel.ls.data.dataMem.PadelDataMem

private val logger = LoggerFactory.getLogger("pt.isel.ls.server.courtsServer")

fun main() {
/*
    val userService = UserService(userDataMem())
    val userWebApi = UserWebApi(userService)

    val clubService = ClubService(clubDataMem(), userDataMem())
    val clubWebApi = ClubWebApi(clubService)

    val rentalService = RentalService(RentalDataMem(),userDataMem(), clubDataMem(), CourtsDataMem())
    val rentalWebApi = RentalWebApi(rentalService)

    val courtService = CourtsService(CourtsDataMem(), clubDataMem())
    val courtsWebApi = CourtsWebApi(courtService)

 */

    val padelData = PadelDataMem()//Postgrees()

    val userService = UserService(padelData)
    val userWebApi = UserWebApi(userService)

    val clubService = ClubService(padelData)
    val clubWebApi = ClubWebApi(clubService)

    val rentalService = RentalService(padelData)
    val rentalWebApi = RentalWebApi(rentalService)

    val courtService = CourtsService(padelData)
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
