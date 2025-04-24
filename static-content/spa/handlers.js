import { div, h1, createNavBar, footer, span, h5, br, a, button } from "./DSL.js"

const API_BASE_URL = "http://localhost:8080/"

let iClubsList = 0
let iCourtsList = 0
let iCourtRentalList = 0
let iUserRentalList = 0

let clubsListSize = 3
let courtsListSize = 3
let courtRentalsListSize = 3
let userRentalListSize = 3

function loadNavBar (navBar){
    let refs = [
        { href: '#home', text: 'Home', className: 'myNavLinkClass' },
        { href: '#clubs', text: 'Clubs', className: 'myNavLinkClass' }
    ]
    createNavBar(refs, navBar)

}


function incDecClubsPage(valid){ // valid -> inc, !valid -> dec
    if(valid){
        iClubsList = iClubsList + 1
    }
    else{
        iClubsList = iClubsList - 1
    }
}
function incDecCourtsPage(valid){ // valid -> inc, !valid -> dec
    if(valid){
        iCourtsList = iCourtsList + 1
    }
    else{
        iCourtsList = iCourtsList - 1
    }
}
function incDecCourtsRentalListPage(valid){
    if (valid){
        iCourtRentalList = iCourtRentalList + 1
    } else{
        iCourtRentalList = iCourtRentalList - 1
    }
}
function incDecUserRentalListPage(valid){
    if (valid){
        iUserRentalList = iUserRentalList + 1
    } else{
        iUserRentalList = iUserRentalList - 1
    }
}


function getHome(mainContent, navBar) {
    console.log("getHome")

    loadNavBar(navBar)

    const footerElement = footer(
        { className: "footer mt-auto py-3 fixed-bottom", style: "background-color: white" },
        div(
            { className: "container d-flex justify-content-center" },
            span({ className: "myFooterClass" }, "© 2025 Diogo Leitão - Carolina  Coelho - Renata Castanheira. All rights reserved.")
        )
    )
    let text
    text = "Welcome to the Padel App! Please login to access the full functionality of the app."
    const divElement = div(
        { className: "centered fs-4" },
        h1({ style: "color: black;" }, "Home"),
        br(),
        h5({ style: "color: black;text-align: center;" }, text),
        footerElement
    )
    mainContent.replaceChildren(divElement)
}

async function pagination(uri, listSize, incDec, mainContent, fun, i, navBar, id){
    const skip = i * listSize;
    const data = await fetch(uri + "?skip=" + skip);
    const info = await data.json();

    const container = document.createElement("div");
    container.className = "container";

    const secondSkip = skip + listSize;
    const secondData = await fetch(uri + "?skip=" + secondSkip);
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

    mainContent.replaceChildren(container);
    return info// Retorna o valor atualizado de i
}

async function getClubs(mainContent, navBar) {
    loadNavBar(navBar)
    console.log("getClubs")

    const clubsInfo = await pagination(
        API_BASE_URL + "clubs",
        clubsListSize,
        incDecClubsPage,
        mainContent,
        getClubs,
        iClubsList,
        navBar
    )

    const cards = clubsInfo.map(club =>
        div({ className: "card p-3 mb-3" },
            h1({ className: "h5" }, club.name),
            a({ href: "#club/" + club.cid }, "Ver detalhes")
        )
    )

    const mainContainer = div(
        { className: "container" },
        h1({ className: "mt-3" }, "Clubs"),
        ...cards
    )

    mainContent.appendChild(mainContainer)
}


async function getClub(mainContent, navBar, id) {
    loadNavBar(navBar)
    console.log("getClub")

    const cid = id.cid
    const clubRes = await fetch(API_BASE_URL + "club/" + cid)
    const clubInfo = await clubRes.json()

    const userRes = await fetch(API_BASE_URL + "user/" + clubInfo.owner)
    const userInfo = await userRes.json()
    console.log("userInfo", userInfo)

    const container = div(
        { className: "container mt-3" },
        h1({}, "Detalhes do Clube"),
        div({},
            div({}, "Nome: " + clubInfo.name),
            div({}, "Owner: " + userInfo.name),
            a({ href: "#court/club/" + cid }, "Ver lista courts")
        ),
        button(
            { className: "btn btn-secondary mt-3", onclick: () => window.location.hash = "user/" + userInfo.uid },
            "Ver owner Details"
        )
    )

    mainContent.replaceChildren(container)
}


