package world.model.capabilities

import game.AbstractFunSuite
import world.model.WorldBuilders.*

class CapabilityTest extends AbstractFunSuite:
  test("summarize fuel"):
    Capability.summarize(List(fuelCapability(100), fuelCapability(200))) should be(
      List(fuelCapability(300))
    )

  test("summarize move"):
    Capability.summarize(List(moveCapability(1, 2), moveCapability(3, 4))) should be(
      List(moveCapability(1, 2))
    )
