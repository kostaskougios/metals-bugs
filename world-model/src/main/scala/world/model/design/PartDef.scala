package world.model.design

import java.util.concurrent.atomic.AtomicBoolean

import scala.annotation.unused

import game.model.Id
import game.model.throwExceptionIfDuplicatesExist
import org.easygame.model.ColorRGBA
import org.easygame.model.Model
import org.easygame.model.Vector3d
import org.easygame.view.MultiPaint
import org.easygame.view.Paint
import world.model.BuildCost
import world.model.Player
import world.model.TroopsHitBoxes.toHitBoxModels
import world.model.capabilities.*

trait PartDef extends Id[Int, PartDef] with HasCapabilities:
  def id: Int // unique across all
  def name: String
  def modelName: String
  def slotType: SlotType
  def cost: BuildCost
  def techLevel: Int
  def scale: Vector3d
  def designerScale: Double                              = 1
  def designerPanelScale: Double
  def designerPanelRotation: Vector3d                    = Vector3d.Zero
  def mapDPosition: Vector3d                             = Vector3d.Zero // adjusts the position of this part only when rendered on the map
  def moveRule: MoveRule                                 = AllMoveCapsMustBeAvailableRule
  def paint(player: Player): Paint                       = paint(player.color1, player.color2)
  def paint(color1: ColorRGBA, color2: ColorRGBA): Paint = MultiPaint(
    Map(
      "paint1" -> color1,
      "paint2" -> color2
    )
  )

  def rotationForFacing(@unused facing: SlotFacing): Vector3d = Vector3d.Zero
  def canBePainted: Boolean
  def renderContinuousOnMap: Boolean                          = false
  def isStaticBuilding: Boolean

  // these are set when models are loaded from ModelRegistry
  var model: Model      = Model.Invalid
  var slots: List[Slot] = Nil

  def isWeapon: Boolean
  def isTrack: Boolean
  def isBody: Boolean

  lazy val cols: List[Model]               = toHitBoxModels(model)
  def findSlot(name: String): Option[Slot] = slots.find(_.nodeName == name)
  def slot(name: String): Slot             = findSlot(name) match
    case Some(s) => s
    case None    => throw IllegalArgumentException(s"No slot '$name' in part $this. Available slots: $slots")
  def toSummaryString: String              = s"PartDef($id,$name)"

trait EngineeringPartDef extends PartDef:
  def buildRayModel: String

object PartDef:
  val MutableVarsReady = AtomicBoolean(false)

  val All =
    TrackDef.All ++ ChassisDef.All ++ FuelDef.All ++ TurretDef.All ++ MachinegunDef.All ++ GunDef.All ++ CraneDef.All ++
      FortificationsDef.All ++ TruckDef.All ++ CargoDef.All ++ TurretBaseDef.All ++ BuildingDef.All ++ ArmourPlate.All ++ DrillDef.All

  val ById = All
    .groupBy(_.id)
    .map: (id, defs) =>
      if defs.size > 1 then throw new IllegalStateException(s"PartDefs with same id found: $defs")
      (id, defs.head)
  All.throwExceptionIfDuplicatesExist()

@main
def partDefList(): Unit =
  println(
    layoutz
      .table(
        Seq("id", "name", "model", "slot type"),
        PartDef.All
          .sortBy(_.id)
          .map: p =>
            Seq(p.id.toString, p.name, p.modelName, p.slotType.toString)
      )
      .render
  )
