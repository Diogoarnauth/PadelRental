import { div, h1, h2, createNavBar, footer, span, h5, br, a, button, select, option, input} from "./DSL.js"
import user from "./handlers/userHandler.js";
import club from "./handlers/clubHandler.js"
import court from "./handlers/courtHandler.js"
import rental from "./handlers/rentalHandler.js"

import {
    API_BASE_URL,
    loadNavBar,
    pagination,
} from "../utils.js"

let selectedDate
let oldDate = 1

function getHome(mainContent, navBar) {
    console.log("getHome")

    loadNavBar(navBar)


    const footerElement = footer(
        { className: "footer mt-auto py-3 fixed-bottom bg-transparent text-white" },
        div(
            { className: "container d-flex justify-content-center" },
            span({ className: "myFooterClass" }, "© 2025 Diogo Leitão - Carolina Coelho - Renata Castanheira. All rights reserved.")
        )
    )

    const text = "Welcome to the Padel App! Please login to access the full functionality of the app."

    const inputElement = input({
        type: "text",
        id: "clubNameInput",
        placeholder: "Enter club name...",
        className: "form-control mb-2"
    })

    const buttonElement = button(
        {
            className: "btn btn-primary mb-3",
            onclick: () => {
                const name = document.getElementById("clubNameInput").value
                if (name.trim() !== "") {
                    getClubByName(mainContent, navBar, name)
                }
            }
        },
        "Search Club"
    )

    const divElement = div(
        { className: "home-background text-white text-center fs-4" },
        h1({}, "Home"),
        br(),
        h5({}, text),
        div({ className: "text-center" }, inputElement, br(), buttonElement),
        footerElement
    )

    mainContent.replaceChildren(divElement)
}



export const handlers = {
    getHome,
    user,
    club,
    court,
    rental,
    //getRentalsCourt,
    //getRental,
    //getUser,
    //getListOfRentalsByUser,
    //getAvailableHours,
    //createClub,
    //createCourt,
    //createRental,
    //deleteRental,
    //updateRental
}

export default handlers