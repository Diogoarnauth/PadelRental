import { div, h1, h2, createNavBar, footer, span, h5, br, a, button, select, option, input} from "./DSL.js"
import user from "./handlers/userHandler.js";
import club from "./handlers/clubHandler.js"
import court from "./handlers/courtHandler.js"
import rental from "./handlers/rentalHandler.js"

//const API_BASE_URL = "http://localhost:8080/"

import {
    API_BASE_URL,
    loadNavBar,
    pagination,
} from "../utils.js"

let selectedDate
let oldDate = 1

/*
function loadNavBar (navBar){
    let refs = [
        { href: '#home', text: 'Home', className: 'myNavLinkClass' },
        { href: '#clubs', text: 'Clubs', className: 'myNavLinkClass' }
    ]
    createNavBar(refs, navBar)

}

async function pagination(uri, listSize, incDec, mainContent, fun, i, navBar, id){
    console.log("<PAGINATION> listSize", listSize)
    console.log("<PAGINATION> i", i)
    console.log("0")

    const skip = i * listSize;
    console.log("skip", skip)
    console.log("skip", uri + "skip=" + skip + "&limit=" + listSize)
    const data = await fetch(uri + "skip=" + skip + "&limit=" + listSize);

    console.log("data", data)

    const info = await data.json();
    console.log("1")

    const container = document.createElement("div");
    container.className = "container";
console.log("2")
    const secondSkip = skip + listSize;
    const secondData = await fetch(uri + "skip=" + secondSkip + "&limit=" + listSize);
    const secondInfo = await secondData.json();

    console.log("secondInfo",secondInfo)

    if(secondInfo.length){
        console.log("dentro da condição butão next")

        const buttonNext = document.createElement("button");
        buttonNext.textContent = "Next";
        buttonNext.className = "btn btn-secondary mt-3";
        buttonNext.onclick = () => {
            incDec(true)
            console.log("haiuwfWIUFHAWOFAWOF", navBar, id)
            fun(mainContent , navBar, id);  // Chama a função novamente com o valor atualizado de i
        };
        container.appendChild(buttonNext);
    }
    console.log("3")

    if(i > 0){
        const buttonPrevious = document.createElement("button");
        buttonPrevious.textContent = "Previous";
        buttonPrevious.className = "btn btn-secondary mt-3";
        buttonPrevious.onclick = () => {
            incDec()
            fun(mainContent, navBar, id);  // Chama a função novamente com o valor atualizado de i
        };
        container.appendChild(buttonPrevious);
    }
console.log("4")
    mainContent.replaceChildren(container);
    return info// Retorna o valor atualizado de i
}
*/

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