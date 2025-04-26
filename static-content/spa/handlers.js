import { div, h1, createNavBar, footer, span, h5, br, a, button, select, option, input} from "./DSL.js"
import {
    API_BASE_URL,
    iClubsList,
    iCourtsList,
    iCourtRentalList,
    iUserRentalList,
    clubsListSize,
    courtsListSize,
    courtRentalsListSize,
    userRentalListSize,
    selectedDate,
    oldDate,
    incDecClubsPage,
    incDecCourtsPage,
    incDecCourtsRentalListPage,
    incDecUserRentalListPage
} from "./utils.js"


const API_BASE_URL = "http://localhost:8080/"

/*
let iClubsList = 0
let iCourtsList = 0
let iCourtRentalList = 0
let iUserRentalList = 0

let clubsListSize = 3
let courtsListSize = 3
let courtRentalsListSize = 3
let userRentalListSize = 3

let selectedDate
let oldDate = 1
*/
function loadNavBar (navBar){
    let refs = [
        { href: '#home', text: 'Home', className: 'myNavLinkClass' },
        { href: '#clubs', text: 'Clubs', className: 'myNavLinkClass' }
    ]
    createNavBar(refs, navBar)

}
/*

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
*/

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
    //console.log("<PAGINATION> listSize", listSize)
    //console.log("<PAGINATION> i", i)
    const skip = i * listSize;
    const data = await fetch(uri + "skip=" + skip + "&limit=" + listSize);
    const info = await data.json();

    const container = document.createElement("div");
    container.className = "container";

    const secondSkip = skip + listSize;
    const secondData = await fetch(uri + "skip=" + secondSkip + "&limit=" + listSize);
    const secondInfo = await secondData.json();

    //console.log("secondInfo",secondInfo)

    if(secondInfo.length){
     //   console.log("dentro da condição butão next")

        const buttonNext = document.createElement("button");
        buttonNext.textContent = "Next";
        buttonNext.className = "btn btn-secondary mt-3";
        buttonNext.onclick = () => {
            incDec(true)
           // console.log("haiuwfWIUFHAWOFAWOF", navBar, id)
            fun(mainContent , navBar, id);
        };
        container.appendChild(buttonNext);
    }

    if(i > 0){
        const buttonPrevious = document.createElement("button");
        buttonPrevious.textContent = "Previous";
        buttonPrevious.className = "btn btn-secondary mt-3";
        buttonPrevious.onclick = () => {
            incDec()
            fun(mainContent, navBar, id);
        };
        container.appendChild(buttonPrevious);
    }

    mainContent.replaceChildren(container);
    return info
}

