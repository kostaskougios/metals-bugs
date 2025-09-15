package game.model

trait ZeroOfId[ID, A]:
  def zero(id: ID): A

object ZeroOfId:
  def apply[ID, A](id: ID)(using z: ZeroOfId[ID, A]): A = z.zero(id)
