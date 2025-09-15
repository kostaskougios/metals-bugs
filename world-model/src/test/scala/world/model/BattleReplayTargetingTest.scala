package world.model
import scala.language.implicitConversions

import game.AbstractFunSuite
import org.easygame.model.EasyGameModelBuilders.*
import org.easygame.model.Vector3d
import world.model.CommonExamples.Player1
import world.model.CommonExamples.Player1Ref
import world.model.CommonExamples.Player2
import world.model.CommonExamples.Player2Ref
import world.model.WorldBuilders.*
import world.model.design.SlotType.FiringNodeName
import world.util.CoordsXZCache

class BattleReplayTargetingTest extends AbstractFunSuite:
  def brt = BattleReplayTargeting(CoordsXZCache(), MoveReplay())
  test("findTarget"):
    val attackerDi =
      designInstance(player = Player1Ref, rootPartInstance = partInstance(partDef = machinegunDef(slots = List(slot(FiringNodeName)))), coords = (1, 1, 1))
    val targetDi   = designInstance(2, player = Player2Ref, coords = (1, 1, 2))
    val tg         = troopsGame(players = Seq(Player1, Player2), diMap = designInstancesMap(attackerDi, targetDi))
    val target     =
      brt.findTarget(
        tg,
        ReplayCache(tg),
        attackerDi,
        attackerDi.rootPartInstance,
        attackCap(player = Player1, attackerDiRef = attackerDi.toRef, attackerPiRef = attackerDi.rootPartInstance.toRef, nearByXZ = Set((1, 2)))
      )
    target.map(_.diRef) should be(Some(targetDi.toRef))

  test("findTarget no friendly fire"):
    val attackerDi =
      designInstance(1, player = Player1Ref, rootPartInstance = partInstance(partDef = partDef(slots = List(slot(FiringNodeName)))), coords = (1, 1, 1))
    val targetDi   = designInstance(2, player = Player1Ref, coords = (1, 1, 2))
    val tg         = troopsGame(players = Seq(Player1, Player2), diMap = designInstancesMap(attackerDi, targetDi))
    val target     =
      brt.findTarget(tg, ReplayCache(tg), attackerDi, attackerDi.rootPartInstance, attackCap(nearByXZ = Set((1, 2))))
    target should be(None)

  test("findTarget not behind hex"):
    val attackerDi    =
      designInstance(
        player = Player1Ref,
        rootPartInstance = partInstance(partDef = machinegunDef(slots = List(slot(FiringNodeName)))),
        coords = (1, 1, 1)
      ).positionAsPerCoords
    val targetDi      = designInstance(2, player = Player2Ref, coords = (3, 1, 1)).positionAsPerCoords
    val blockingHexes = for
      y <- 0 to 2
      z <- 0 to 2
    yield hex((2, y, z))
    val tg            = troopsGame(
      players = Seq(Player1, Player2),
      map = map3D(10, 10, blockingHexes*),
      diMap = designInstancesMap(attackerDi, targetDi)
    )
    val target        = brt.findTarget(
      tg,
      ReplayCache(tg),
      attackerDi,
      attackerDi.rootPartInstance,
      attackCap(player = Player1, attackerDiRef = attackerDi.toRef, attackerPiRef = attackerDi.rootPartInstance.toRef, nearByXZ = Set((3, 1)))
    )
    target should be(None)

  test("AttackOrder.Closest returns them in the order provided (they should be already sorted by closest)"):
    brt
      .sortTargetsAsPerAttackOrders(
        designInstance().withPosition(vector3d(1, 1, 1)),
        partInstance(orders = orders(attackOrder = AttackOrder.Closest)),
        Iterator(
          target(designInstance(11), targetPiPosAfterMoving = vector3d(0.5, 0.5, 0.5)),
          target(designInstance(10), targetPiPosAfterMoving = vector3d(0, 0, 0))
        )
      )
      .next()
      .diRef
      .id should be(11)

  test("AttackOrder.MostDangerous"):
    val attackPi = partInstance(
      orders = orders(attackOrder = AttackOrder.MostDangerous),
      partDef = partDef(armourCapability = armourCapability())
    )
    brt
      .sortTargetsAsPerAttackOrders(
        designInstance(rootPartInstance = attackPi).withPosition(vector3d(1, 1, 1)),
        attackPi,
        Iterator(
          target(
            designInstance(10),
            partInstance(partDef = partDef(attackCapability = attackCapability(ordnance = List(ordnanceDef())))),
            targetPiPosAfterMoving = vector3d(0, 0, 0)
          ),
          target(designInstance(11), partInstance(), targetPiPosAfterMoving = vector3d(0.5, 0.5, 0.5))
        )
      )
      .next()
      .diRef
      .id should be(10)

  test("AttackOrder.EasiestToDestroy"):
    val targetCaps = armourCapability()
    brt
      .sortTargetsAsPerAttackOrders(
        designInstance().withPosition(vector3d(1, 1, 1)),
        partInstance(
          orders = orders(attackOrder = AttackOrder.EasiestToDestroy),
          partDef = partDef(attackCapability = attackCapability(ordnance = List(ordnanceDef())))
        ),
        Iterator(
          target(designInstance(10), partInstance(damage = 0.9, partDef = partDef(armourCapability = targetCaps)), targetPiPosAfterMoving = vector3d(0, 0, 0)),
          target(
            designInstance(11),
            partInstance(damage = 0.1, partDef = partDef(armourCapability = targetCaps)),
            targetPiPosAfterMoving = vector3d(0.5, 0.5, 0.5)
          )
        )
      )
      .next()
      .diRef
      .id should be(10)

  test("AttackPart.Body"):
    brt
      .sortTargetsAsPerAttackOrders(
        designInstance().withPosition(vector3d(1, 1, 1)),
        partInstance(orders = orders(attackPart = AttackPart.Body)),
        Iterator(
          target(designInstance(10), partInstance(partDef = partDef(isBody = true)), targetPiPosAfterMoving = vector3d(0, 0, 0)),
          target(designInstance(11), partInstance(partDef = partDef(isBody = false)), targetPiPosAfterMoving = vector3d(0.5, 0.5, 0.5))
        )
      )
      .next()
      .diRef
      .id should be(10)

  test("AttackPart.Tracks"):
    brt
      .sortTargetsAsPerAttackOrders(
        designInstance().withPosition(vector3d(1, 1, 1)),
        partInstance(orders = orders(attackPart = AttackPart.Tracks)),
        Iterator(
          target(designInstance(10), partInstance(partDef = partDef(isTrack = true)), targetPiPosAfterMoving = vector3d(0, 0, 0)),
          target(designInstance(11), partInstance(partDef = partDef(isTrack = false)), targetPiPosAfterMoving = vector3d(0.5, 0.5, 0.5))
        )
      )
      .next()
      .diRef
      .id should be(10)

  test("AttackPart.Weapons"):
    brt
      .sortTargetsAsPerAttackOrders(
        designInstance().withPosition(vector3d(1, 1, 1)),
        partInstance(orders = orders(attackPart = AttackPart.Weapons)),
        Iterator(
          target(designInstance(10), partInstance(partDef = partDef(isWeapon = true)), targetPiPosAfterMoving = vector3d(0, 0, 0)),
          target(designInstance(11), partInstance(partDef = partDef(isWeapon = false)), targetPiPosAfterMoving = vector3d(0.5, 0.5, 0.5))
        )
      )
      .next()
      .diRef
      .id should be(10)
