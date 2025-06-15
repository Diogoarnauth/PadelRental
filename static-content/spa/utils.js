import { div, h1, h2, createNavBar, footer, span, h5, br, a, button, select, option, input} from "./DSL.js"

// Constantes2
export const API_BASE_URL = window.location.origin + "/"

// Variáveis
export let iClubsList = 0
export let iCourtsList = 0
export let iCourtRentalList = 0
export let iUserRentalList = 0

/*
export let clubsListSize = 3
export let courtsListSize = 3
export let courtRentalsListSize = 3
export let userRentalListSize = 3


export let selectedDate
export let oldDate = 1

// Funções
export function incDecClubsPage(valid) {
    if (valid) {
        iClubsList = iClubsList + 1
    } else {
        iClubsList = iClubsList - 1
    }
}

export function incDecCourtsPage(valid) {
    if (valid) {
        iCourtsList = iCourtsList + 1
    } else {
        iCourtsList = iCourtsList - 1
    }
}

export function incDecCourtsRentalListPage(valid) {
    if (valid) {
        iCourtRentalList = iCourtRentalList + 1
    } else {
        iCourtRentalList = iCourtRentalList - 1
    }
}

export function incDecUserRentalListPage(valid) {
    if (valid) {
        iUserRentalList = iUserRentalList + 1
    } else {
        iUserRentalList = iUserRentalList - 1
    }
}

*/
export function loadNavBar (navBar){
    let refs = [
        { href: '#home', text: 'Home', className: 'myNavLinkClass' },
        { href: '#clubs', text: 'Clubs', className: 'myNavLinkClass' }
    ]
    createNavBar(refs, navBar)

}

export async function pagination(uri, listSize, incDec, mainContent, fun, i, navBar, id){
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

