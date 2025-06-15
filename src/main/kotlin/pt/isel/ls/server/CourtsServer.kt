package pt.isel.ls.http
import ClubService
import ClubWebApi
import CourtsService
import CourtsWebApi
import RentalService
import RentalWebApi
import UserService
import UserWebApi
import org.http4k.routing.ResourceLoader
import org.http4k.routing.ResourceLoader.Companion.Classpath
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.routing.singlePageApp
import org.http4k.routing.static
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.slf4j.LoggerFactory
import pt.isel.ls.data.dataMem.PadelDataMem
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.IRentalData
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.postgres.PostgresData

private val docsRoute = "/docs" bind static(Classpath("public"))

private val logger = LoggerFactory.getLogger("pt.isel.ls.server.courtsServer")

fun main() {
    println("Início do main()")

    val padelData =PadelDataMem() // PostgresData() //PadelDataMem()
    println("Criado padelData")


    val staticRoutes = singlePageApp(ResourceLoader.Directory("static-content/spa"))
    println("staticRoutes ok")

    val userService = UserService(padelData as IUserData)
    println("User service ok")

    val userWebApi = UserWebApi(userService)

    val clubService = ClubService(padelData as IClubData, padelData as IUserData)
    val clubWebApi = ClubWebApi(clubService)

    val rentalService = RentalService(padelData as IRentalData, padelData as IUserData, padelData as IClubData, padelData as ICourtsData)
    val rentalWebApi = RentalWebApi(rentalService)

    val courtService = CourtsService(padelData as ICourtsData, padelData as IClubData, padelData as IUserData)
    val courtsWebApi = CourtsWebApi(courtService)

    val app =
        routes(
            clubWebApi.clubRoutes,
            courtsWebApi.courtsRoutes,
            rentalWebApi.rentalRoutes,
            userWebApi.userRoutes,
            docsRoute,
            staticRoutes,
        )

    val jettyServer = app.asServer(Jetty(8080)).start()
    println("Servidor iniciado")
    logger.info("server started listening")

    readln()
    jettyServer.stop()

    println("Servidor parado")
    logger.info("leaving Main")
}
