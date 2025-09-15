package world.model.design

import org.easygame.maths.MathExt.Pi
import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.*

case class TrackDef(
    id: Int,
    name: String,
    modelName: String,
    override val moveCapability: MoveCapability,
    override val armourCapability: ArmourCapability,
    cost: BuildCost,
    techLevel: Int,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = false
) extends PartDef:
  override def slotType           = SlotType.Track
  override def designerPanelScale = 2
  override def isWeapon: Boolean  = false
  override def isTrack: Boolean   = true
  override def isStaticBuilding   = false
  override def isBody             = false

object TrackDef:
  val Mk1Tracks     = new TrackDef(
    1000,
    "MK I Tracks",
    "mk1-tracks",
    MoveCapability.TrackedMoveCapability,
    ArmourCapability.TracksArmourCapability,
    BuildCost(iron = 10, work = 5, money = 40),
    2
  ):
    override def rotationForFacing(facing: SlotFacing) =
      facing match
        case SlotFacing.Left => Vector3d(0, Pi, 0)
        case _               => Vector3d.Zero
  val MkIWheels     =
    new TrackDef(
      1001,
      "MK I Wheels",
      "mk1-wheels",
      MoveCapability.WheeledMoveCapability,
      ArmourCapability.WheelsArmourCapability,
      BuildCost(coal = 10, work = 3, money = 20),
      1
    ):
      override def rotationForFacing(facing: SlotFacing) =
        facing match
          case SlotFacing.Left => Vector3d(0, Pi, 0)
          case _               => Vector3d.Zero
  val Mk1PlusTracks = new TrackDef(
    1002,
    "MK I+ Tracks",
    "mk1plus-tracks",
    MoveCapability.TrackedMoveCapabilityPlus,
    ArmourCapability.TracksArmourCapabilityPlus,
    BuildCost(iron = 20, work = 10, money = 50),
    3
  ):
    override def rotationForFacing(facing: SlotFacing) =
      facing match
        case SlotFacing.Left => Vector3d(0, Pi, 0)
        case _               => Vector3d.Zero

  val All = Seq(
    Mk1Tracks,
    Mk1PlusTracks,
    MkIWheels
  )
