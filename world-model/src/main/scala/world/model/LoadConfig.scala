package world.model

import game.model.*

final case class LoadConfig(
    id: Int, // unique per player
    name: String,
    itemConfigs: List[ItemLoadConfig]
) extends Config[LoadConfig]:
  def toRef: LoadConfigRef               = LoadConfigRef(id)
  def withName(name: String): LoadConfig = copy(name = name)

  def enableDisable(item: ItemLike[?], onOff: Boolean): LoadConfig =
    val oc = ItemLoadConfig(item, item.maxRequiredSupply)
    if onOff then copy(itemConfigs = itemConfigs |+ oc)
    else copy(itemConfigs = itemConfigs |- oc)

  def maxItemOrders(item: ItemLike[?], max: Int): LoadConfig =
    val oc = ItemLoadConfig(item, max)
    if max == 0 then copy(itemConfigs = itemConfigs |- oc) else copy(itemConfigs = itemConfigs |+ oc)

  def toSummaryString: String = s"LoadConfig($id,$name,${itemConfigs.map(_.item.name).mkString("-")})"

case class LoadConfigRef(id: Int) extends Id[Int, LoadConfig]

object LoadConfigRef:
  val None = LoadConfigRef(-1)
