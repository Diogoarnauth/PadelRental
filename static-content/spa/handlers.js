import {div, h1, createNavBar, footer, span,h5, br} from "./DSL.js"

const API_BASE_URL = "http://localhost:8080/"

    function getHome(mainContent, navBar) {
        
        let refs=[
            {href: '#home', text: 'Home', className: 'myNavLinkClass'},
            {href: '#clubs', text: 'Clubs', className: 'myNavLinkClass'}
        ]
        createNavBar(refs, navBar)
        const footerElement = footer({className: "footer mt-auto py-3 fixed-bottom", style:"background-color:rgb(255, 255, 255)"},
            div({className: "container d-flex justify-content-center"},
                span({className:"myFooterClass"}, "© 2025 Diogo Leitão - Carolina  Coelho - Renata Castanheira. All rights reserved.")
            )
        )
        let text;
        
        text = "Welcome to the Padel App! Please login to access the full functionality of the app.";
        
        const divElement = div({className: "centered fs-4"},
            h1({style: "color: white;"}, "Home"),
            br(),
            h5({style: "color: white;text-align: center;"}, text),
            footerElement
        )
        mainContent.replaceChildren(divElement)
    }

function getClubs(mainContent) {
    fetch(API_BASE_URL + "clubs")
        .then(res => res.json())
        .then(clubs => {
            const container = document.createElement("div")

            // Adiciona o título "Clubs"
            const h1 = document.createElement("h1")
            h1.textContent = "Clubs"
            container.appendChild(h1)

            // Para cada clube, cria um "card"
            clubs.forEach(club => {
                const card = document.createElement("div")
                card.className = "club-card"

                const name = document.createElement("h3")
                name.textContent = club.name

                const cid = document.createElement("p")
                cid.textContent = "CID: " + club.cid

                const owner = document.createElement("p")
                owner.textContent = "Owner: " + club.owner

                const link = document.createElement("a")
                link.href = "#club/" + club.cid
                link.textContent = "Ver detalhes"

                card.appendChild(name)
                card.appendChild(cid)
                card.appendChild(owner)
                card.appendChild(link)

                container.appendChild(card)
            })

            // Substitui o conteúdo da página
            mainContent.replaceChildren(container)
        })
    }

function getClub(mainContent,navBar ,id) {
    const cid = id.cid

    fetch(API_BASE_URL + "club/" + cid)
        .then(res => res.json())
        .then(club => {
            const container = document.createElement("div")

            const h1 = document.createElement("h1")
            h1.textContent = "Detalhes do Clube"
            container.appendChild(h1)

            const ul = document.createElement("ul")

            const liName = document.createElement("li")
            liName.textContent = "Nome: " + club.name
            ul.appendChild(liName)

            const liCid = document.createElement("li")
            liCid.textContent = "CID: " + club.cid
            ul.appendChild(liCid)

            const liOwner = document.createElement("li")
            liOwner.textContent = "Owner: " + club.owner
            ul.appendChild(liOwner)


            const linkCourt = document.createElement("a")
            linkCourt.href = "#court/club/" + id.cid
            linkCourt.textContent = "Ver lista courts"
            ul.appendChild(linkCourt)


            container.appendChild(ul)
            mainContent.replaceChildren(container)
        })
}


