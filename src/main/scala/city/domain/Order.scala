package city.domain

import java.time.LocalDate
import java.util.UUID

sealed trait OrderStatus
object OrderStatus {
  case object Pending     extends OrderStatus // programada
  case object InProgress  extends OrderStatus
  case object Finished    extends OrderStatus
}

final case class OrderId(value: String) extends AnyVal
object OrderId {
  def newId(): OrderId = OrderId(UUID.randomUUID().toString)
}

// Entidad de dominio
final case class Order(
                        id: OrderId,
                        kind: ConstructionType,
                        coordinates: Coordinates,
                        requestedAt: LocalDate,
                        plannedStart: LocalDate,
                        plannedEnd: LocalDate,
                        status: OrderStatus
                      )
