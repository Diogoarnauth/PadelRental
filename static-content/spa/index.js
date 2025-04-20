import router from "./router.js";
import handlers from "./handlers.js";

// For more information on ES6 modules, see https://www.javascripttutorial.net/es6/es6-modules/ or
// https://www.w3schools.com/js/js_modules.asp

window.addEventListener('load', loadHandler)
window.addEventListener('hashchange', hashChangeHandler)

function loadHandler(){

    router.addRouteHandler("home", handlers.getHome)
    router.addRouteHandler("club", handlers.getClubs)
    router.addDefaultNotFoundRouteHandler(() => window.location.hash = "home")
    

    hashChangeHandler()
}

function hashChangeHandler(){

    console.log("entrou no hashChangeHandler")
    const mainContent = document.getElementById("mainContent")
    const path =  window.location.hash.replace("#", "")
    const navBar = document.getElementById("navBar")
    const handler = router.getRouteHandler(path)
    handler(mainContent,navBar)
}