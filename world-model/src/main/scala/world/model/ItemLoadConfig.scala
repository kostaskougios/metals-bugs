package world.model

import game.model.Id

case class ItemLoadConfig(item: ItemLike[?], max: Int) extends BaseItemConfig with Id[Int, ItemLoadConfig]:
  def toLoad: ItemLoad = ItemLoad(item, 0, max)
