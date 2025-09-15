package game.model

trait Zero[A]:
  def zero: A

object Zero:
  def apply[A](using z: Zero[A]): A = z.zero
  // Instances for common types
  given Zero[Int] with
    def zero = 0
  given Zero[String] with
    def zero = ""
