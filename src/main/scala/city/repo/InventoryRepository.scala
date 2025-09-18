package city.repo

import cats.effect.kernel.Sync
import cats.effect.Ref
import city.domain._
import cats.syntax.all._

trait InventoryRepository[F[_]] {
  def get: F[Inventory]
  def set(inv: Inventory): F[Unit]
  def reload(delta: Map[Material, Int]): F[Unit]
}

object InventoryRepository {
  def make[F[_]: Sync](): F[InventoryRepository[F]] =
    Ref.of[F, Inventory](Inventory.empty).map { ref =>
      new InventoryRepository[F] {
        def get: F[Inventory] = ref.get
        def set(inv: Inventory): F[Unit] = ref.set(inv)
        def reload(delta: Map[Material, Int]): F[Unit] =
          ref.update(_.add(delta))
      }
    }
}
