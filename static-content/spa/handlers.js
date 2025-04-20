import {div, h1, createNavBar, footer, span,h5, br} from "./DSL.js"


const API_BASE_URL = "http://localhost:8080/"

    function getHome(mainContent, navBar) {

        let refs=[
            {href: '#home', text: 'Home', className: 'myNavLinkClass'},
            {href: '#clubs', text: 'Clubs', className: 'myNavLinkClass'},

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

    function getClubs(mainContent){
        fetch(API_BASE_URL + "clubs", { mode: "no-cors" }) //retirar a cena do cors depois

            .then(res => {
                console.log("res", res)
                res.json()
            })
            .then(clubs => {
                const div = document.createElement("div")

                const h1 = document.createElement("h1")
                const text = document.createTextNode("Clubs")
                h1.appendChild(text)
                div.appendChild(h1)

                clubs.forEach(s => {
                    const p = document.createElement("p")
                    const a = document.createElement("a")
                    console.log("s:", s)
                    const aText = document.createTextNode("Link Example to clubs/" + s.number);
                    a.appendChild(aText)
                    a.href="#clubs/" + s.number
                    p.appendChild(a)
                    div.appendChild(p)
                })
                mainContent.replaceChildren(div)
            })
    }




export const handlers = {
    getHome,
    getClubs,
}

export default handlers