async function getClubs(mainContent, navBar) {
    loadNavBar(navBar)
    console.log("getClubs")

     const dropdownSize = select(
         {
             className: "form-select w-auto mb-3",
             onchange: (e) => {
                 clubsListSize = parseInt(e.target.value);
                 iClubsList = 0;
                 getClubs(mainContent, navBar);
             }
         },
         option({ value: "3", selected: clubsListSize === 3 }, "3"),
         option({ value: "5", selected: clubsListSize === 5 }, "5"),
         option({ value: "10", selected: clubsListSize === 10 }, "10")
     );

    const clubsInfo = await pagination(
        API_BASE_URL + "clubs" + "?",
        clubsListSize,
        incDecClubsPage,
        mainContent,
        getClubs,
        iClubsList,
        navBar
    )

    //console.log("clubsInfo", clubsInfo)

    const cards = clubsInfo.map(club =>
        div({ className: "card p-3 mb-3" },
            h1({ className: "h5" }, club.name),
            a({ href: "#club/" + club.cid }, "Ver detalhes")
        )
    )

    const mainContainer = div(
        { className: "container" },
        h1({ className: "mt-3" }, "Clubs"),
        dropdownSize,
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
    //console.log("userInfo", userInfo)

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
    console.log("getCourts")
    loadNavBar(navBar)

    const cid = id.cid


    const dropdownSize = select(
        {
            className: "form-select w-auto mb-3",
            onchange: (e) => {
                courtsListSize = parseInt(e.target.value)
                iCourtsList = 0
                getCourts(mainContent, navBar, id)
            }
        },
        option({ value: "3", selected: courtsListSize === 3 }, "3"),
        option({ value: "5", selected: courtsListSize === 5 }, "5"),
        option({ value: "10", selected: courtsListSize === 10 }, "10")
    )

    const courtsInfo = await pagination(
        API_BASE_URL + "courts/club/" + cid + "?",
        courtsListSize,
        incDecCourtsPage,
        mainContent,
        getCourts,
        iCourtsList,
        navBar,
        id
    )

//    console.log("courts", courtsInfo)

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
        dropdownSize,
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

    console.log("oldDate", oldDate)
    console.log("selectedDate", selectedDate)
    //console.log("getRentalCourt")
    loadNavBar(navBar)

    const cid = id.cid
    const crid = id.crid

    const dropdownSize = select(
        {
            className: "form-select w-auto mb-3",
            onchange: (e) => {
                courtRentalsListSize = parseInt(e.target.value)
                iCourtRentalList = 0
                getRentalsCourt(mainContent, navBar, id)
            }
        },
        option({ value: "3", selected: courtRentalsListSize === 3 }, "3"),
        option({ value: "5", selected: courtRentalsListSize === 5 }, "5"),
        option({ value: "10", selected: courtRentalsListSize === 10 }, "10")
    )


    const dateInput = input({
        type: "date",
        className: "form-control mb-3",
        value: "",
        onchange: (e) => {
            selectedDate = e.target.value
            console.log("selectedDate hfjdhdsjjsawfaiwoofaw", selectedDate)
        }
    })
console.log("oldDate", oldDate)
    const searchButton = button(
        {
            className: "btn btn-primary mt-3",
            onclick: async () => {

                iCourtRentalList = 0
                console.log("ahhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhh")
                if(oldDate == selectedDate){
                console.log("entrou no if")
                console.log("oldDat ahhhhhhhhhhhhhhhhe", oldDate)
                oldDate = selectedDate
                console.log("oldDat ahhhhhhhhhhhhhhhhe", oldDate)
                selectedDate = undefined
                console.log("oldDat ahhhhhhhhhhhhe", oldDate)
                }
                else {
                console.log("entrou no else")
                oldDate = selectedDate
                console.log("oldDateeahahahhahahahahahhahahhaeeeee", oldDate)
                }
                await getRentalsCourt(mainContent, navBar, id)
            }
        },
        "Search"
    )
    console.log("oldDateeeeeee", oldDate)
    console.log("selectedDateeeeeee", selectedDate)

let URI = API_BASE_URL + "rental/" + cid + "/" + crid
if(selectedDate){ URI = URI + "?date=" + selectedDate + "&"}
else {URI = URI + "?"}

    const rentalsInfo = await pagination(
        URI,
        courtRentalsListSize,
        incDecCourtsRentalListPage,
        mainContent,
        getRentalsCourt,
        iCourtRentalList,
        navBar,
        id
    )

    console.log("selectedDate", selectedDate)

    console.log("rentals", rentalsInfo)

    const rentalCards = []
    for (const rental of rentalsInfo) {
        const userRes = await fetch(API_BASE_URL + "user/" + rental.user)
        const userInfo = await userRes.json()

        const card = div(
            { className: "card p-3 mb-3" },
            div({}, "USER: " + userInfo.name),
            div({}, "DATE: " + rental.date),
            div({}, "DURATION: " + rental.duration),
            a({ href: "#rental/" + rental.id }, "Ver rental")
        )

        rentalCards.push(card)
    }

    const backButton = button(
        {
            className: "btn btn-secondary mt-3",
            onclick: () => {
                window.location.hash = "court/" + crid
            }
        },
        "Voltar ao court"
    )

    const mainContainer = div(
        { className: "container mt-3" },
        h1({}, "Rentals By Date"),
        dropdownSize,
        dateInput,
        searchButton,
        ...rentalCards,
        backButton
    )

    mainContent.appendChild(mainContainer)
}

async function getRental(mainContent, navBar, id) {
    console.log("getRental")
    loadNavBar(navBar)

    const rid = id.rid
    const rentalRes = await fetch(API_BASE_URL + "rental/" + rid)
    const rentalInfo = await rentalRes.json()

    const userRes = await fetch(API_BASE_URL + "user/" + rentalInfo.user)
    const userInfo = await userRes.json()

    const clubRes = await fetch(API_BASE_URL + "club/" + rentalInfo.cid)
    const clubInfo = await clubRes.json()

    const courtRes = await fetch(API_BASE_URL + "courts/" + rentalInfo.crid)
    const courtInfo = await courtRes.json()

    const rentalDetails = div(
        {},
        div({}, "USER: " + userInfo.name),
        div({}, "CLUB: " + clubInfo.name),
        div({}, "COURT: " + courtInfo.name),
        div({}, "DATE: " + rentalInfo.date),
        div({}, "DURATION: " + rentalInfo.duration)
    )

    const backCourtButton = button(
        {
            className: "btn btn-secondary mt-3",
            onclick: () => {
                window.location.hash = "court/" + rentalInfo.crid
            }
        },
        "Voltar ao court"
    )

    const backUserButton = button(
        {
            className: "btn btn-secondary mt-3",
            onclick: () => {
                window.location.hash = "user/" + rentalInfo.user
            }
        },
        "Ver User details"
    )

    const container = div(
        { className: "container mt-3" },
        h1({}, "Detalhes do Rental"),
        rentalDetails,
        backCourtButton,
        backUserButton
    )

    mainContent.replaceChildren(container)
}

async function getUser(mainContent, navBar, id) {
    console.log("getUser")
    loadNavBar(navBar)

    const uid = id.id
    const userRes = await fetch(API_BASE_URL + "user/" + uid)
    const userInfo = await userRes.json()

    const userDetails = div(
        {},
        div({}, "Name: " + userInfo.name),
        div({}, "Email: " + userInfo.email),
        a({ href: "#rental/list/" + uid }, "Ver rentals deste User")
    )

    const container = div(
        { className: "container mt-3" },
        h1({}, "Detalhes do User"),
        userDetails
    )

    mainContent.replaceChildren(container)
}

async function getListOfRentalsByUser(mainContent, navBar, id) {
    console.log("Entrou no getListOfRentalsByUser")
    console.log("userId", id.userId)
    loadNavBar(navBar)

    const uid = id.userId

    const dropdownSize = select(
        {
            className: "form-select w-auto mb-3",
            onchange: (e) => {
                userRentalListSize = parseInt(e.target.value)
                iUserRentalList = 0
                getListOfRentalsByUser(mainContent, navBar, id)
            }
        },
        option({ value: "3", selected: userRentalListSize === 3 }, "3"),
        option({ value: "5", selected: userRentalListSize === 5 }, "5"),
        option({ value: "10", selected: userRentalListSize === 10 }, "10")
    )

    const rentalsInfo = await pagination(
        API_BASE_URL + "rental/list/" + uid + "?",
        userRentalListSize,
        incDecUserRentalListPage,
        mainContent,
        getListOfRentalsByUser,
        iUserRentalList,
        navBar,
        id
    )

    const rentalCards = []

    for (const rental of rentalsInfo) {
        const userRes = await fetch(API_BASE_URL + "user/" + rental.user)
        const userInfo = await userRes.json()

        const clubRes = await fetch(API_BASE_URL + "club/" + rental.cid)
        const club = await clubRes.json()

        const courtRes = await fetch(API_BASE_URL + "courts/" + rental.crid)
        const court = await courtRes.json()

        const card = div(
            { className: "card p-3 mb-3" },
            div({}, "USER: " + userInfo.name),
            div({}, "CLUB: " + club.name),
            div({}, "COURT: " + court.name),
            div({}, "DATE: " + rental.date),
            div({}, "DURATION: " + rental.duration),
            a({ href: "#rental/" + rental.id }, "Ver rental")
        )

        rentalCards.push(card)
    }

    const backButton = button(
        {
            className: "btn btn-secondary mt-3",
            onclick: () => {
                window.location.hash = "user/" + uid
            }
        },
        "Voltar ao User Details"
    )

    const mainContainer = div(
        { className: "container mt-3" },
        h1({}, "Rentals By User"),
        dropdownSize,
        ...rentalCards,
        backButton
    )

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