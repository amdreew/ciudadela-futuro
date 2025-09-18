package city.repo

import cats.syntax.all._
import cats.effect.kernel.Sync
import cats.effect.Ref
import city.domain.*

import java.time.LocalDate

trait OrderRepository[F[_]] {
  def all: F[List[Order]]
  def save(o: Order): F[Unit]
  def existsAt(coords: Coordinates): F[Boolean]
  def lastEndDate: F[Option[LocalDate]]
  def update(o: Order): F[Unit]
}

object OrderRepository {
  def make[F[_]: Sync](): F[OrderRepository[F]] =
    Ref.of[F, List[Order]](List.empty).map { ref =>
      new OrderRepository[F] {
        def all: F[List[Order]] = ref.get.map(_.sortBy(_.plannedStart.toEpochDay))
        def save(o: Order): F[Unit] = ref.update(o :: _)
        def update(o: Order): F[Unit] =
          ref.update(_.map(old => if (old.id == o.id) o else old))

        def existsAt(coords: Coordinates): F[Boolean] =
          ref.get.map(_.exists(_.coordinates == coords))

        def lastEndDate: F[Option[LocalDate]] =
          ref.get.map(_.map(_.plannedEnd).sortBy(_.toEpochDay).lastOption)
      }
    }
}
