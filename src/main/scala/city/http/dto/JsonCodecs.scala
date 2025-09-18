package city.http.dto

import city.domain._
import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto._
import java.time.LocalDate

object JsonCodecs:
  // Primitivos de dominio
  given Encoder[OrderId]        = Encoder.encodeString.contramap(_.value)
  given Encoder[Coordinates]    = deriveEncoder[Coordinates]
  given Encoder[ConstructionType]= Encoder.encodeString.contramap(_.name)
  given Encoder[SummaryRes] = deriveEncoder[SummaryRes]


  given Encoder[OrderStatus] = Encoder.encodeString.contramap {
    case OrderStatus.Pending    => "Pending"
    case OrderStatus.InProgress => "InProgress"
    case OrderStatus.Finished   => "Finished"
  }

  given Encoder[LocalDate] = Encoder.encodeString.contramap(_.toString)

  // Finalmente Order (ya con todo lo anterior en scope)
  given Encoder[Order] = deriveEncoder[Order]
