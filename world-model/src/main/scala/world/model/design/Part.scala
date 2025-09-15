package world.model.design

import game.model.Id
import org.easygame.model.ColorRGBA
import org.easygame.model.Vector3d
import world.model.LoadConfigRef
import world.model.capabilities.*

final case class Part(
    id: Int, /* unique within a Design */
    occupyingSlot: String,
    partDef: PartDef,
    rotation: Vector3d = Vector3d.Zero,
    loadConfig: Option[LoadConfigRef] = None,
    override val color1Override: Option[ColorRGBA] = None,
    override val color2Override: Option[ColorRGBA] = None,
    children: Seq[Part] = Nil
) extends IsPart[Part]:

  override def scale = if occupyingSlot == Slot.StartSlotName then partDef.scale * partDef.designerScale else partDef.scale

  def toRef: PartRef = PartRef(id)

  override def armourCapability: ArmourCapability               = partDef.armourCapability
  override def attackCapability: AttackCapability               = partDef.attackCapability
  override def carryCapability: CarryCapability                 = partDef.carryCapability
  override def engineeringCapability: EngineeringCapability     = partDef.engineeringCapability
  override def fuelLoadCapability: FuelLoadCapability           = partDef.fuelLoadCapability
  override def logisticsCapability: LogisticsCapability         = partDef.logisticsCapability
  override def moveCapability: MoveCapability                   = partDef.moveCapability
  override def gatherCapability: GatherCapability               = partDef.gatherCapability
  override def economyCapability: EconomyCapability             = partDef.economyCapability
  override def manufacturingCapability: ManufacturingCapability = partDef.manufacturingCapability

  override def withChildren(children: Seq[Part]): Part = copy(children = children)

  def withLoadConfig(lcOpt: Option[LoadConfigRef]): Part = copy(loadConfig = lcOpt)
  def removeLoadConfig: Part                             = withLoadConfig(None)

  def addOrModifyChildPart(part: Part, child: Part): Part =
    val newChildren =
      if id == part.id then children.filterNot(_.occupyingSlot == child.occupyingSlot) :+ child
      else children.map(_.addOrModifyChildPart(part, child))
    copy(children = newChildren)

  def toSummaryString: String = s"PartInstance($id,${partDef.toSummaryString})"

  override def position: Vector3d = Vector3d.Zero

  def withRotation(rotation: Vector3d): Part = copy(rotation = rotation)

  override def isDestroyedOnlyThisPart = false

  def notOccupiedSlots(slots: List[Slot]): List[Slot] =
    val alreadyUsed = children.map(_.occupyingSlot).toSet
    val deactivated = slots.filter(s => alreadyUsed(s.nodeName)).flatMap(_.deactivateSlots).toSet
    slots
      .filterNot(s => alreadyUsed(s.nodeName) || deactivated(s.nodeName))
      .filter(_.slotTypes.exists(_.canAttachPart))

  override protected def dPosition = Vector3d.Zero

case class PartRef(id: Int) extends Id[Int, Part]
