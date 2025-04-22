import { div, h1, createNavBar, footer, span, h5, br } from "./DSL.js"

const API_BASE_URL = "http://localhost:8080/"

let iClubsList = 0
let iCourtsList = 0
let iCourtRentalList = 0
let iUserRentalList = 0

let clubsListSize = 3
let courtsListSize = 5
let courtRentalListSize = 1
let userRentalListSize = 5


function getHome(mainContent, navBar) {
console.log("getHome")
    let refs = [
        { href: '#home', text: 'Home', className: 'myNavLinkClass' },
        { href: '#clubs', text: 'Clubs', className: 'myNavLinkClass' }
    ]
    createNavBar(refs, navBar)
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

async function pagination(uri, listSize, i ,mainContent, fun ){

    const skip = i * listSize
    const data = await fetch (uri + "?skip" + skip)
    const info = await data.json()

    const container = document.createElement("div")
    container.className = "container"

    console.log("info", info.length)

    console.log ("info", info)
    console.log("listSize", listSize)

    const secondData = await fetch(uri + "?skip" + (skip+listSize))

   console.log("secondData", secondData)

    const secondInfo = await secondData.json()

    console.log("secondInfo", secondInfo)

    if(secondInfo.length){

        console.log("entrou no next")

        const buttonNext = document.createElement("button")
        buttonNext.textContent = "Next"
        buttonNext.className = "btn btn-secondary mt-3"
        buttonNext.onclick =  () => {
            iClubsList = iClubsList + 1
            fun(mainContent)
        }
        container.appendChild(buttonNext)
    }
    if(i > 0){
        //mostrar botão de next
        const buttonPrevious = document.createElement("button")
        buttonPrevious.textContent = "Previous"
        buttonPrevious.className = "btn btn-secondary mt-3"
        buttonPrevious.onclick =  () => {
            iClubsList = iClubsList - 1
            fun(mainContent)
        }
        container.appendChild(buttonPrevious)
    }


}

async function getClubs(mainContent) {
    console.log("getClubs")

    pagination(API_BASE_URL + "clubs", clubsListSize, iClubsList, mainContent, getClubs)
//const skip =  iClubsList*clubsListSize
    //const clubs = await fetch(API_BASE_URL + "clubs" + "?skip=" + skip)
    //const clubsInfo = await clubs.json()

        //const container = document.createElement("div")
        //container.className = "container"

    //console.log("clubsInfo", clubsInfo.length)
    //    console.log("clubsListSize", clubsListSize)

    //const secondClubs = await fetch(API_BASE_URL + "clubs" + "?skip=" + skip+clubsListSize)
    //const secondClubsInfo = await secondClubs.json()

    //console.log("secondClubsInfo", secondClubsInfo)
    /*
        if(secondClubsInfo.length){

        console.log("entrou no next")

        const buttonNext = document.createElement("button")
                buttonNext.textContent = "Next"
                buttonNext.className = "btn btn-secondary mt-3"
                buttonNext.onclick =  () => {
                    iClubsList = iClubsList + 1
                     getClubs(mainContent)
               }
               container.appendChild(buttonNext)
        }
        if(iClubsList > 0){
                //mostrar botão de next
                    const buttonPrevious = document.createElement("button")
                    buttonPrevious.textContent = "Previous"
                    buttonPrevious.className = "btn btn-secondary mt-3"
                    buttonPrevious.onclick =  () => {
                        iClubsList = iClubsList - 1
                        getClubs(mainContent)
                   }
                   container.appendChild(buttonPrevious)
       }

     */




    const h1 = document.createElement("h1")
    h1.textContent = "Clubs"
    container.appendChild(h1)

    clubsInfo.forEach(club => {
        const card = document.createElement("div")
        card.className = "card"

        const name = document.createElement("h3")
        name.textContent = club.name

        const link = document.createElement("a")
        link.href = "#club/" + club.cid
        link.textContent = "Ver detalhes"

        card.appendChild(name)
        card.appendChild(link)

        container.appendChild(card)
    })

    mainContent.replaceChildren(container)
}

async function getClub(mainContent, navBar, id) {
console.log("getClub")
    const cid = id.cid
    const club = await fetch(API_BASE_URL + "club/" + cid)
    const clubInfo = await club.json()

    const container = document.createElement("div")
    const h1 = document.createElement("h1")
    h1.textContent = "Detalhes do Clube"
    container.appendChild(h1)

    const ul = document.createElement("ul")

    const liName = document.createElement("li")
    liName.textContent = "Nome: " + clubInfo.name
    ul.appendChild(liName)

    const user = await fetch(API_BASE_URL + "user/" + clubInfo.owner)
    const userInfo = await user.json()
    console.log("userInfo", userInfo)

    const liOwner = document.createElement("li")
    liOwner.textContent = "Owner: " + userInfo.name
    ul.appendChild(liOwner)

    const linkCourt = document.createElement("a")
    linkCourt.href = "#court/club/" + cid
    linkCourt.textContent = "Ver lista courts"
    ul.appendChild(linkCourt)

    console.log("")
    const buttonBack = document.createElement("button")
    buttonBack.textContent = "Ver owner Details"
    buttonBack.className = "btn btn-secondary mt-3"
    buttonBack.onclick = () => {
        window.location.hash = "user/" + userInfo.uid
   }
   console.log("á espera do botao")
   container.appendChild(buttonBack)

    container.appendChild(ul)
    mainContent.replaceChildren(container)
}

async function getCourts(mainContent, navBar, id) {
console.log("getCourts")
    const cid = id.cid

    const courts = await fetch(API_BASE_URL + "courts/club/" + cid)
    const courtsInfo = await courts.json()

    const container = document.createElement("div")

    const h1 = document.createElement("h1")
    h1.textContent = "Courts"
    container.appendChild(h1)

    courtsInfo.forEach(court => {
        const card = document.createElement("div")
        card.className = "card"

        const name = document.createElement("h3")
        name.textContent = court.name

        const link = document.createElement("a")
        link.href = "#court/" + court.crid
        link.textContent = "Ver detalhes"

        card.appendChild(name)
        card.appendChild(link)
        container.appendChild(card)
    })

    const buttonBack = document.createElement("button")
    buttonBack.textContent = "Voltar ao clube"
    buttonBack.className = "btn btn-secondary mt-3"
    buttonBack.onclick = () => {
        window.location.hash = "club/" + id.cid
    }

    container.appendChild(buttonBack)
    mainContent.replaceChildren(container)
}


async function getCourt(mainContent, navBar, id) {
console.log("getCourt")

    console.log("Entrou no getCourt")
    const crid = id.crid

    const court = await fetch(API_BASE_URL + "courts/" + crid)
    const courtInfo = await court.json()

    const container = document.createElement("div")
    const h1 = document.createElement("h1")
    h1.textContent = "Detalhes do Court"
    container.appendChild(h1)

    const ul = document.createElement("ul")

    const liName = document.createElement("li")
    liName.textContent = "Nome: " + courtInfo.name
    ul.appendChild(liName)

    const club = await fetch(API_BASE_URL + "club/" + courtInfo.cid)
    const clubInfo = await club.json()

    const liCid = document.createElement("li")
    liCid.textContent = "CLUB: " + clubInfo.name
    ul.appendChild(liCid)

    const linkCourt = document.createElement("a")
    linkCourt.href = "#rental/" + courtInfo.cid + "/" + id.crid
    linkCourt.textContent = "Ver rentals"
    ul.appendChild(linkCourt)


    const buttonBack = document.createElement("button")
    buttonBack.textContent = "Voltar ao clube"
    buttonBack.className = "btn btn-secondary mt-3"
    buttonBack.onclick = () => {
        window.location.hash = "club/" + courtInfo.cid
    }

    container.appendChild(ul)
    container.appendChild(buttonBack)

    mainContent.replaceChildren(container)
}

async function getRentalCourt(mainContent, navBar, id) {
console.log("getRentalCourt")

    const cid = id.cid
    const crid = id.crid

    const rentals = await fetch(API_BASE_URL + "rental/" + cid + "/" + crid)
    const rentalsInfo = await rentals.json()

    const container = document.createElement("div")
    const h1 = document.createElement("h1")
    h1.textContent = "Rentals By Date"
    container.appendChild(h1)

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

        container.appendChild(card)
    }

    const buttonBack = document.createElement("button")
    buttonBack.textContent = "Voltar ao court"
    buttonBack.className = "btn btn-secondary mt-3"
    buttonBack.onclick = () => {
        window.location.hash = "court/" + id.crid
    }
    container.appendChild(buttonBack)

    mainContent.replaceChildren(container)
}

async function getRental(mainContent, navBar, id) {
console.log("getRental")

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
    console.log("getListOfRentalsByUser")
    console.log("Entrou no getListOfRentalsByUser")
    console.log("userId", id.userId)

    const rentalsRes = await fetch(API_BASE_URL + "rental/list/" + id.userId)
    const rentals = await rentalsRes.json()

    const container = document.createElement("div")

    const h1 = document.createElement("h1")
    h1.textContent = "Rentals By User"
    container.appendChild(h1)

    for (const rental of rentals) {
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

        container.appendChild(card)
    }

    console.log("user:" + id.user)

    const buttonBack = document.createElement("button")
    buttonBack.textContent = "Voltar ao User Details"
    buttonBack.className = "btn btn-secondary mt-3"
    buttonBack.onclick = () => {
        window.location.hash = "user/" + id.userId
    }

    container.appendChild(buttonBack)
    mainContent.replaceChildren(container)
}


export const handlers = {
    getHome,
    getClubs,
    getClub,
    getCourts,
    getCourt,
    getRentalCourt,
    getRental,
    getUser,
    getListOfRentalsByUser
}

export default handlers
