package game.model

trait AnyValue[V]:
  def value: V
case class StringAnyValue(value: String) extends AnyValue[String]

object AnyValue:
  def apply(a: Any): AnyValue[?] = a match
    case s: String => StringAnyValue(s)
    case _         => StringAnyValue(a.toString)
