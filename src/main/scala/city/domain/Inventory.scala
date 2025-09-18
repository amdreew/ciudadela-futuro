package city.domain

// Agregado de Inventario (Value Object + lógica en servicio)
final case class Inventory(stock: Map[Material, Int]) {
  def hasEnough(req: Map[Material, Int]): Boolean =
    req.forall { case (m, q) => stock.getOrElse(m, 0) >= q }

  def consume(req: Map[Material, Int]): Inventory =
    copy(stock = req.foldLeft(stock) {
      case (acc, (m, q)) => acc.updated(m, acc.getOrElse(m, 0) - q)
    })

  def add(delta: Map[Material, Int]): Inventory =
    copy(stock = delta.foldLeft(stock) {
      case (acc, (m, q)) => acc.updated(m, acc.getOrElse(m, 0) + q)
    })
}
object Inventory {
  val empty: Inventory = Inventory(Map.empty)
}
