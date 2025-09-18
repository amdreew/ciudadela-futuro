package city.http.dto

import io.circe._
import io.circe.generic.semiauto._
import city.domain._
import java.time.LocalDate
import cats.syntax.either._
import cats.syntax.all._


final case class CreateOrderReq(kind: String, x: Int, y: Int, requestedAt: String)
final case class CreateOrderRes(id: String, start: String, end: String, status: String)
final case class ReloadReq(materials: Map[String, Int])
final case class SummaryRes(
                             pending: Int,
                             inProgress: Int,
                             finishedByType: Map[String, Int]
                           )

// Encoders/Decoders
object DTOs {
  implicit val createOrderReqDecoder: Decoder[CreateOrderReq] = deriveDecoder
  implicit val createOrderResEncoder: Encoder[CreateOrderRes] = deriveEncoder
  implicit val reloadReqDecoder: Decoder[ReloadReq]           = deriveDecoder

  // Helpers
  def parseKind(s: String): Either[String, ConstructionType] =
    ConstructionType.fromString(s).toRight(s"Tipo de construcción inválido: $s")

  def parseDate(s: String): Either[String, LocalDate] =
    Either.catchNonFatal(LocalDate.parse(s)).leftMap(_.getMessage)

  def parseMaterials(m: Map[String, Int]): Either[String, Map[Material, Int]] =
    m.toList.traverse { case (k, v) =>
      Material.fromString(k).toRight(s"Material inválido: $k").map(_ -> v)
    }.map(_.toMap)
}
