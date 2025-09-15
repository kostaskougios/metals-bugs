package world.model
import game.model.|+

case class Manufacture(
    config: Option[ManufactureConfigRef],
    orders: List[ManufactureOrder]
):
  def |+(order: ManufactureOrder): Manufacture        = copy(orders = orders |+ order)
  def removeConfig: Manufacture                       = copy(config = None)
  def changeConfig(c: ManufactureConfig): Manufacture = Manufacture(Some(c.toRef), c.orders)
  def isEmpty: Boolean                                = orders.isEmpty

object Manufacture:
  val Empty = Manufacture(None, Nil)
