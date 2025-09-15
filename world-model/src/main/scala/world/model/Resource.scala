package world.model

import scala.collection.immutable.IntMap

import org.easygame.model.MaterialDef
import org.easygame.model.TextureDef
import world.model.Types.Capacity

sealed trait Resource:
  def name: String = resourceDef.name
  def resourceDef: ResourceDef
  def coordsXZ: CoordsXZ
  def quantity: Double

  def icon: TextureDef = resourceDef.icon

case class Wood(coordsXZ: CoordsXZ, quantity: Double) extends Resource:
  override def resourceDef = ResourceDef.Wood

case class Stone(coordsXZ: CoordsXZ, quantity: Double) extends Resource:
  override def resourceDef = ResourceDef.Stone

case class Iron(coordsXZ: CoordsXZ, quantity: Double) extends Resource:
  override def resourceDef = ResourceDef.Iron

case class Coal(coordsXZ: CoordsXZ, quantity: Double) extends Resource:
  override def resourceDef = ResourceDef.Coal

enum ResourceDef(
    val id: Int,
    val name: String,
    val spaceOccupied: Capacity,
    val minRequiredSupply: Int,
    val maxRequiredSupply: Int,
    val icon: TextureDef,
    val resourceMaterial: MaterialDef,
    val renderDy: Double
) extends ItemLike[ResourceDef]:
  override def canBeManufactured = false

  case Wood  extends ResourceDef(1, "Wood", 2, 10, 50, HexIcons.Wood, MaterialDef("res://assets/material/wood-resource.tres"), 0.014)
  case Stone extends ResourceDef(2, "Stone", 3, 10, 50, HexIcons.Stone, MaterialDef("res://assets/material/stone-resource.tres"), 0.013)
  case Iron  extends ResourceDef(3, "Iron", 2, 10, 50, HexIcons.Iron, MaterialDef("res://assets/material/iron-resource.tres"), 0.011)
  case Coal  extends ResourceDef(4, "Coal", 3, 10, 50, HexIcons.Coal, MaterialDef("res://assets/material/coal-resource.tres"), 0.012)

object ResourceDef:
  val Drillable = (ResourceDef.values.toSet - ResourceDef.Wood).toList
  val ById      = IntMap.from(ResourceDef.values.map(r => (r.id, r)))
  val All       = ResourceDef.values.toList
