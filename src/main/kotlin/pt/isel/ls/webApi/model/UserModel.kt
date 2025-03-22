package pt.isel.ls.webApi.model

import kotlinx.serialization.Serializable

@Serializable
data class USER(internal val uid : Int, internal val token: String, val name: String, val email: String)