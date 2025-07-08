import { div, h1, h2, createNavBar, footer, span, h5, br, a, button, select, option, input} from "../DSL.js"

import handlers from "../handlers.js"

let iClubsList = 0
let clubsListSize = 3

let selectedDate
let oldDate = 1

function incDecClubsPage(valid){ // valid -> inc, !valid -> dec
    if(valid){
        iClubsList = iClubsList + 1
    }
    else{
        iClubsList = iClubsList - 1
    }
}

import {
    API_BASE_URL,
    loadNavBar,
    pagination,
} from "../utils.js"


async function getClubByName(mainContent, navBar, name) {
    console.log("getClubByName:", name)

    const resultDiv = document.createElement("div")
    resultDiv.className = "container mt-3"

    // Botão de reset
    const resetButton = button(
        {
            className: "btn btn-outline-secondary mb-3",
            onclick: () => handlers.getHome(mainContent, navBar)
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
        API_BASE_URL + "clubs/name/" + encodeURIComponent(name) + "?",
        clubsListSize,
        incDecClubsPage,
        mainContent,
        getClubByName,
        iClubsList,
        navBar,
        name,
        resultDiv // container onde inserimos os resultados
    )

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

     const addClubButton = button(
         {
             className: "add-button",
             onclick: () => window.location.hash = "club/create"
         },
         "" // sem texto
     )

    const clubsInfo = await pagination(
        API_BASE_URL + "clubs" + "?",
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
        addClubButton,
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
    console.log("clubInfo", clubInfo)

        if (clubInfo.status === 404 && clubInfo.message) {
            alert(`${clubInfo.message}`);
            return;
        }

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

function createClub(mainContent, navBar) {
    loadNavBar(navBar)
    console.log("<ID DENTRO DO CLUBS>", localStorage.getItem('id'))
    if (localStorage.getItem('id') == null) {
        alert("Tens de estar autenticado para criar um clube.")
        window.location.hash = "login"
        return
    }

    const inputName = input({
        type: "text",
        className: "form-control mb-3",
        placeholder: "Escreve o nome do clube"
    })

    const submit = input({
        type: "submit",
        className: "btn btn-primary",
        value: "Criar Clube"
    })

    const form = document.createElement("form")
    form.append(
        div({}, "Nome do Clube", inputName),
        submit
    )

    form.addEventListener("submit", async (e) => {
        e.preventDefault()

        const name = inputName.value.trim()
        if (!name) {
            alert("Nome do clube em falta")
            return
        }

        const token = localStorage.getItem("token")

        const options = {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({ name })
        }

        const res = await fetch(API_BASE_URL + "clubs", options)

        const resJson = await res.json()

         console.log("resJson", resJson)
                if (resJson.status === 400 && resJson.message) {
                    alert(`${resJson.message}`);
                }

        window.location.hash = "clubs"
    })


    const container = div(
        { className: "container mt-3" },
        h1({}, "Criar Novo Clube"),
        form
    )

    mainContent.replaceChildren(container)
}

export const club = {
    getClubByName,
    getClubs,
    getClub,
    createClub,
}
export default club