package world.model

import scala.language.postfixOps

import game.model.*
import org.easygame.maths.MathExt
import world.model.Types.Capacity
import world.model.ordnance.OrdnanceDef
case class Load(
    fuelAmount: Capacity,
    items: List[ItemLoad],
    loadConfig: Option[LoadConfigRef]
):
  def nonEmpty: Boolean                                          = fuelAmount > 0 || items.nonEmpty
  def has(item: ItemLike[?]): Boolean                            = items.exists(_.item.id == item.id)
  def hasAtLeastOneOfAnyOf(ords: Iterable[OrdnanceDef]): Boolean = ords.exists(o => find(o).exists(_.count > 0))
  def itemsSpaceOccupied: Capacity                               = items.map(_.spaceOccupied).sum
  def spaceOccupied: Capacity                                    = itemsSpaceOccupied + fuelAmount
  def find(o: ItemLike[?]): Option[ItemLoad]                     = items.findById(o.id)
  def loadedCountOf(o: ItemLike[?]): Double                      = find(o).map(_.count).getOrElse(0.0)

  /** load ordnance and return the remaining amount if it couldn't load the full amount
    */
  def loadItem(item: ItemLike[?], amount: Double, availableCapacity: Double): (Load, Double) =
    val neededCapacity    = amount * item.spaceOccupied
    val remainingCapacity = availableCapacity - itemsSpaceOccupied
    val toLoadCapacity    = MathExt.minAboveEqualZero(neededCapacity, remainingCapacity)

    val loadingAmount = toLoadCapacity / item.spaceOccupied
    if loadingAmount < 0 then throw IllegalStateException(s"loadingAmount=$loadingAmount, remainingCapacity=$remainingCapacity, neededCapacity=$neededCapacity")
    val remaining0    = amount - loadingAmount
    val remaining     = if remaining0 < 0.00001 then 0.0 else remaining0
    (
      if loadingAmount == 0 then this else copy(items = items.addOrModify(item.id, ItemLoad(item, 0.0, 0))(_.add(loadingAmount))),
      remaining
    )

  def loadFuel(amount: Double, fuelCapacity: Capacity): (Load, Capacity) =
    val neededFuel    = fuelCapacity - fuelAmount
    val toLoad        = if amount - neededFuel > 0 then neededFuel else amount
    val newLoadedFuel = fuelAmount + toLoad
    (copy(fuelAmount = newLoadedFuel), amount - toLoad)

  def canSpend(cost: ResourceCost): Boolean  = canUnloadAtLeast(cost.resource, cost.cost)
  def spend(cost: ResourceCost): Load        = unloadItem(cost.resource, cost.cost)
  def spend(costs: List[ResourceCost]): Load =
    costs.foldLeft(this): (load, cost) =>
      load.spend(cost)

  def canUnloadAtLeast(item: ItemLike[?], amount: Double): Boolean =
    items.exists(i => i.item.id == item.id && i.count >= amount)

  def unloadItem(item: ItemLike[?], amount: Double): Load =
    val ol      = items.find(_.item.id == item.id).getOrElse(throw IllegalArgumentException(s"item $item not in $this"))
    val newLoad =
      if ol.count < amount then throw IllegalArgumentException(s"ol.count=${ol.count} , amount = $amount for $ol and $this")
      else
        val uOl = ol.add(-amount)
        if uOl.count == 0 && uOl.max == 0 then items |- uOl else items.update(uOl)
    copy(items = newLoad)

  def removeLoadConfig: Load                 = copy(loadConfig = None)
  def changeLoadConfig(lc: LoadConfig): Load =
    val (added, removed, updated) = items.diffDifferentType(lc.itemConfigs)
    val newLoad                   = added.map(_.toLoad) ++ removed
      .map: r =>
        r.withMax(0)
      .filterNot(ol => ol.count == 0 && ol.max == 0)
    ++ updated.map: (o, n) =>
      o.withMax(n.max)
    copy(items = newLoad.toList, loadConfig = Some(lc.toRef))

  def |+(ordnanceLoad: ItemLoad): Load =
    copy(items = items |+ ordnanceLoad)

object Load:
  val Empty = Load(0, Nil, None)
