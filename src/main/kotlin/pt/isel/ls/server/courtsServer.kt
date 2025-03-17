package pt.isel.ls.http

import CourtsRoutes
import RentalRoutes
import ClubRoutes
import UserRoutes
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("pt.isel.ls.server.courtsServer")

fun main() {

    val app =
        routes(
            ClubRoutes.clubRoutes,
            CourtsRoutes.courtsRoutes,
            RentalRoutes.rentalRoutes,
            UserRoutes.userRoutes
        )

    val jettyServer = app.asServer(Jetty(8080)).start()
    logger.info("server started listening")

    readln()
    jettyServer.stop()

    logger.info("leaving Main")
}
