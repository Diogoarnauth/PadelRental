package pt.isel.ls.webApi.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class RENTAL(val id : Int,
                  val user: Int, //para a lista do user
                  val cid: Int, //club
                  val crid: Int, //court
                  val date : LocalDateTime, //só precisa até á hora
                  val duration : Int
)