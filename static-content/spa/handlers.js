import { div, h1, h2, createNavBar, footer, span, h5, br, a, button, select, option, input} from "./DSL.js"
import user from "./handlers/userHandler.js";
import club from "./handlers/clubHandler.js"
import court from "./handlers/courtHandler.js"
import rental from "./handlers/rentalHandler.js"

import {
    API_BASE_URL,
    loadNavBar,
    pagination,
} from "../utils.js"

let selectedDate
let oldDate = 1

export function getHome(mainContent, navBar) {
    console.log("getHome")
    const id = localStorage.getItem('id') || null;
    console.log("id", id)
    const email = localStorage.getItem('email') || null;


    let refs = [
        { href: '#home', text: 'Home', className: 'myNavLinkClass' },
        { href: '#clubs', text: 'Clubs', className: 'myNavLinkClass' },
    ]

    if (id == null) {
        refs.push({ href: '#login', text: 'Login', className: 'myNavLinkClass' })
    } else {
        refs.push({ href: '#home', text: 'Logout', className: 'myNavLinkClass', onclick: logoutHandler })
    }

    createNavBar(refs, navBar)

    const footerElement = footer(
        { className: "footer mt-auto py-3 fixed-bottom bg-transparent text-white" },
        div(
            { className: "container d-flex justify-content-center" },
            span({ className: "myFooterClass" }, "© 2025 Diogo Leitão - Carolina Coelho - Renata Castanheira. All rights reserved.")
        )
    )

    let text
    if (id !== null) {
        text = `Welcome ${email}!`
    } else {
        text = "Welcome to the Padel App! Please login to access the full functionality of the app."
    }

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
                    club.getClubByName(mainContent, navBar, name)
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

function logoutHandler() {
console.log("olaaaaaaaaaaaaaaa")
    localStorage.setItem('id', null)
    localStorage.removeItem('id')
        localStorage.setItem('token', null)
        localStorage.removeItem('token')
            localStorage.setItem('email', null)
            localStorage.removeItem('email')
            console.log("<ID>", localStorage.getItem('id'))
            console.log("<token>", localStorage.getItem('token'))
            console.log("<email>", localStorage.getItem('email'))

            //forçar o refresh
    window.location.hash = ''
    window.location.hash = 'home'
}


export function login(mainContent, navBar) {
    loadNavBar(navBar)

    const usernameInput = input({
        id: "email",
        placeholder: "email",
        className: "form-control mb-3"
    })

    const passwordInput = input({
        id: "password",
        type: "password",
        placeholder: "Password",
        className: "form-control mb-3"
    })

    const loginBtn = button(
        {
            id: "loginButton",
            className: "btn btn-primary",
            onclick: async () => {
                const email = usernameInput.value.trim()  // O campo de username aqui é o e-mail
                const password = passwordInput.value.trim()

                if (!email || !password) {
                    alert("Preenche todos os campos.")
                    return
                }

                console.log("vai chamar o webApi")

                // Faz o pedido à API com a URL correta
                const res = await fetch(API_BASE_URL + `user/authenticate/email/${email}/password/${password}`, {
                    method: "GET",
                    headers: { "Content-Type": "application/json" }
                })

                console.log("chamou o webApi", res)

                const json = await res.json()

                console.log("chamou o webApi", json)


                if (json.message) {
                    alert(json.message)
                    return
                }

                console.log("VOU GUARDAR A INFO")
                // Guardar token e uid na localStorage
                localStorage.setItem("token", json.token)
                localStorage.setItem("id", json.uid)
                localStorage.setItem("email", email)
                console.log("<ID do login>", localStorage.getItem('id'))
                console.log("<token do login>", localStorage.getItem('token'))
                console.log("<email do login>", localStorage.getItem('email'))

                alert("Login efetuado com sucesso!")


                // Redireciona para a página home
                window.location.hash = "home"
            }
        },
        "Login"
    )

    const signupBtn = button(
        {
            id: "signupButton",
            className: "btn btn-secondary mt-2",
            onclick: () => {
                window.location.hash = "signup"
            }
        },
        "Signup"
    )

    const container = div(
        { className: "container mt-3" },
        h2({}, "Login into your account"),
        usernameInput,
        passwordInput,
        loginBtn,
        h5({ className: "mt-3" }, "Don't have an account yet? Create one now!"),
        signupBtn
    )

    mainContent.replaceChildren(container)
}

export function signup(mainContent, navBar) {
    loadNavBar(navBar)

    const nameInput = input({
        id: "name",
        placeholder: "Name",
        className: "form-control mb-3"
    })

    const passwordInput = input({
        id: "password",
        type: "password",
        placeholder: "Password",
        className: "form-control mb-3"
    })

    const emailInput = input({
        id: "email",
        placeholder: "Email",
        className: "form-control mb-3"
    })

    const signupBtn = button(
        {
            className: "btn btn-primary mt-2",
            onclick: async () => {
                const name = nameInput.value.trim()
                const email = emailInput.value.trim()
                const password = passwordInput.value.trim()

                if (!name || !email || !password) {
                    alert("Preenche todos os campos.")
                    return
                }

                // Enviar os dados para a API
                const res = await fetch(API_BASE_URL + "users", {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({ name, email, password })
                })

                const json = await res.json()

                console.log("json")

                if (json.message) {
                    alert(json.message)
                    return
                }

                alert("Conta criada com sucesso!")
                window.location.hash = "login"
            }
        },
        "Signup"
    )

    const container = div(
        { className: "container mt-3" },
        h2({}, "Create your account"),
        nameInput,
        passwordInput,
        emailInput,
        signupBtn
    )

    mainContent.replaceChildren(container)
}

export const handlers = {
    getHome,
    login,
    signup,
    user,
    club,
    court,
    rental,
    //getRentalsCourt,
    //getRental,
    //getUser,
    //getListOfRentalsByUser,
    //getAvailableHours,
    //createClub,
    //createCourt,
    //createRental,
    //deleteRental,
    //updateRental
}

export default handlers
