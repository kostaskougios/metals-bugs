package world.model

import game.model.Id
import game.model.IdProvider
import game.model.duplicates
import org.easygame.model.TextureDef
import world.model.Types.Capacity
import world.model.ordnance.OrdnanceDef

trait ItemLike[I <: ItemLike[I]] extends Id[Int, I]:
  def name: String
  def spaceOccupied: Capacity
  def icon: TextureDef
  def minRequiredSupply: Int
  def maxRequiredSupply: Int
  def canBeManufactured: Boolean

object ItemLike:
  given IdProvider[Int, ItemLike[?]] with
    def apply(a: ItemLike[?]) = a.id

  val All: List[ItemLike[?]] = OrdnanceDef.All ++ ResourceDef.values
  if All.duplicates.nonEmpty then throw IllegalStateException(s"there is a duplicate id: ${All.duplicates}")
