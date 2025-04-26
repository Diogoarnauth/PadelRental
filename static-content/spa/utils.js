// utils.js

// Constantes
export const API_BASE_URL = "http://localhost:8080/"

// Variáveis
export let iClubsList = 0
export let iCourtsList = 0
export let iCourtRentalList = 0
export let iUserRentalList = 0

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
