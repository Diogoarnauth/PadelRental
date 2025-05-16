import { div, h1, h2, createNavBar, footer, span, h5, br, a, button, select, option, input} from "./DSL.js"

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

async function pagination(uri, listSize, incDec, mainContent, fun, i, navBar, id){
    console.log("<PAGINATION> listSize", listSize)
    console.log("<PAGINATION> i", i)
    const skip = i * listSize;
    const data = await fetch(uri + "?skip=" + skip + "&limit=" + listSize);
    const info = await data.json();

    const container = document.createElement("div");
    container.className = "container";

    const secondSkip = skip + listSize;
    const secondData = await fetch(uri + "?skip=" + secondSkip + "&limit=" + listSize);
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

function getHome(mainContent, navBar) {
    console.log("getHome")

    loadNavBar(navBar)

    const footerElement = footer(
        { className: "footer mt-auto py-3 fixed-bottom", style: "background-color: white" },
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
        { className: "centered fs-4" },
        h1({ style: "color: black;" }, "Home"),
        br(),
        h5({ style: "color: black;text-align: center;" }, text),
        div({ className: "text-center" }, inputElement, br(), buttonElement),
        footerElement
    )

    mainContent.replaceChildren(divElement)
}



async function getClubByName(mainContent, navBar, name) {
    console.log("getClubByName:", name)

    const resultDiv = document.createElement("div")
    resultDiv.className = "container mt-3"

    // Botão de reset
    const resetButton = button(
        {
            className: "btn btn-outline-secondary mb-3",
            onclick: () => getHome(mainContent, navBar)
        },
        "Reset"
    )

    // Dropdown de tamanho da página
    const dropdownSize = select(
        {
            className: "form-select w-auto mb-3",
            onchange: (e) => {
                clubsListSize = parseInt(e.target.value)
                iClubsList = 0
                getClubByName(mainContent, navBar, name)
            }
        },
        option({ value: "3", selected: clubsListSize === 3 }, "3"),
        option({ value: "5", selected: clubsListSize === 5 }, "5"),
        option({ value: "10", selected: clubsListSize === 10 }, "10")
    )

    const clubsInfo = await pagination(
        API_BASE_URL + "clubs/name/" + encodeURIComponent(name),
        clubsListSize,
        incDecClubsPage,
        mainContent,
        getClubByName,
        iClubsList,
        navBar,
        name,
        resultDiv // container onde inserimos os resultados
    )

    // Se houver erro (ex: skip inválido ou clube inexistente)
    if (clubsInfo.status === 400) {
        resultDiv.replaceChildren(
            h2({ className: "text-danger" }, `Club "${name}" not found.`),
            resetButton
        )
        return mainContent.appendChild(resultDiv)
    }

    // Cria os cards
    const cards = clubsInfo.map(club =>
        div({ className: "card p-3 mb-3" },
            h1({ className: "h5" }, club.name),
            a({ href: "#club/" + club.cid }, "Ver detalhes")
        )
    )

    resultDiv.append(
        h1({ className: "mt-3" }, `Search Results for "${name}"`),
        dropdownSize,
        ...cards,
        resetButton
    )


    mainContent.appendChild(resultDiv)
}




async function getClubs(mainContent, navBar) {
    loadNavBar(navBar)
    console.log("getClubs")

     const dropdownSize = select(
         {
             className: "form-select w-auto mb-3",
             onchange: (e) => {
                 clubsListSize = parseInt(e.target.value);
                 iClubsList = 0; // <-- Reset da página atual!
                 getClubs(mainContent, navBar);
             }
         },
         option({ value: "3", selected: clubsListSize === 3 }, "3"),
         option({ value: "5", selected: clubsListSize === 5 }, "5"),
         option({ value: "10", selected: clubsListSize === 10 }, "10")
     );

    const clubsInfo = await pagination(
        API_BASE_URL + "clubs",
        clubsListSize,
        incDecClubsPage,
        mainContent,
        getClubs,
        iClubsList,
        navBar
    )

    console.log("clubsInfo", clubsInfo)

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
    console.log("getCourts")
    loadNavBar(navBar)

    const cid = id.cid

    // Dropdown para selecionar tamanho da página
    const dropdownSize = select(
        {
            className: "form-select w-auto mb-3",
            onchange: (e) => {
                courtsListSize = parseInt(e.target.value)
                iCourtsList = 0 // reinicia a página
                getCourts(mainContent, navBar, id)
            }
        },
        option({ value: "3", selected: courtsListSize === 3 }, "3"),
        option({ value: "5", selected: courtsListSize === 5 }, "5"),
        option({ value: "10", selected: courtsListSize === 10 }, "10")
    )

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
            a({ href: "#courts/"+ "court/" + court.crid }, "Ver detalhes")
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

    const courtRes = await fetch(API_BASE_URL + "courts/"+ "court/" + crid)
    const courtInfo = await courtRes.json()

    const clubRes = await fetch(API_BASE_URL + "club/" + courtInfo.cid)
    const clubInfo = await clubRes.json()

    const courtDetails = div(
        {},
        div({}, "Nome: " + courtInfo.name),
        div({}, "CLUB: " + clubInfo.name),
        a({ href: "#rental/" + "club/" + courtInfo.cid + "/" + "court/" + id.crid }, "Ver rentals")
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

    // Dropdown para selecionar número de rentals por página
    const dropdownSize = select(
        {
            className: "form-select w-auto mb-3",
            onchange: (e) => {
                courtRentalsListSize = parseInt(e.target.value)
                iCourtRentalList = 0 // reinicia a página
                getRentalsCourt(mainContent, navBar, id)
            }
        },
        option({ value: "3", selected: courtRentalsListSize === 3 }, "3"),
        option({ value: "5", selected: courtRentalsListSize === 5 }, "5"),
        option({ value: "10", selected: courtRentalsListSize === 10 }, "10")
    )

    const rentalsInfo = await pagination(
        API_BASE_URL + "rental/" + "club/" + cid + "/" + "court/" + crid,
        courtRentalsListSize,
        incDecCourtsRentalListPage,
        mainContent,
        getRentalsCourt,
        iCourtRentalList,
        navBar,
        id
    )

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
                window.location.hash = "courts/court/" + crid
            }
        },
        "Voltar ao court"
    )

    const mainContainer = div(
        { className: "container mt-3" },
        h1({}, "Rentals By Date"),
        dropdownSize,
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

     const courtRes = await fetch(API_BASE_URL + "courts/" + "court/" + rentalInfo.crid)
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
                window.location.hash = "courts/court/" + rentalInfo.crid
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
        a({ href: "#rental/user/" + uid }, "Ver rentals deste User")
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

    // Dropdown para alterar o número de rentals por página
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
        API_BASE_URL + "rental/user/" + uid,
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

          const courtRes = await fetch(API_BASE_URL + "courts/court/" + rental.crid)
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