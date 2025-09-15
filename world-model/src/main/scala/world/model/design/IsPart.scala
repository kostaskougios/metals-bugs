package world.model.design

import game.model.IdTree
import org.easygame.model.ColorRGBA
import org.easygame.model.HitBox
import org.easygame.model.Vector3d
import org.easygame.view.Paint
import world.model.Player
import world.model.PositionRotationScale
import world.model.PositionRotationScalePart
import world.model.Types.*
import world.model.capabilities.*

trait IsPart[A <: IsPart[A]] extends IdTree[Int, A] with HasCapabilities:
  this: A =>
  def partDef: PartDef
  def occupyingSlot: String
  def color1Override: Option[ColorRGBA] = None
  def color2Override: Option[ColorRGBA] = None
  def costDeep: CostToBuild             = thisAndChildrenDeep.map(_.partDef.cost.work).sum
  def paint(player: Player): Paint      = partDef.paint(color1Override.getOrElse(player.color1), color2Override.getOrElse(player.color2))

  def firingSlot: Slot = partDef.slot("firing")

  def partThatRotatesWhenFiring(di: A): A =
    partDef match
      case _: GunDef        => di.parentOf(this)
      case _: MachinegunDef => this
      case x                => throw IllegalStateException(s"Not a rotating part for when firing: $x")

  def position: Vector3d
  def rotation: Vector3d
  def scale: Vector3d

  /* moves slightly the position if on map */
  protected def dPosition: Vector3d

  def worldPositionRotationScaleOf(pi: A): PositionRotationScale =
    val traced                           = trace(pi)
    val (worldPos, worldRot, worldScale) = traced
      .sliding(2)
      .foldLeft((position + dPosition, rotation, partDef.scale)):
        case ((pos, rot, scale), List(_))        =>
          // just the root
          (pos, rot, scale)
        case ((pos, rot, scale), List(pip, pic)) => calcPRS(pip, pic, pos, rot, scale)
        case x                                   => throw IllegalStateException(s"Unexpected $x")

    PositionRotationScale(worldPos, worldRot, worldScale)

  private def calcPRS(pip: A, pic: A, pos: Vector3d, rot: Vector3d, scale: Vector3d) =
    val occupiedSlot = pip.partDef.slot(pic.occupyingSlot)
    val facingRot    = pic.partDef.rotationForFacing(occupiedSlot.facing)
    val rotSoFar     = pic.rotation.rotationRotated(facingRot).rotationRotated(occupiedSlot.rotation).rotationRotated(rot)
    val posSoFar     = pos + ((occupiedSlot.position + pic.position) * scale).positionRotated(rot)
    val scaleSoFar   = scale * occupiedSlot.scale * pic.scale
    (posSoFar, rotSoFar, scaleSoFar)

  def worldPositionRotationScaleOfNotDestroyed: List[PositionRotationScalePart[A]] =
    def all(pip: A, pic: A, pos: Vector3d, rot: Vector3d, scale: Vector3d): List[PositionRotationScalePart[A]] =
      val (posSoFar, rotSoFar, scaleSoFar) = calcPRS(pip, pic, pos, rot, scale)
      PositionRotationScalePart(posSoFar, rotSoFar, scaleSoFar, pic) :: pic.children
        .filterNot(_.isDestroyedOnlyThisPart)
        .toList
        .flatMap(c => all(pic, c, posSoFar, rotSoFar, scaleSoFar))

    if isDestroyedOnlyThisPart then Nil
    else
      val pos = dPosition + position
      PositionRotationScalePart(pos, rotation, scale, this) :: children
        .filterNot(_.isDestroyedOnlyThisPart)
        .toList
        .flatMap(c => all(this, c, pos, rotation, scale))

  def isDestroyedOnlyThisPart: Boolean

  def toHitBoxes: List[HitBox[A]] =
    worldPositionRotationScaleOfNotDestroyed.flatMap: prsp =>
      val pi = prsp.part
      pi.partDef.cols.map: col =>
        val centerPosition = prsp.position + col.position.positionRotated(prsp.rotation) * prsp.scale
        HitBox(centerPosition, col.rotation.rotationRotated(prsp.rotation), col.size.get * prsp.scale, pi)
