package world.model.capabilities

import game.AbstractFunSuite
import world.model.WorldBuilders.*

class AllMoveCapsMustBeAvailableRuleTest extends AbstractFunSuite:
  test("when all ok"):
    val pi = partInstance(
      1,
      children = Seq(
        partInstance(2, partDef = partDef(moveCapability = moveCapability())),
        partInstance(3, partDef = partDef(moveCapability = moveCapability()))
      )
    )
    AllMoveCapsMustBeAvailableRule.moveCapabilitySummary(pi) should be(moveCapability())

  test("when 1 of 2 is destroyed"):
    val pi = partInstance(
      1,
      children = Seq(
        partInstance(2, partDef = partDef(moveCapability = moveCapability())),
        partInstance(3, partDef = partDef(moveCapability = moveCapability()), damage = 1)
      )
    )

    AllMoveCapsMustBeAvailableRule.moveCapabilitySummary(pi) should be(MoveCapability.Empty)

  test("when all destroyed"):
    val pi = partInstance(
      1,
      children = Seq(
        partInstance(2, partDef = partDef(moveCapability = moveCapability()), damage = 1),
        partInstance(3, partDef = partDef(moveCapability = moveCapability()), damage = 1)
      )
    )

    AllMoveCapsMustBeAvailableRule.moveCapabilitySummary(pi) should be(MoveCapability.Empty)

  test("when parent pi destroyed"):
    val pi = partInstance(
      1,
      children = Seq(
        partInstance(2, partDef = partDef(moveCapability = moveCapability())),
        partInstance(3, partDef = partDef(moveCapability = moveCapability()))
      ),
      damage = 1
    )
    AllMoveCapsMustBeAvailableRule.moveCapabilitySummary(pi) should be(MoveCapability.Empty)
