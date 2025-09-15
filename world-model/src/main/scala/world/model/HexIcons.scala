package world.model

import org.easygame.model.TextureDef

object HexIcons:
  val Grass     = TextureDef("res://assets/images/grass-type.png")
  val Mud       = TextureDef("res://assets/images/mud-type.png")
  val Water     = TextureDef("res://assets/images/water-type.png")
  val WorldEdge = TextureDef("res://assets/images/water-type.png")

  val Coords   = TextureDef("res://assets/images/coords.png")
  val MoveCost = TextureDef("res://assets/images/move-cost.png")

  val Wood  = TextureDef("res://assets/images/wood.png")
  val Iron  = TextureDef("res://assets/images/iron.png")
  val Stone = TextureDef("res://assets/images/stone.png")
  val Coal  = TextureDef("res://assets/images/coal.png")

  val All = List(Coords, MoveCost, Grass, Mud, Water, WorldEdge, Wood, Iron, Stone, Coal)
