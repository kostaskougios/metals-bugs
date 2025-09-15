package world.model

import scala.language.implicitConversions

import game.AbstractFunSuite
import org.easygame.maths.MathExt.Pi
import org.easygame.model.EasyGameModelBuilders.vector3d
import org.easygame.model.Vector3d
import world.model.WorldBuilders.*

class PartInstanceTest extends AbstractFunSuite:
  test("relativePositionFromRoot"):
    val pd1 = partDef(10, slots = List(slot("s2", position = (2, 0, 0))))
    val pd2 = partDef(11, slots = List(slot("last-slot", position = (1, 0, 0))))
    partInstance(partDef = pd1, occupyingSlot = "s1", children = Seq(partInstance(partDef = pd2, occupyingSlot = "s2", position = (5, 0, 0))))
      .relativePositionFromThisPart(List("s2", "last-slot")) should be(Vector3d(8, 0, 0))

  test("maxOrdnanceOrders set to max=0 removes the ordnance order if no ordnance loaded"):
    partInstance(load = load(items = List(itemLoad(max = 10)))).maxItemOrders(ordnanceDef(), 0).load.items should be(Nil)

  test("unloadOrdnance updates load"):
    partInstance(load = load(items = List(itemLoad(count = 2)))).unloadItem(ordnanceDef(), 1).load.items should be(List(itemLoad(count = 1)))

  test("unloadOrdnance removes load if count=0 and max=0"):
    partInstance(load = load(items = List(itemLoad(count = 1, max = 0)))).unloadItem(ordnanceDef(), 1).load.items should be(Nil)

  private val RootPos = vector3d(5, 5, 5)

  test("worldPositionRotationScaleOf when root"):
    val pi  = partInstance(position = RootPos, rotation = vector3d(1, 0, 1))
    val prs = pi.worldPositionRotationScaleOf(pi)
    prs.position should be(RootPos)
    prs.rotation should be(vector3d(1, 0, 1))

  test("worldPositionRotationScaleOf when not root"):
    val ChildChildPosition     = vector3d(2, 3, 4)
    val childChildPi           = partInstance(3, occupyingSlot = "child-child-slot", position = ChildChildPosition)
    val rot1                   = vector3d(0, Pi / 2, 0)
    val rot2                   = vector3d(0, Pi / 4, 0)
    val ChildPosition          = vector3d(6, 6, 6)
    val ChildChildSlotPosition = vector3d(3, 4, 5)
    val childPi                = partInstance(
      2,
      occupyingSlot = "child-slot",
      position = ChildPosition,
      rotation = rot1,
      children = List(childChildPi),
      partDef = partDef(slots = List(slot("child-child-slot", position = ChildChildSlotPosition, rotation = rot2)))
    )
    val RootScale              = vector3d(2, 3, 2)
    val ChildSlotPosition      = vector3d(1, 2, 3)
    val ChildSlotScale         = vector3d(2, 2, 2)
    val rootPi                 = partInstance(
      1,
      position = RootPos,
      children = List(childPi),
      partDef = partDef(scale = RootScale, slots = List(slot("child-slot", position = ChildSlotPosition, scale = ChildSlotScale)))
    )
    rootPi.worldPositionRotationScaleOf(childPi).position should be(Vector3d(19.0, 29.0, 23.0))
    val cprs                   = rootPi.worldPositionRotationScaleOf(childChildPi)
    cprs.position should be(Vector3d(55.0, 71.0, 3.0000000000000036))
    cprs.rotation should be(rot1 + rot2)
