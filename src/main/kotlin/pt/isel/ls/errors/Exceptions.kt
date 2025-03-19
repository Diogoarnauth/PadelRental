import kotlinx.serialization.Serializable
import org.http4k.core.HttpMessage
import org.http4k.core.Status


data class ErrorMessage (val status: Status, val name: String, val message:String)
