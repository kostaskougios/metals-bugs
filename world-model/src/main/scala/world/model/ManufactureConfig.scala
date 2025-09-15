package world.model
import game.model.*
import monocle.syntax.all.*

case class ManufactureConfig(
    id: Int, // unique per player
    name: String,
    orders: List[ManufactureOrder]
) extends Config[ManufactureConfig]:
  def toRef: ManufactureConfigRef = ManufactureConfigRef(id)

  def withName(n: String): ManufactureConfig = copy(name = n)

  def maxItemManufacture(item: ItemLike[?], max: Int): ManufactureConfig =
    copy(orders = orders |+ ManufactureOrder(item, max))

  def enableDisable(item: ItemLike[?], onOff: Boolean): ManufactureConfig =
    this
      .focus(_.orders)
      .modify: mo =>
        if onOff then mo |+ ManufactureOrder(item, 10)
        else mo.removeById(item.id)
  def toSummaryString: String                                             = s"ManufactureConfig($id,$name,${orders.map(_.item.name).mkString("-")})"

case class ManufactureConfigRef(id: Int) extends Id[Int, ManufactureConfig]