async function getCourts(mainContent, navBar, id) {
    console.log("ahhhhhhhhh navBar", navBar)
    console.log("ahhhhhhhhh id", id)
    console.log("getCourts")
    loadNavBar(navBar)

    const cid = id.cid
    const courtsInfo = await pagination(
        API_BASE_URL + "courts/club/" + cid,
        courtsListSize,
        incDecCourtsPage,
        mainContent,
        getCourts,
        iCourtsList,
        navBar,
        id
    )

    console.log("courts", courtsInfo)

    const courtCards = courtsInfo.map(court =>
        div({ className: "card p-3 mb-3" },
            div({}, court.name),
            a({ href: "#court/" + court.crid }, "Ver detalhes")
        )
    )

    const backButton = button(
        { className: "btn btn-secondary mt-3", onclick: () => window.location.hash = "club/" + cid },
        "Voltar ao clube"
    )

    const mainContainer = div(
        { className: "container mt-3" },
        h1({}, "Courts"),
        ...courtCards,
        backButton
    )

    mainContent.appendChild(mainContainer)
}


async function getCourt(mainContent, navBar, id) {
    console.log("getCourt")
    loadNavBar(navBar)

    const crid = id.crid

    const courtRes = await fetch(API_BASE_URL + "courts/" + crid)
    const courtInfo = await courtRes.json()

    const clubRes = await fetch(API_BASE_URL + "club/" + courtInfo.cid)
    const clubInfo = await clubRes.json()

    const courtDetails = div(
        {},
        div({}, "Nome: " + courtInfo.name),
        div({}, "CLUB: " + clubInfo.name),
        a({ href: "#rental/" + courtInfo.cid + "/" + id.crid }, "Ver rentals")
    )

    const backButton = button(
        { className: "btn btn-secondary mt-3", onclick: () => window.location.hash = "club/" + courtInfo.cid },
        "Voltar ao clube"
    )

    const container = div(
        { className: "container mt-3" },
        h1({}, "Detalhes do Court"),
        courtDetails,
        backButton
    )

    mainContent.replaceChildren(container)
}


async function getRentalsCourt(mainContent, navBar, id) {
    console.log("getRentalCourt")
    loadNavBar(navBar)
    const cid = id.cid
    const crid = id.crid

    const rentalsInfo = await pagination(API_BASE_URL + "rental/" + cid + "/" + crid, courtRentalsListSize, incDecCourtsRentalListPage, mainContent, getRentalsCourt, iCourtRentalList, navBar,id);

    console.log ("rentals",rentalsInfo)

    const mainContainer = document.createElement("div")
    const h1 = document.createElement("h1")
    h1.textContent = "Rentals By Date"
    mainContainer.appendChild(h1)


    for (const rental of rentalsInfo) {
        const userRes = await fetch(API_BASE_URL + "user/" + rental.user)
        const userInfo = await userRes.json()

        const card = document.createElement("div")
        card.className = "card"

        const user = document.createElement("p")
        user.textContent = "USER: " + userInfo.name

        const date = document.createElement("p")
        date.textContent = "DATE: " + rental.date

        const duration = document.createElement("p")
        duration.textContent = "DURATION: " + rental.duration

        const link = document.createElement("a")
        link.href = "#rental/" + rental.id
        link.textContent = "Ver rental"

        card.appendChild(user)
        card.appendChild(date)
        card.appendChild(duration)
        card.appendChild(link)

        mainContainer.appendChild(card)
    }

    const buttonBack = document.createElement("button")
    buttonBack.textContent = "Voltar ao court"
    buttonBack.className = "btn btn-secondary mt-3"
    buttonBack.onclick = () => {
        window.location.hash = "court/" + id.crid
    }
    mainContainer.appendChild(buttonBack)

    mainContent.appendChild(mainContainer)
}

