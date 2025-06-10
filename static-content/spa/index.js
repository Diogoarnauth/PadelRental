import router from "./router.js";
import handlers from "./handlers.js";

// For more information on ES6 modules, see https://www.javascripttutorial.net/es6/es6-modules/ or
// https://www.w3schools.com/js/js_modules.asp

window.addEventListener('load', loadHandler)
window.addEventListener('hashchange', hashChangeHandler)

function loadHandler(){
    router.addRouteHandler("home", handlers.getHome)
    router.addRouteHandler("login", handlers.login)
    router.addRouteHandler("signup", handlers.signup)
    router.addRouteHandler("clubs", handlers.club.getClubs)
    router.addRouteHandler("club/create", handlers.club.createClub)
    router.addRouteHandler("club/:cid", handlers.club.getClub)
    router.addRouteHandler("court/club/:cid/create", handlers.court.createCourt)
    router.addRouteHandler("court/club/:cid",handlers.court.getCourts)
    router.addRouteHandler("courts/court/:crid",handlers.court.getCourt)
    router.addRouteHandler("rental/club/:cid/court/:crid/create", handlers.rental.createRental)
    router.addRouteHandler("rental/:rid/eraser/user/:uid", handlers.rental.deleteRental)
    router.addRouteHandler("rental/:rid/update", handlers.rental.updateRental)
    router.addRouteHandler("rental/user/:userId", handlers.rental.getListOfRentalsByUser)
    router.addRouteHandler("rental/club/:cid/court/:crid",handlers.rental.getRentalsCourt)
    router.addRouteHandler("rental/:rid", handlers.rental.getRental)
    router.addRouteHandler("user/:id", handlers.user.getUser)
    router.addRouteHandler("availableHours/club/:cid/court/:crid", handlers.rental.getAvailableHours)




    router.addDefaultNotFoundRouteHandler(() => window.location.hash = "home")

    hashChangeHandler()
}

function hashChangeHandler(){

    //console.log("entrou no hashChangeHandler")
    const mainContent = document.getElementById("mainContent")
    const path =  window.location.hash.replace("#", "")
    const navBar = document.getElementById("navBar")
    const {handler,id,params} = router.getRouteHandler(path)
    handler(mainContent,navBar,id,params)
}