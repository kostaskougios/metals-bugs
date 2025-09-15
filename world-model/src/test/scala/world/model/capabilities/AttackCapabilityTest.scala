package world.model.capabilities

import game.AbstractFunSuite
import world.model.WorldBuilders.accuracyPerDistance
import world.model.WorldBuilders.attackCapability

class AttackCapabilityTest extends AbstractFunSuite:
  val apd1 = accuracyPerDistance(1, 1, 5)
  val apd2 = accuracyPerDistance(0.5, 0.5, 10)
  val apd3 = accuracyPerDistance(0.1, 0.1, 15)
  val cap1 = attackCapability(accuracy = List(apd1, apd2, apd3))
  test("accuracyAt"):
    cap1.accuracyAt(0) should be(apd1)
    cap1.accuracyAt(5) should be(apd1)
    cap1.accuracyAt(6) should be(apd2)
    cap1.accuracyAt(10) should be(apd2)
    cap1.accuracyAt(11) should be(apd3)
    cap1.accuracyAt(15) should be(apd3)
    cap1.accuracyAt(16) should be(apd3)
  test("maxDistance"):
    cap1.maxDistance should be(15)
