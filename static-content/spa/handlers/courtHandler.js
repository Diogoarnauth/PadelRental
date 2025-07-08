import { div, h1, h2, createNavBar, footer, span, h5, br, a, button, select, option, input} from "../DSL.js"

let iCourtsList = 0
let courtsListSize = 3


let selectedDate
let oldDate = 1

import {
    API_BASE_URL,
    loadNavBar,
    pagination,
} from "../utils.js"



function incDecCourtsPage(valid){ // valid -> inc, !valid -> dec
    if(valid){
        iCourtsList = iCourtsList + 1
    }
    else{
        iCourtsList = iCourtsList - 1
    }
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

    const addCourtButton = button(
        {
            className: "add-button",
            onclick: () => window.location.hash = "court/club/" + cid + "/create"
        },
        ""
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

    let courtCards = []
    let includeDropdown = true

    if (!courtsInfo || courtsInfo.length === 0 || courtsInfo.status) {
        courtCards = [
            div({ className: "mt-4 text-muted" }, "Ainda sem courts")
        ]
        includeDropdown = false
    } else {
        courtCards = courtsInfo.map(court =>
            div({ className: "card p-3 mb-3" },
                div({}, court.name),
                a({ href: "#courts/court/" + court.crid }, "Ver detalhes")
            )
        )
    }

    const backButton = button(
        {
            className: "btn btn-secondary mt-3",
            onclick: () => window.location.hash = "club/" + cid
        },
        "Voltar ao clube"
    )

    const mainContainer = div(
        { className: "container mt-3" },
        h1({}, "Courts"),
        ...(includeDropdown ? [dropdownSize] : []),
        addCourtButton,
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

        if (courtInfo.status === 404 && courtInfo.message) {
            alert(`${courtInfo.message}`);
            return;
        }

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
       const availableHoursButton = button(
            { className: "btn btn-secondary mt-3", onclick: () => window.location.hash = "availableHours/club/" + courtInfo.cid + "/court/" + crid},
            "Ver horas disponiveis"
        )
       // availableHours/club/:cid/court/:crid

    const container = div(
        { className: "container mt-3" },
        h1({}, "Detalhes do Court"),
        courtDetails,
        availableHoursButton,
        backButton
    )

    mainContent.replaceChildren(container)

}
function createCourt(mainContent, navBar, id) {
    loadNavBar(navBar)

        console.log("<ID DENTRO DO CLUBS>", localStorage.getItem('id'))
        if (localStorage.getItem('id') == null) {
            alert("Tens de estar autenticado para criar um court.")
            window.location.hash = "login"
            return
        }

    const inputName = input({
        type: "text",
        className: "form-control mb-3",
        placeholder: "Escreve o nome do court"
    })

    const submit = input({
        type: "submit",
        className: "btn btn-primary",
        value: "Criar Court"
    })

    const form = document.createElement("form")
    form.append(
        div({}, "Nome do Court", inputName),
        submit
    )

    form.addEventListener("submit", async (e) => {
        e.preventDefault()

        const name = inputName.value.trim()
        const cid = id.cid

        if (!name || isNaN(cid)) {
            alert("Preenche todos os campos corretamente.")
            return
        }

        const token = localStorage.getItem("token")
        if (!token) {
            alert("Não estás autenticado")
            return
        }

        const options = {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({ name, cid })
        }

        const res = await fetch(API_BASE_URL + "courts", options)
        const resJson = await res.json()
        if (!res.ok) {
            alert(resJson.message)
            return
        }


         console.log("resJson", resJson)
                if (resJson.status === 400 && resJson.message) {
                    alert(`${resJson.message}`);
                }

        window.location.hash = "court/club/" + cid
    })

    const container = div(
        { className: "container mt-3" },
        h1({}, "Criar Novo Court"),
        form
    )

    mainContent.replaceChildren(container)
}

export const court = {
    getCourts,
    getCourt,
    createCourt,
}

export default court