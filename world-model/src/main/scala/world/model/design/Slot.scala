package world.model.design

import org.easygame.model.Vector3d

case class Slot(
    nodeName: String,
    slotTypes: List[SlotType],
    facing: SlotFacing,
    position: Vector3d,
    rotation: Vector3d,
    scale: Vector3d,
    deactivateSlots: List[String]
)

object Slot:
  val StartSlotName = "start"
  val StartSlot     = Slot(
    StartSlotName,
    List(SlotType.Chassis, SlotType.Truck, SlotType.Fortification, SlotType.Building, SlotType.TurretBase, SlotType.BuildingBase),
    SlotFacing.None,
    Vector3d.Zero,
    Vector3d.Zero,
    Vector3d.One,
    Nil
  )
  val HitBoxSz      = Vector3d(2, 2, 2)

enum SlotFacing:
  case Left
  case Right
  case None
