package world.model.design

import game.model.Id
import game.model.findByRef
import org.easygame.model.HitBox
import org.easygame.model.Vector3d
import world.model.*
import world.model.capabilities.Capability
import world.model.ordnance.OrdnanceDef

final case class Design(id: Int /* unique for player */, name: String, rootPart: Option[Part]) extends Id[Int, Design]:
  def toRef: DesignRef = DesignRef(id)

  def ref(r: PartRef): Part            = refOpt(r).get
  def refOpt(r: PartRef): Option[Part] = rootPart.flatMap(_.thisAndChildrenDeep.findByRef(r))

  def thisAndChildrenDeep: List[Part]       = rootPart.toList.flatMap(_.thisAndChildrenDeep)
  def capabilitiesSummary: List[Capability] = Capability.summarize(thisAndChildrenDeep.flatMap(_.capabilities))

  def partsThatUse(lcRef: LoadConfigRef) = thisAndChildrenDeep.filter(_.loadConfig.exists(_ == lcRef))

  def instantiate(id: Int /* unique for the game */, player: Player, coords: Coords): DesignInstance =
    DesignInstance(id, name, player.toRef, PartInstance(player, rootPart.get), coords)

  def cost: BuildCost         = BuildCost.sum(rootPart.toList.flatMap(_.thisAndChildrenDeep).map(_.partDef.cost))
  def allPartsDeep: Seq[Part] = rootPart.toSeq.flatMap(_.thisAndChildrenDeep)

  def trace(part: Part): List[Part]      = rootPart.map(_.trace(part)).getOrElse(Nil)
  def parentOf(part: Part): Option[Part] = parentsOf(part).lastOption
  def parentsOf(part: Part): List[Part]  = rootPart.map(_.parentsOf(part)).getOrElse(Nil)

  def |+(part: Part): Design             = copy(rootPart = rootPart.map(_.replaceInTree(part)))
  def |++(parts: Iterable[Part]): Design = parts.foldLeft(this): (d, p) =>
    d |+ p
  def |-(part: Part): Design             = copy(rootPart = rootPart.flatMap(_ |- part))

  /** adds a part to a child (the child can be at any depth of the part tree)
    */
  def addOrModifyChildPart(parentPart: Option[Part], child: Part): Design =
    parentPart match
      case Some(part) =>
        val rp = rootPart.get
        copy(rootPart = Some(rp.addOrModifyChildPart(part, child)))
      case None       =>
        copy(rootPart = Some(child))

  def maxPartId: Int = rootPart.map(_.maxId).getOrElse(0)

  def requireOrdnance: List[List[OrdnanceDef]] =
    thisAndChildrenDeep.map(_.attackCapability).map(_.ordnance)

  def hasSupplyOrdersForThese(player: Player): List[ItemLike[?]] =
    val items = thisAndChildrenDeep.flatMap(_.loadConfig).map(player.ref).flatMap(_.itemConfigs.map(_.item))
    items.distinctBy(_.id)

  def hasGatherCapability: Boolean = thisAndChildrenDeep.exists(_.hasGatherCapability)

  def problems(player: Player): List[DesignProblem] =
    val hasSupply             = hasSupplyOrdersForThese(player)
    val missingOrdnanceSupply = requireOrdnance
      .filterNot: ordPair =>
        hasSupply.exists(item => ordPair.exists(_.id == item.id))
      .flatten

    if missingOrdnanceSupply.isEmpty then Nil
    else
      val withCarryCap = thisAndChildrenDeep.filter(_.hasCarryCapability)
      List(
        DesignProblem(
          s"""
             |[bgcolor=red][color=black]Missing a supply request[/color][/bgcolor] for : ${missingOrdnanceSupply.map(_.name).mkString(", ")}.
             |A part with [bgcolor=green][color=black]carry capacity[/color][/bgcolor] (i.e. ${withCarryCap
              .map(_.partDef.name)
              .mkString(", ")}) should be configured to request
             |a supply for these (select the part and press the "[bgcolor=green][color=black]Supply[/color][/bgcolor]" button)""".stripMargin.trim
        )
      )

  def toHitBoxes: List[HitBox[Part]]                    = rootPart.toList.flatMap(_.toHitBoxes)
  def toNonOccupiedSlotHitBoxes: List[HitBox[PartSlot]] =
    thisAndChildrenDeep.flatMap: part =>
      val prs   = rootPart.get.worldPositionRotationScaleOf(part)
      val slots = part.partDef.slots
      part
        .notOccupiedSlots(slots)
        .map: slot =>
          val centerPosition = prs.position + slot.position.positionRotated(prs.rotation) * prs.scale
          HitBox(centerPosition, slot.rotation.rotationRotated(prs.rotation), Slot.HitBoxSz, PartSlot(Some(part), slot))

  def withRotation(rotation: Vector3d): Design = copy(rootPart = rootPart.map(_.withRotation(rotation)))

  def toDeepSummaryString: String =
    s"""
       |Design: $id - $name
       |Parts:
       |  ${rootPart.toList.flatMap(_.thisAndChildrenDeep).map(_.toSummaryString).mkString("\n\t")}
       |""".stripMargin

case class DesignProblem(description: String)
case class PartSlot(part: Option[Part], slot: Slot) extends Id[String, PartSlot]:
  override def id = s"${part.map(_.id).getOrElse(0)}-${slot.nodeName}"

object Design:
  /** Creates a new design for the player
    */
  def newDesign(player: Player): Design =
    val id = player.maxDesignId + 1
    Design(id, s"Design $id", None)

case class DesignRef(id: Int) extends Id[Int, Design]
