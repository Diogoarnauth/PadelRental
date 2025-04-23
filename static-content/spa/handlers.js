import { div, h1, createNavBar, footer, span, h5, br } from "./DSL.js"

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

function loadFooter (){
    const footerElement = footer(
        { className: "footer mt-auto py-3 fixed-bottom", style: "background-color: white" },
        div(
            { className: "container d-flex justify-content-center" },
            span({ className: "myFooterClass" }, "© 2025 Diogo Leitão - Carolina  Coelho - Renata Castanheira. All rights reserved.")
        )
    )

    const divElement1 = div(
        { className: "centered fs-4" },
        br(),
        footerElement
    )

    mainContent.replaceChildren(divElement1)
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
    /*
    const footerElement = footer(
        { className: "footer mt-auto py-3 fixed-bottom", style: "background-color: white" },
        div(
            { className: "container d-flex justify-content-center" },
            span({ className: "myFooterClass" }, "© 2025 Diogo Leitão - Carolina  Coelho - Renata Castanheira. All rights reserved.")
        )
    )

     */
    let text
    text = "Welcome to the Padel App! Please login to access the full functionality of the app."
    const divElement = div(
        { className: "centered fs-4" },
        h1({ style: "color: black;" }, "Home"),
        br(),
        h5({ style: "color: black;text-align: center;" }, text),
        //footerElement
    )

    loadFooter()
    mainContent.appendChild(divElement)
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


    console.log("getClubs");

    const clubsInfo = await pagination(API_BASE_URL + "clubs", clubsListSize, incDecClubsPage, mainContent, getClubs, iClubsList, navBar);
    // Atualiza o valor de iClubsList após a execução da paginação


    const mainContainer = document.createElement("div");
    mainContainer.className = "container";

    const h1 = document.createElement("h1");
    h1.textContent = "Clubs";
    mainContainer.appendChild(h1);

    clubsInfo.forEach(club => {
        const card = document.createElement("div");
        card.className = "card";

        const name = document.createElement("h3");
        name.textContent = club.name;

        const link = document.createElement("a");
        link.href = "#club/" + club.cid;
        link.textContent = "Ver detalhes";

        card.appendChild(name);
        card.appendChild(link);

        mainContainer.appendChild(card);
    });

    loadFooter()
    mainContent.appendChild(mainContainer);
}

async function getClub(mainContent, navBar, id) {
    loadNavBar(navBar)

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
    loadFooter()
    mainContent.appendChild(container)
}

async function getCourts(mainContent, navBar, id) {
    console.log("ahhhhhhhhh navBar", navBar)
    console.log("ahhhhhhhhh id", id)
    console.log("getCourts")
    loadNavBar(navBar)
    const cid = id.cid

    const courtsInfo = await pagination(API_BASE_URL + "courts/club/" + cid, courtsListSize, incDecCourtsPage, mainContent, getCourts, iCourtsList, navBar, id)

    console.log("courts", courtsInfo)

    const mainContainer = document.createElement("div")
    mainContainer.className = "container"


    const h1 = document.createElement("h1")
    h1.textContent = "Courts"
    mainContainer.appendChild(h1)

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
        mainContainer.appendChild(card)
    })

    const buttonBack = document.createElement("button")
    buttonBack.textContent = "Voltar ao clube"
    buttonBack.className = "btn btn-secondary mt-3"
    buttonBack.onclick = () => {
        window.location.hash = "club/" + id.cid
    }

    loadFooter()
    mainContainer.appendChild(buttonBack)
    mainContent.appendChild(mainContainer)
}


async function getCourt(mainContent, navBar, id) {
    console.log("getCourt")

    console.log("Entrou no getCourt")
    loadNavBar(navBar)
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

    loadFooter()
    mainContent.appendChild(container)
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

    loadFooter()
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

    loadFooter()
    mainContent.appendChild(container)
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


    loadFooter()
    container.appendChild(ul)
    mainContent.appendChild(container)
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

    loadFooter()//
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