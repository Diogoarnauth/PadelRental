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
export function login(mainContent, navBar) {
    loadNavBar(navBar)

    const usernameInput = input({
        id: "username",
        placeholder: "Username",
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

                // Faz o pedido à API com a URL correta
                const res = await fetch(API_BASE_URL + `user/authenticate/email/${email}/password/${password}`, {
                    method: "GET",
                    headers: { "Content-Type": "application/json" }
                })

                const json = await res.json()

                if (json.message) {
                    // Se a resposta contiver uma mensagem de erro, mostramos o alerta
                    alert(json.message)
                    return
                }

                // Se a resposta for válida, guardamos o token e uid no localStorage
                localStorage.setItem("token", json.token)
                localStorage.setItem("uid", json.uid)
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