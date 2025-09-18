package city.services

import cats.effect.Sync
import cats.syntax.all._
import city.domain._
import city.repo.{InventoryRepository, OrderRepository}
import city.time.Clock
import java.time.LocalDate

// Application Service (coordina reglas, repos y dominios)
final class OrderService[F[_]: Sync](
                                      orders: OrderRepository[F],
                                      inventory: InventoryRepository[F],
                                      scheduler: SchedulerService[F],
                                      clock: Clock[F]
                                    ) {

  // Command: crear solicitud + orden programada
  def requestOrder(kind: ConstructionType, coords: Coordinates, requestedAt: LocalDate): F[Order] =
    for {
      // 1) Coordenadas libres
      occupied <- orders.existsAt(coords)
      _        <- if (occupied) Sync[F].raiseError(new RuntimeException("Coordenadas ocupadas")) else Sync[F].unit

      // 2) Materiales suficientes
      inv      <- inventory.get
      _        <- if (inv.hasEnough(kind.requirements)) Sync[F].unit
      else Sync[F].raiseError(new RuntimeException("Materiales insuficientes"))

      // 3) Reserva de materiales
      _        <- inventory.set(inv.consume(kind.requirements))

      // 4) Programación
      se        <- scheduler.plan(kind, requestedAt)   // <- aquí
      (start, end) = se                                // <- y aquí

      // 5) Persistir orden
      order = Order(
        id = OrderId.newId(),
        kind = kind,
        coordinates = coords,
        requestedAt = requestedAt,
        plannedStart = start,
        plannedEnd = end,
        status = OrderStatus.Pending
      )
      _ <- orders.save(order)
    } yield order

  // Queries
  def listOrders: F[List[Order]] = orders.all

  def projectFinishDate: F[Option[LocalDate]] =
    orders.lastEndDate

  def summary: F[(Int, Int, Map[String, Int])] =
    orders.all.map { os =>
      val pending    = os.count(_.status == OrderStatus.Pending)
      val inProgress = os.count(_.status == OrderStatus.InProgress)
      val finishedByType =
        os.filter(_.status == OrderStatus.Finished)
          .groupBy(_.kind.name).view.mapValues(_.size).toMap
      (pending, inProgress, finishedByType)
    }

  // “Mañana”: mover a En Progreso si corresponde
  def morningCheck(date: LocalDate): F[Int] =
    for {
      all <- orders.all
      toStart = all.filter(o => o.status == OrderStatus.Pending && o.plannedStart.isEqual(date))
      _ <- toStart.traverse_(o => orders.update(o.copy(status = OrderStatus.InProgress)))
    } yield toStart.size

  // “Noche”: mover a Finalizado si corresponde
  def nightCheck(date: LocalDate): F[Int] =
    for {
      all <- orders.all
      toFinish = all.filter(o => o.status == OrderStatus.InProgress && o.plannedEnd.isEqual(date))
      _ <- toFinish.traverse_(o => orders.update(o.copy(status = OrderStatus.Finished)))
    } yield toFinish.size
}
