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

let selectedDate
let oldDate = 1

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

        const token = localStorage.getItem("token") || "51454620-c5f7-4a03-9661-b8c3a3af5afc"

        const options = {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({ name })
        }

        const res = await fetch(API_BASE_URL + "clubs", options)
        if (!res.ok) {
            const error = await res.text()
            alert("Erro ao criar clube: " + error)
            return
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

        const token = "51454620-c5f7-4a03-9661-b8c3a3af5afc"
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
        if (!res.ok) {
            const error = await res.text()
            alert("Erro ao criar court: " + error)
            return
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

async function getAvailableHours(mainContent, navBar, id) {
    loadNavBar(navBar)

    const cid = id.cid
    const crid = id.crid

    let selectedDate = ""
    let availableHours = []

    const dateInput = input({
        type: "date",
        className: "form-control mb-3",
        onchange: (e) => {
            selectedDate = e.target.value
            console.log("selectedDate:", selectedDate)
        }
    })

    const searchButton = button(
        {
            className: "btn btn-primary mb-3",
            onclick: async () => {
                if (!selectedDate) {
                    alert("Please select a date first.")
                    return
                }

                const uri = API_BASE_URL + `rental/club/${cid}/court/${crid}/date/${selectedDate}`
                console.log("Fetching available hours from:", uri)

                const res = await fetch(uri)
                if (!res.ok) {
                    alert("Failed to fetch available hours.")
                    return
                }

                availableHours = await res.json()
                console.log("availableHours:", availableHours)

                // Renderiza as horas disponíveis
                renderAvailableHours()
            }
        },
        "Search"
    )

    const hoursContainer = div({ id: "hours-container", className: "d-flex flex-wrap gap-2" })

    function renderAvailableHours() {

        hoursContainer.replaceChildren(
            h2({ className: "mt-3" }, "Available Hours:"),
            ...availableHours.map(hour =>
                span(
                    {
                        className: "badge bg-success text-white d-flex align-items-center justify-content-center",
                        style: "font-size: 1rem; width: 80px; height: 40px; border-radius: 8px;"
                    },
                    `${hour.hour}:00`
                )

            )
        )
    }

    const mainContainer = div(
        { className: "container mt-3" },
        h1({}, "Check Available Hours By date"),
        dateInput,
        searchButton,
        hoursContainer,
        button(
            {
                className: "btn btn-secondary mt-3",
                onclick: () => window.location.hash = `court/club/${cid}`
            },
            "Voltar à lista de courts"
        )
    )

    mainContent.replaceChildren(mainContainer)
}



async function getRentalsCourt(mainContent, navBar, id) {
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

    const addRentalButton = button(
             {
                 className: "add-button",
                 onclick: () => window.location.hash = "rental/club/" + id.cid + "/court/" + id.crid + "/create"

             },
             "" // sem texto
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
        console.log("4")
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
        console.log("5")
        console.log("oldDateeeeeee", oldDate)
        console.log("selectedDateeeeeee", selectedDate)

    console.log("6")

    let URI = API_BASE_URL + "rental/club/" + cid + "/court/" + crid
    if(selectedDate){ URI = URI + "?date=" + selectedDate + "&"}
    else {URI = URI + "?"}

console.log("7", URI)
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

    let rentalCards = []
        let includeDropdown = true

        if (!rentalsInfo || rentalsInfo.length === 0 || rentalsInfo.status) {
            rentalCards = [
                div({ className: "mt-4 text-muted" }, "Ainda sem rentals")
            ]
            includeDropdown = false
        } else {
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
        addRentalButton,
        dateInput,
        searchButton,
        ...rentalCards,
        backButton
    )

    mainContent.appendChild(mainContainer)
}

function createRental(mainContent, navBar, id) {
    loadNavBar(navBar)

    const token = "51454620-c5f7-4a03-9661-b8c3a3af5afc"
    const cid = id.cid
    console.log("ciddddd", cid)
    const crid = id.crid
    console.log("crrrrriddddd", crid)

    const inputDate = input({
            type: "datetime-local",
            className: "form-control mb-3",
            placeholder: "Data e hora"
        })

    const inputDuration = input({
        type: "number",
        className: "form-control mb-3",
        placeholder: "Duração entre 1 e 5 horas",
        min: 0,
        max: 5
    })

    const submit = input({
            type: "submit",
            className: "btn btn-primary",
            value: "Criar Rental"
        })

    const form = document.createElement("form")
    form.append(
            div({}, "Data e Hora (yyyy-MM-ddTHH:mm)", inputDate),
            div({}, "Duração (horas) entre 1 e 5", inputDuration),
            submit
    )

    form.addEventListener("submit", async (e) => {
            e.preventDefault()

            const date = inputDate.value.trim()
            const duration = parseInt(inputDuration.value.trim())

           if (!token) return alert("Não estás autenticado.")
           if (!date || isNaN(duration)) return alert("Preenche todos os campos corretamente.")

           const options = {
               method: "POST",
               headers: {
                   "Content-Type": "application/json",
                   "Authorization": "Bearer " + token
               },
               body: JSON.stringify({cid, crid, date, duration })
           }
            console.log("API_BASE_URL",API_BASE_URL + "rental" )
           const res = await fetch(API_BASE_URL + "rental", options)
           if (!res.ok) {
           console.log("correu mal")
               const err = await res.text()
               alert("Erro ao criar rental: " + err)
               return
           }

           console.log("correu bem")

           // Redirecionar para a lista de rentals (ajusta o hash conforme necessário)
           window.location.hash = "rental/club/" + id.cid + "/court/" + id.crid
       })

       const container = div(
           { className: "container mt-3" },
           h1({}, "Criar Rental"),
           form
       )

       mainContent.replaceChildren(container)
   }


async function deleteRental(mainContent, navBar, id) {
    loadNavBar(navBar)

    console.log("entrou na deleteRental")

    const token = "51454620-c5f7-4a03-9661-b8c3a3af5afc"
    const rid = id.rid // ID da rental a eliminar

    if (!token) return alert("Não estás autenticado.")

    const confirmed = confirm("Tens a certeza que queres apagar esta rental?")
    if (!confirmed) return

    console.log("RID:", rid)
    console.log("DELETE URL:", `${API_BASE_URL}rental/${rid}`)

    let cid, crid
    try {
        // Primeiro buscar a rental para obter cid e crid
        const rentalRes = await fetch(`${API_BASE_URL}rental/${rid}`)
        if (!rentalRes.ok) {
            const errText = await rentalRes.text()
            alert("Erro ao obter rental: " + errText)
            return
        }

        const rental = await rentalRes.json()
        cid = rental.cid
        crid = rental.crid



        // Agora fazer o DELETE
        const res = await fetch(`${API_BASE_URL}rental/${rid}`, {
            method: "DELETE",
            headers: {
                "Authorization": "Bearer " + token
            }
        })

        if (!res.ok) {
            const err = await res.text()
            alert("Erro ao apagar rental: " + err)
            return
        }

        alert("Rental apagado com sucesso.")
        // Redirecionar para a lista de rentals do court
        window.location.hash = `rental/club/${cid}/court/${crid}`

    } catch (err) {
        alert("Erro ao comunicar com o servidor.")
        console.error(err)
    }
}

async function updateRental(mainContent, navBar, id) {
    loadNavBar(navBar)

    console.log("entrou na updateRental")

    const token = "51454620-c5f7-4a03-9661-b8c3a3af5afc"
    const rid = id.rid

    if (!token) {
        alert("Não estás autenticado.")
        return
    }

    console.log("GET URL", `${API_BASE_URL}rental/${rid}`)

    // Buscar a rental atual
    let rental
    try {
        const res = await fetch(`${API_BASE_URL}rental/${rid}`)
        if (!res.ok) {
            const errText = await res.text()
            alert("Erro ao obter rental: " + errText)
            return
        }
        rental = await res.json()
    } catch (err) {
        alert("Erro ao comunicar com o servidor.")
        console.error(err)
        return
    }

    console.log("vai criar o formulario de edição")

    // Criar formulário de edição
    const dateInput = input({
        className: "form-control",
        type: "datetime-local",
        value: rental.date.slice(0, 16), // cortar milissegundos
    })

    const durationInput = input({
        className: "form-control",
        type: "number",
        value: rental.duration,
        min: 1
    })

    const submitButton = button({
        className: "btn btn-primary mt-3",
        onclick: async () => {
            const updatedRental = {
                id: rental.id,
                user: rental.user,
                cid: rental.cid,
                crid: rental.crid,
                date: dateInput.value,
                duration: parseInt(durationInput.value)
            }

            try {
              const updateUrl = `${API_BASE_URL}rental/${rid}?date=${encodeURIComponent(dateInput.value)}&duration=${durationInput.value}`

              const updateRes = await fetch(updateUrl, {
                  method: "POST",
                  headers: {
                      "Authorization": "Bearer " + token
                  }
              })

                if (!updateRes.ok) {
                    const errText = await updateRes.text()
                    alert("Erro ao atualizar rental: " + errText)
                    return
                }

                alert("Rental atualizada com sucesso.")
                window.location.hash = `rental/${rid}`

            } catch (err) {
                alert("Erro ao comunicar com o servidor.")
                console.error(err)
            }
        }
    }, "Guardar alterações")

    const cancelButton = button({
        className: "btn btn-secondary mt-3 ms-2",
        onclick: () => {
            window.location.hash = `rental/${rid}`
        }
    }, "Cancelar")

    // Criar o formulário completo
    const form = div(
        { className: "container mt-3" },
        h1({}, "Editar Rental"),
        div({ className: "mb-3" },
            h2({ className: "h5" }, "Data:"),
            dateInput
        ),
        div({ className: "mb-3" },
            h2({ className: "h5" }, "Duração (horas) entre 1 e 5"),
            durationInput
        ),
        div({}, submitButton, cancelButton)
    )

    mainContent.replaceChildren(form)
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
    console.log("rental id:", rentalInfo.id)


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


    const  deleteRentalButton = button(
        {
            className: "btn btn-secondary mt-3",
            onclick: () => {
                window.location.hash = `rental/${rentalInfo.id}/eraser/user/${rentalInfo.user}`
            }
        },
        "Apagar esta rental"
    )

    const updateRentalButton =  button(
        {
            className : "btn btn-secondary mt-3",
            onclick: () => {
                window.location.hash = `rental/${rentalInfo.id}/update`
            }
        },
        "Editar esta rental"
    )

    const container = div(
        { className: "container mt-3" },
        h1({}, "Detalhes do Rental"),
        rentalDetails,
        backCourtButton,
        backUserButton,
        deleteRentalButton,
        updateRentalButton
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
        API_BASE_URL + "rental/user/" + uid + "?",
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
    getListOfRentalsByUser,
    getAvailableHours,
    createClub,
    createCourt,
    createRental,
    deleteRental,
    updateRental
}

export default handlers