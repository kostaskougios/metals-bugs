package world.model

import scala.language.implicitConversions

import game.AbstractFunSuite
import org.easygame.model.EasyGameModelBuilders.vector3d
import world.model.WorldBuilders.*
import world.model.capabilities.ArmourCapability
import world.model.ordnance.OrdnanceDef
import world.util.CoordsXZCache

class BattleReplayShootingTest extends AbstractFunSuite:
  val Accuracies = List(accuracyPerDistance())
  def time       = ReplayTime(500)

  val moveReplay = MoveReplay()
  val brt        = BattleReplayTargeting(CoordsXZCache(), moveReplay)
  def brs        = BattleReplayShooting(preRecordedRandomNumberGenerator())

  test("shoot moving target should hit target"):
    val attacker               = designInstance(coords = (1, 0, 1), rootPartInstance = partInstance(partDef = machinegunDef())).positionAsPerCoords
    val defender               = designInstance(
      2,
      coords = (1, 0, 9),
      movements = List(movement((1, 0, 6)), movement((1, 0, 7)), movement((1, 0, 8)), movement((1, 0, 9)))
    ).positionAsPerCoords
    val tg                     = troopsGame(map = map3D().fill(0, 0, 10, 10, 0, HexDef.Grass), diMap = designInstancesMap(attacker, defender))
    val defenderAtTimeOfImpact = brt.calcTargetDiAtTimeOfImpact(tg, attacker.worldPositionOfPart(attacker.rootPartInstance), defender, ordnanceDef(speed = 1))
    defenderAtTimeOfImpact.position.x should be(40.8 +- 0.5)
    defenderAtTimeOfImpact.position.z should be(216.0 +- 0.5)

  test("damagePart"):
    brs
      .damagePart(
        time,
        firedOrdnance(shotByAttackCapability = attackCapability(accuracy = Accuracies), ordnanceDef = ordnanceDef(softAttack = 20, hardAttack = 100)),
        designInstance(),
        partInstance(partDef = partDef(armourCapability = ArmourCapability(40, 200)))
      )
      .damage should be(0.5)

  test("120mm AP low damage bug"):
    brs
      .damagePart(
        time,
        firedOrdnance(shotByAttackCapability = attackCapability(accuracy = Accuracies), ordnanceDef = ordnanceDef(hardAttack = 50, softAttack = 5)),
        designInstance(),
        partInstance(partDef = partDef(armourCapability = ArmourCapability(20, 100)))
      )
      .damage should be(0.5)

  test("damagePart is random"):
    BattleReplayShooting(preRecordedRandomNumberGeneratorWith(0.5))
      .damagePart(
        time,
        firedOrdnance(shotByAttackCapability = attackCapability(accuracy = Accuracies), ordnanceDef = ordnanceDef(softAttack = 1)),
        designInstance(),
        partInstance(partDef = partDef(armourCapability = ArmourCapability(100, 200)))
      )
      .damage should be(0.025 * 0.75 +- 0.001)

  test("damagePart takes distance into account"):
    brs
      .damagePart(
        time,
        firedOrdnance(
          shotByAttackCapability = attackCapability(accuracy = List(accuracyPerDistance(damageModifier = 0.5, range = 1))),
          ordnanceDef = ordnanceDef(softAttack = 1),
          position = Coords(1, 0, 0).toWorldXYZ
        ),
        designInstance(),
        partInstance(partDef = partDef(armourCapability = ArmourCapability(100, 200)))
      )
      .damage should be(0.025 * 0.5)

  test("accuracy"):
    val b = BattleReplayShooting(preRecordedRandomNumberGeneratorWith(0, 0, 0)) // a 0.5 roll is 100% accurate shot
    b.accuracy(vector3d(0, 0, 0), vector3d(10, 10, 10), attackCapability(accuracy = List(accuracyPerDistance(0.75, 1, 1))), false) should be(
      vector3d(16.8, 11, 16)
    )

  test("accuracy when moving"):
    val b = BattleReplayShooting(preRecordedRandomNumberGeneratorWith(0, 0, 0)) // a 0.5 roll is 100% accurate shot
    b.accuracy(vector3d(0, 0, 0), vector3d(10, 10, 10), attackCapability(accuracy = List(accuracyPerDistance(0.75, 1, 1))), true) should be(
      vector3d(23.6, 12, 22)
    )

  test("shooting uses ammo"):
    val attackerPi = partInstance(partDef = machinegunDef(), load = load(items = List(itemLoad(OrdnanceDef.HE75mm, count = 100))))
    val attacker   = designInstance(rootPartInstance = attackerPi)
    val tg         = troopsGame() |+ attacker
    val uTg        = brs.shoot(
      tg,
      attackCap(
        attackerDiRef = attacker.toRef,
        attackerPiRef = attackerPi.toRef,
        cap = attackCapability(ordnance = List(OrdnanceDef.HE75mm), accuracy = List(accuracyPerDistance(1, 1, 1)))
      ),
      target()
    )
    uTg.ref(attacker, attackerPi).load.items.map(_.count) should be(List(99))
