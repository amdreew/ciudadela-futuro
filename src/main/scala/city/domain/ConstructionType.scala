package city.domain

sealed trait ConstructionType {
  def name: String
  def requirements: Map[Material, Int]
  def durationDays: Int
}

object ConstructionType {
  case object Casa extends ConstructionType {
    val name = "Casa"
    val requirements = Map(
      Material.Ce -> 100, Material.Gr -> 50, Material.Ar -> 90,
      Material.Ma -> 20,  Material.Ad -> 100
    )
    val durationDays = 3
  }
  case object Lago extends ConstructionType {
    val name = "Lago"
    val requirements = Map(
      Material.Ce -> 50, Material.Gr -> 60, Material.Ar -> 80,
      Material.Ma -> 10, Material.Ad -> 20
    )
    val durationDays = 2
  }
  case object Cancha extends ConstructionType {
    val name = "Cancha de fútbol"
    val requirements = Map(
      Material.Ce -> 20, Material.Gr -> 20, Material.Ar -> 20,
      Material.Ma -> 20, Material.Ad -> 20
    )
    val durationDays = 1
  }
  case object Edificio extends ConstructionType {
    val name = "Edificio"
    val requirements = Map(
      Material.Ce -> 200, Material.Gr -> 100, Material.Ar -> 180,
      Material.Ma -> 40,  Material.Ad -> 200
    )
    val durationDays = 6
  }
  case object Gimnasio extends ConstructionType {
    val name = "Gimnasio"
    val requirements = Map(
      Material.Ce -> 50, Material.Gr -> 25, Material.Ar -> 45,
      Material.Ma -> 10, Material.Ad -> 50
    )
    val durationDays = 2
  }

  val values: List[ConstructionType] =
    List(Casa, Lago, Cancha, Edificio, Gimnasio)

  def fromString(s: String): Option[ConstructionType] =
    values.find(_.name.equalsIgnoreCase(s.trim) || s.trim.equalsIgnoreCase("Cancha"))
}
