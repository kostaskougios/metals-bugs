package world.model

import game.model.Id
import org.easygame.model.ColorRGBA
import org.easygame.model.Model
import org.easygame.model.TextureDef

final case class HexDef(
    id: Byte,
    name: String,
    modelName: String,
    icon: TextureDef,
    color: ColorRGBA,
    isWater: Boolean = false,
    isUndefined: Boolean = false,
    isGrass: Boolean = false,
    isMud: Boolean = false,
    moveCost: Double = 1
) extends Id[Byte, HexDef]:
  def isSameTypeAs(hd: HexDef): Boolean = this eq hd
  var model: Model                      = null
  lazy val col: Model                   =
    if model == null then throw NullPointerException(s"no model node for $this")
    model.children.find(_.name == "col").getOrElse(throw IllegalStateException(s"no `col` node for $this"))
  lazy val hitBoxSz                     = col.size.get

object HexDef:
  val Grass     = HexDef(1, "Plains", "grass", HexIcons.Grass, ColorRGBA(0.0667, 1, 0.0902, 1.0), isGrass = true)
  val Mud       = HexDef(2, "Rough", "mud", HexIcons.Mud, ColorRGBA(0.9059, 0.6196, 0.1333, 1), isMud = true, moveCost = 2)
  val Water     = HexDef(3, "Sea/Lake", "water", HexIcons.Water, ColorRGBA(0.1529, 0.3529, 0.9059, 1), isWater = true, moveCost = Double.NaN)
  val Undefined = HexDef(4, "Undefined", "undefined", HexIcons.Grass, ColorRGBA.Black, isUndefined = true, moveCost = Double.NaN)
  val WorldEdge = HexDef(5, "World Edge", "world-edge", HexIcons.WorldEdge, ColorRGBA.Yellow, moveCost = Double.NaN)

  val All  = List(Grass, Mud, Water, Undefined, WorldEdge)
  val ById = All.map(hd => (hd.id, hd)).toMap
  if All.size != ById.size then throw IllegalStateException("HexDef's probably contain duplicate id")
