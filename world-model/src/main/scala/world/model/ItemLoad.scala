package world.model

import game.model.Id
import world.model.Types.Capacity

final case class ItemLoad(
    item: ItemLike[?],
    count: Double,
    max: Int
) extends Id[Int, ItemLoad]
    with BaseItemConfig:
  def withMax(max: Int): ItemLoad = copy(max = max)

  def itemAs[A <: ItemLike[?]]: A = item.asInstanceOf[A]

  def hasAtLeast1: Boolean     = count > 0
  def removeOne: ItemLoad      = if count > 0 then copy(count = count - 1) else throw IllegalStateException(s"tried to fire an ordnance when count <=0 : $this")
  def spaceOccupied: Capacity  = item.spaceOccupied * count.toDouble
  def add(v: Double): ItemLoad = copy(count = count + v)

  def toItemConfig: ItemLoadConfig = ItemLoadConfig(item, max)

  def toSummaryString: String                   = s"OrdnanceLoad(${item.name},$count,$max)"
  def toItemCountTuple: (ItemLike[?], Capacity) = (item, count)
