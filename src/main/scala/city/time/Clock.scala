package city.time

import cats.syntax.all._
import cats.effect.kernel.Sync
import cats.effect.Ref

import java.time.LocalDate

// Reloj controlado (permite “mañana/noche” del enunciado)
trait Clock[F[_]] {
  def getDate: F[LocalDate]
  def setDate(date: LocalDate): F[Unit]
}

object Clock {
  def make[F[_]: Sync](): F[Clock[F]] =
    Ref.of[F, LocalDate](LocalDate.now()).map { ref =>
      new Clock[F] {
        def getDate: F[LocalDate] = ref.get
        def setDate(d: LocalDate): F[Unit] = ref.set(d)
      }
    }
}
