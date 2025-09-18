package city.services

import city.domain._
import city.repo.OrderRepository
import cats.effect.kernel.Sync
import java.time.LocalDate
import cats.syntax.all._

// Domain Service: calcula la programación lineal (una obra a la vez)
final class SchedulerService[F[_]: Sync](orders: OrderRepository[F]) {

  def plan(kind: ConstructionType, requested: LocalDate): F[(LocalDate, LocalDate)] =
    orders.lastEndDate.map { lastEndOpt =>
      val startCandidate = requested.plusDays(1) // al día siguiente de la solicitud
      val start = lastEndOpt
        .map(_.plusDays(1))                      // o al día siguiente de la última terminada
        .map(le => if (le.isAfter(startCandidate)) le else startCandidate)
        .getOrElse(startCandidate)

      val end = start.plusDays(kind.durationDays.toLong - 1) // termina de noche ese día
      (start, end)
    }
}
