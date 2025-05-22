import { div, h1, h2, createNavBar, footer, span, h5, br, a, button, select, option, input} from "../DSL.js"

import {
    API_BASE_URL,
    loadNavBar,
    pagination
} from "../utils.js"

async function getUser(mainContent, navBar, id) {
    console.log("getUser")
    loadNavBar(navBar)

    const uid = id.id

        const userRes = await fetch(API_BASE_URL + "user/" + uid)
        const userInfo = await userRes.json()

    if (userInfo.status === 404 && userInfo.message) {
        alert(`${userInfo.message}`);
        return;
    }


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

export const user = {
    getUser,
}

export default user
