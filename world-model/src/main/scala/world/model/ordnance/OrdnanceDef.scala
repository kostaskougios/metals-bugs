package world.model.ordnance

import game.model.duplicates
import game.model.toMapById
import org.easygame.model.Model
import org.easygame.model.TextureDef
import world.model.BuildCost
import world.model.ExplosionDef
import world.model.HasCost
import world.model.ItemLike
import world.model.Types.*

case class OrdnanceDef(
    id: Int,
    name: String,
    softAttack: DamagePerHit,
    hardAttack: DamagePerHit,
    spaceOccupied: Capacity,
    speed: SpeedInWorldCoordsPerFrame,
    modelName: String,
    explosionDef: ExplosionDef,
    minRequiredSupply: Int, // below the minimum the troop should have a "low supply" icon
    maxRequiredSupply: Int, // the troop should not load more than this, and it should unload any ordnance over this max
    icon: TextureDef,
    cost: BuildCost
) extends ItemLike[OrdnanceDef]
    with HasCost:
  var model: Model               = Model.Invalid
  override def canBeManufactured = true

object OrdnanceDef:
  val ShellMultiplier = 4
  val BasicShellCost  = BuildCost(0, 0, 1, 0.5, 1, 1)
  val BasicBulletCost = BuildCost(0, 0, 0.1, 0.1, 0.1, 0.1)
  val HE45mm          =
    OrdnanceDef(
      101,
      "45mm HE",
      ShellMultiplier * 60,
      ShellMultiplier * 30,
      1,
      1.6,
      PlaceHolderModel,
      ExplosionDef.StandardX4,
      10,
      40,
      OrdnanceIcons.HE45mm64x64,
      BasicShellCost
    )
  val AP45mm          =
    OrdnanceDef(
      102,
      "45mm AP",
      ShellMultiplier * 30,
      ShellMultiplier * 70,
      1,
      1.6,
      PlaceHolderModel,
      ExplosionDef.StandardX4,
      10,
      40,
      OrdnanceIcons.AP45mm64x64,
      BasicShellCost * 1.1
    )
  val HE75mm          =
    OrdnanceDef(
      103,
      "75mm HE",
      ShellMultiplier * 80,
      ShellMultiplier * 40,
      2,
      1.68,
      PlaceHolderModel,
      ExplosionDef.StandardX4,
      10,
      40,
      OrdnanceIcons.HE75mm64x64,
      BasicShellCost * 1.2
    )
  val AP75mm          =
    OrdnanceDef(
      104,
      "75mm AP",
      ShellMultiplier * 40,
      ShellMultiplier * 90,
      2,
      1.68,
      PlaceHolderModel,
      ExplosionDef.StandardX4,
      10,
      40,
      OrdnanceIcons.AP75mm64x64,
      BasicShellCost * 1.3
    )
  val HE90mm          =
    OrdnanceDef(
      105,
      "90mm HE",
      ShellMultiplier * 85,
      ShellMultiplier * 50,
      3,
      1.8,
      PlaceHolderModel,
      ExplosionDef.StandardX4,
      10,
      40,
      OrdnanceIcons.HE90mm64x64,
      BasicShellCost * 1.4
    )
  val AP90mm          = OrdnanceDef(
    106,
    "90mm AP",
    ShellMultiplier * 35,
    ShellMultiplier * 100,
    3,
    1.8,
    PlaceHolderModel,
    ExplosionDef.StandardX4,
    10,
    40,
    OrdnanceIcons.AP90mm64x64,
    BasicShellCost * 1.5
  )
  val HE120mm         =
    OrdnanceDef(
      107,
      "120mm HE",
      ShellMultiplier * 90,
      ShellMultiplier * 50,
      4,
      2,
      PlaceHolderModel,
      ExplosionDef.StandardX4,
      10,
      40,
      OrdnanceIcons.HE120mm64x64,
      BasicShellCost * 1.7
    )
  val AP120mm         =
    OrdnanceDef(
      108,
      "120mm AP",
      ShellMultiplier * 30,
      ShellMultiplier * 100,
      4,
      2,
      PlaceHolderModel,
      ExplosionDef.StandardX4,
      10,
      40,
      OrdnanceIcons.AP120mm64x64,
      BasicShellCost * 1.9
    )
  val Round12_7mmAP   =
    OrdnanceDef(
      109,
      "12.7mm AP",
      50 / 2,
      8.5 / 2,
      0.15,
      1.6,
      PlaceHolderBulletModel,
      ExplosionDef.Standard,
      100,
      400,
      OrdnanceIcons.AP12_7mm64x64,
      BasicBulletCost * 1.2
    )
  val Round12_7mmHE   =
    OrdnanceDef(
      110,
      "12.7mm HE",
      75 / 2,
      5 / 2,
      0.15,
      1.6,
      PlaceHolderBulletModel,
      ExplosionDef.Standard,
      100,
      400,
      OrdnanceIcons.HE12_7mm64x64,
      BasicBulletCost
    )
  val Round7_62mmAP   =
    OrdnanceDef(
      111,
      "7.62mm AP",
      30 / 2,
      5 / 2,
      0.10,
      1.6,
      PlaceHolderBulletModel,
      ExplosionDef.Standard,
      100,
      400,
      OrdnanceIcons.AP7_62mm64x64,
      BasicBulletCost * 1.2
    )
  val Round7_62mmHE   =
    OrdnanceDef(
      112,
      "7.62mm HE",
      40 / 2,
      3 / 2,
      0.10,
      1.6,
      PlaceHolderBulletModel,
      ExplosionDef.Standard,
      100,
      400,
      OrdnanceIcons.HE7_62mm64x64,
      BasicBulletCost
    )

  def PlaceHolderModel       = "bullet"
  def PlaceHolderBulletModel = "machinegun-bullet"
  val All45mm                = List(HE45mm, AP45mm)
  val All75mm                = List(HE75mm, AP75mm)
  val All90mm                = List(HE90mm, AP90mm)
  val All120mm               = List(HE120mm, AP120mm)
  val All12_7mm              = List(Round12_7mmAP, Round12_7mmHE)
  val All7_62mm              = List(Round7_62mmAP, Round7_62mmHE)
  val All                    = All45mm ++ All75mm ++ All90mm ++ All120mm ++ All12_7mm ++ All7_62mm
  if All.duplicates.nonEmpty then throw IllegalStateException(s"there is a duplicate id: ${All.duplicates}")
  val ById                   = All.toMapById
