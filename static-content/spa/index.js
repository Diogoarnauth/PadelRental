import router from "./router.js";
import handlers from "./handlers.js";

// For more information on ES6 modules, see https://www.javascripttutorial.net/es6/es6-modules/ or
// https://www.w3schools.com/js/js_modules.asp

window.addEventListener('load', loadHandler)
window.addEventListener('hashchange', hashChangeHandler)

function loadHandler(){

    router.addRouteHandler("home", handlers.getHome)
    router.addRouteHandler("clubs", handlers.getClubs)
    router.addRouteHandler("club/create", handlers.createClub)
    router.addRouteHandler("club/:cid", handlers.getClub)
    router.addRouteHandler("court/club/:cid/create", handlers.createCourt)
    router.addRouteHandler("court/club/:cid",handlers.getCourts)
    router.addRouteHandler("courts/court/:crid",handlers.getCourt)
    router.addRouteHandler("rental/club/:cid/court/:crid/create", handlers.createRental)
    router.addRouteHandler("rental/:rid/eraser/user/:uid", handlers.deleteRental)
    router.addRouteHandler("rental/:rid/update", handlers.updateRental)
    router.addRouteHandler("rental/user/:userId", handlers.getListOfRentalsByUser)
    router.addRouteHandler("rental/club/:cid/court/:crid",handlers.getRentalsCourt)
    router.addRouteHandler("rental/:rid", handlers.getRental)
    router.addRouteHandler("user/:id", handlers.getUser)
    router.addRouteHandler("availableHours/club/:cid/court/:crid", handlers.getAvailableHours)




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