function getCourts (mainContent, navBar, id){

    const cid = id.cid

    fetch(API_BASE_URL + "courts/"+ "club/" + cid )
        .then(res => res.json())
        .then(courts => {
            const container = document.createElement("div")

            // Adiciona o título "Courts"
            const h1 = document.createElement("h1")
            h1.textContent = "Courts"
            container.appendChild(h1)

            // Para cada clube, cria um "card"
            courts.forEach(court => {
                const card = document.createElement("div")
                card.className = "court-card"

                const name = document.createElement("h3")
                name.textContent = court.name

                const cid = document.createElement("p")
                cid.textContent = "CID: " + court.cid

                const crid = document.createElement("p")
                cid.textContent = "CRID: " + court.crid

                const link = document.createElement("a")
                link.href = "#court/" + court.crid
                link.textContent = "Ver detalhes"


                card.appendChild(name)
                card.appendChild(cid)
                card.appendChild(crid)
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


            // Substitui o conteúdo da página
            mainContent.replaceChildren(container)
        })

}

function getCourt (mainContent, navBar, id){

    console.log("Entrou no getCourt")
    const crid = id.crid

    fetch(API_BASE_URL + "courts/" + crid)
        .then(res => res.json())
        .then(court => {
            const container = document.createElement("div")

            const h1 = document.createElement("h1")
            h1.textContent = "Detalhes do Court"
            container.appendChild(h1)

            const ul = document.createElement("ul")

            const liName = document.createElement("li")
            liName.textContent = "Nome: " + court.name
            ul.appendChild(liName)

            const liCid = document.createElement("li")
            liCid.textContent = "CID: " + court.cid
            ul.appendChild(liCid)

            const liOwner = document.createElement("li")
            liOwner.textContent = "Owner: " + court.crid
            ul.appendChild(liOwner)


            const linkCourt = document.createElement("a")
            linkCourt.href = "#rental/" + court.cid + "/" + id.crid
            linkCourt.textContent = "Ver rentals"
            ul.appendChild(linkCourt)


            container.appendChild(ul)
            mainContent.replaceChildren(container)
        })

}

function getRentalCourt (mainContent, navBar, id){
    const cid = id.cid
    const crid = id.crid

    fetch(API_BASE_URL + "rental/"+ cid + "/" + crid )
        .then(res => res.json())
        .then(rentals => {
            const container = document.createElement("div")

            // Adiciona o título "Rentals"
            const h1 = document.createElement("h1")
            h1.textContent = "Rentals By Date"
            container.appendChild(h1)

            rentals.forEach(rental => {
                const card = document.createElement("div")
                card.className = "court-card"

                const user= document.createElement("p")
                user.textContent = "USER: " + rental.user

                const cid = document.createElement("p")
                cid.textContent = "CID: " + rental.cid

                const crid = document.createElement("p")
                crid.textContent = "CRID: " + rental.crid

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
            })
            const buttonBack = document.createElement("button")
            buttonBack.textContent = "Voltar ao court"
            buttonBack.className = "btn btn-secondary mt-3"
            buttonBack.onclick = () => {
                window.location.hash = "court/" + id.crid
            }
            container.appendChild(buttonBack)


            // Substitui o conteúdo da página
            mainContent.replaceChildren(container)
        })

}

function getRental (mainContent, navBar, id){

       const rid = id.rid

       fetch(API_BASE_URL + "rental/" + rid)
           .then(res => res.json())
           .then(rental => {
               const container = document.createElement("div")

               const h1 = document.createElement("h1")
               h1.textContent = "Detalhes do Rental"
               container.appendChild(h1)

               const ul = document.createElement("ul")

                const user= document.createElement("p")
                user.textContent = "USER: " + rental.user
                ul.appendChild(user)

                const cid = document.createElement("p")
                cid.textContent = "CID: " + rental.cid
                ul.appendChild(cid)

                const crid = document.createElement("p")
                crid.textContent = "CRID: " + rental.crid
                ul.appendChild(crid)

               const date = document.createElement("p")
               date.textContent = "DATE: " + rental.date
               ul.appendChild(date)

               const duration = document.createElement("p")
               duration.textContent = "DURATION: " + rental.duration
               ul.appendChild(duration)

/*
               const linkCourt = document.createElement("a")
               linkCourt.href = "#rental/" + court.cid + "/" + id.crid
               linkCourt.textContent = "Ver rentals"
               ul.appendChild(linkCourt)
               */

               const buttonBackCourt = document.createElement("button")
               buttonBackCourt.textContent = "Voltar ao court"
               buttonBackCourt.className = "btn btn-secondary mt-3"
               buttonBackCourt.onclick = () => {
                   window.location.hash = "court/" + rental.crid
               }

               container.appendChild(buttonBackCourt)

              const buttonBackUser = document.createElement("button")
               buttonBackUser.textContent = "Ver User details"
               buttonBackUser.className = "btn btn-secondary mt-3"
               buttonBackUser.onclick = () => {
                   window.location.hash = "user/" + rental.user
               }
               container.appendChild(buttonBackUser)





               container.appendChild(ul)
               mainContent.replaceChildren(container)
           })

   }


function getUser (mainContent, navBar, id){

       const uid = id.id

       fetch(API_BASE_URL + "user/" + uid)
           .then(res => res.json())
           .then(user => {
               const container = document.createElement("div")

               const h1 = document.createElement("h1")
               h1.textContent = "Detalhes do User"
               container.appendChild(h1)

               const ul = document.createElement("ul")

                const uid= document.createElement("p")
                uid.textContent = "Id: " + id.id
                ul.appendChild(uid)

               // uid,token,name,email

                const name = document.createElement("p")
                name.textContent = "Name: " + user.name
                ul.appendChild(name)

               const email = document.createElement("p")
               email.textContent = "Email: " + user.email
               ul.appendChild(email)


               const linkCourt = document.createElement("a") //ainda nao implementado
               linkCourt.href = "#rental/list/" + id.id
               linkCourt.textContent = "Ver rentals deste User"
               ul.appendChild(linkCourt)



               container.appendChild(ul)
               mainContent.replaceChildren(container)
           })

   }

function getListOfRentalsByUser(mainContent, navBar, id){
    console.log("Entrou no getListOfRentalsByUser")
    console.log("userId", id.user)
    const user = id.user

    fetch(API_BASE_URL + "rental/list/" + id.user )
        .then(res => res.json())
        .then(rentals => {
            const container = document.createElement("div")

            // Adiciona o título "Rentals"
            const h1 = document.createElement("h1")
            h1.textContent = "Rentals By Date"
            container.appendChild(h1)

            rentals.forEach(rental => {
                console.log("rental:" , rental )
                const card = document.createElement("div")
                card.className = "court-card"

                const user= document.createElement("p")
                user.textContent = "USER: " + rental.user

                const cid = document.createElement("p")
                cid.textContent = "CID: " + rental.cid

                const crid = document.createElement("p")
                crid.textContent = "CRID: " + rental.crid

                const date = document.createElement("p")
                date.textContent = "DATE: " + rental.date

                const duration = document.createElement("p")
                duration.textContent = "DURATION: " + rental.duration

                console.log("rentallllllllllllllllllllllllll", rental)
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
            })
            const buttonBack = document.createElement("button")
            buttonBack.textContent = "Voltar ao User Details"
            buttonBack.className = "btn btn-secondary mt-3"
            buttonBack.onclick = () => {
                window.location.hash = "user/" +id.user
            }
            container.appendChild(buttonBack)


            // Substitui o conteúdo da página
            mainContent.replaceChildren(container)
        })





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