package city.domain

sealed trait Material { def code: String }
object Material {
  case object Ce extends Material { val code = "Ce" }
  case object Gr extends Material { val code = "Gr" }
  case object Ar extends Material { val code = "Ar" }
  case object Ma extends Material { val code = "Ma" }
  case object Ad extends Material { val code = "Ad" }

  val values: List[Material] = List(Ce, Gr, Ar, Ma, Ad)

  def fromString(s: String): Option[Material] =
    values.find(_.code.equalsIgnoreCase(s))
}
