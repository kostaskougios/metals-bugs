package world.model

import org.easygame.model.TextureDef

object PartInstanceIcons:
  val Damage        = TextureDef("res://assets/images/damaged-part.png")
  val Destroyed     = TextureDef("res://assets/images/destroyed-part.png")
  val FuelLoad      = TextureDef("res://assets/images/fuel.png")
  val Ordnance      = TextureDef("res://assets/images/ordnance-load.png")
  val BuildProgress = TextureDef("res://assets/images/build-progress.png")
  val Routes        = TextureDef("res://assets/icons/routes-64x64.png")

  val All = List(Damage, Destroyed, FuelLoad, Ordnance, BuildProgress, Routes)
