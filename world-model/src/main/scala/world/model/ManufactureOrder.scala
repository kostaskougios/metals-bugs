package world.model
import game.model.Id

case class ManufactureOrder(item: ItemLike[?], max: Int) extends BaseItemConfig with Id[Int, ManufactureOrder]
