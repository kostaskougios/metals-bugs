package world.model.design

import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.ArmourCapability
import world.model.capabilities.CarryCapability
import world.model.capabilities.CarryCapability.DefaultCargoLogisticsPriority
import world.model.capabilities.LogisticsCapability

final case class CargoDef(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    override val carryCapability: CarryCapability,
    override val logisticsCapability: LogisticsCapability,
    cost: BuildCost,
    techLevel: Int,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = true
) extends PartDef:
  override def slotType           = SlotType.Cargo
  override def designerPanelScale = 1
  override def isWeapon: Boolean  = false
  override def isTrack: Boolean   = false
  override def isStaticBuilding   = false
  override def isBody             = false

object CargoDef:
  val Mk1Cargo = CargoDef(
    9000,
    "MkI Cargo Area",
    "mk1-cargo-area",
    ArmourCapability(10, 10),
    CarryCapability(2000, DefaultCargoLogisticsPriority),
    LogisticsCapability.Default,
    BuildCost(iron = 8, work = 4, money = 20),
    1
  )

  val All = List(Mk1Cargo)