async function getRental(mainContent, navBar, id) {
    console.log("getRental")
    loadNavBar(navBar)

    const rid = id.rid

    const rentalRes = await fetch(API_BASE_URL + "rental/" + rid)
    const rentalInfo = await rentalRes.json()

    const container = document.createElement("div")
    const h1 = document.createElement("h1")
    h1.textContent = "Detalhes do Rental"
    container.appendChild(h1)

    const ul = document.createElement("ul")

    const userRes = await fetch(API_BASE_URL + "user/" + rentalInfo.user)
    const userInfo = await userRes.json()

    const user = document.createElement("p")
    user.textContent = "USER: " + userInfo.name
    ul.appendChild(user)

    const clubRes = await fetch(API_BASE_URL + "club/" + rentalInfo.cid)
    const clubInfo = await clubRes.json()

    const cid = document.createElement("p")
    cid.textContent = "CLUB: " + clubInfo.name
    ul.appendChild(cid)

    const courtRes = await fetch(API_BASE_URL + "courts/" + rentalInfo.crid)
    const courtInfo = await courtRes.json()

    const crid = document.createElement("p")
    crid.textContent = "COURT: " + courtInfo.name
    ul.appendChild(crid)

    const date = document.createElement("p")
    date.textContent = "DATE: " + rentalInfo.date
    ul.appendChild(date)

    const duration = document.createElement("p")
    duration.textContent = "DURATION: " + rentalInfo.duration
    ul.appendChild(duration)

    const buttonBackCourt = document.createElement("button")
    buttonBackCourt.textContent = "Voltar ao court"
    buttonBackCourt.className = "btn btn-secondary mt-3"
    buttonBackCourt.onclick = () => {
        window.location.hash = "court/" + rentalInfo.crid
    }
    container.appendChild(buttonBackCourt)

    const buttonBackUser = document.createElement("button")
    buttonBackUser.textContent = "Ver User details"
    buttonBackUser.className = "btn btn-secondary mt-3"
    buttonBackUser.onclick = () => {
        window.location.hash = "user/" + rentalInfo.user
    }
    container.appendChild(buttonBackUser)

    container.appendChild(ul)


    mainContent.replaceChildren(container)
}

async function getUser(mainContent, navBar, id) {
    console.log("getUser")
    loadNavBar(navBar)

    const uid = id.id

    const userRes = await fetch(API_BASE_URL + "user/" + uid)
    const userInfo = await userRes.json()

    const container = document.createElement("div")
    const h1 = document.createElement("h1")
    h1.textContent = "Detalhes do User"
    container.appendChild(h1)

    const ul = document.createElement("ul")

    const name = document.createElement("p")
    name.textContent = "Name: " + userInfo.name
    ul.appendChild(name)

    const email = document.createElement("p")
    email.textContent = "Email: " + userInfo.email
    ul.appendChild(email)

    const linkCourt = document.createElement("a")
    linkCourt.href = "#rental/list/" + id.id
    linkCourt.textContent = "Ver rentals deste User"
    ul.appendChild(linkCourt)



    container.appendChild(ul)
    mainContent.replaceChildren(container)
}

async function getListOfRentalsByUser(mainContent, navBar, id) {
    console.log("Entrou no getListOfRentalsByUser")
    console.log("userId", id.userId)
    loadNavBar(navBar)

    const uid = id.userId

    const rentalsInfo = await pagination(API_BASE_URL + "rental/list/" + uid, userRentalListSize, incDecUserRentalListPage, mainContent, getListOfRentalsByUser, iUserRentalList, navBar, id);

    const mainContainer = document.createElement("div")

    const h1 = document.createElement("h1")
    h1.textContent = "Rentals By User"
    mainContainer.appendChild(h1)


    for (const rental of rentalsInfo) {
        const card = document.createElement("div")
        card.className = "card"

        const userRes = await fetch(API_BASE_URL + "user/" + rental.user)
        const userInfo = await userRes.json()

        const user = document.createElement("p")
        user.textContent = "USER: " + userInfo.name

        const clubRes = await fetch(API_BASE_URL + "club/" + rental.cid)
        const club = await clubRes.json()

        const cid = document.createElement("p")
        cid.textContent = "CLUB: " + club.name

        const courtRes = await fetch(API_BASE_URL + "courts/" + rental.crid)
        const court = await courtRes.json()

        const crid = document.createElement("p")
        crid.textContent = "COURT: " + court.name

        const date = document.createElement("p")
        date.textContent = "DATE: " + rental.date

        const duration = document.createElement("p")
        duration.textContent = "DURATION: " + rental.duration

        const link = document.createElement("a")
        link.href = "#rental/" + rental.id
        link.textContent = "Ver rental"

        card.appendChild(user)
        card.appendChild(cid)
        card.appendChild(crid)
        card.appendChild(date)
        card.appendChild(duration)
        card.appendChild(link)

        mainContainer.appendChild(card)
    }



    console.log("user:" + id.user)

    const buttonBack = document.createElement("button")
    buttonBack.textContent = "Voltar ao User Details"
    buttonBack.className = "btn btn-secondary mt-3"
    buttonBack.onclick = () => {
        window.location.hash = "user/" + id.userId
    }

    mainContainer.appendChild(buttonBack)
    mainContent.appendChild(mainContainer)
}


export const handlers = {
    getHome,
    getClubs,
    getClub,
    getCourts,
    getCourt,
    getRentalsCourt,
    getRental,
    getUser,
    getListOfRentalsByUser
}

export default handlers