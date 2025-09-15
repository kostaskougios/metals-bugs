package world.model.capabilities

import world.model.PartInstance

object AllMoveCapsMustBeAvailableRule extends MoveRule:
  override def moveCapabilitySummary(pi: PartInstance): MoveCapability =
    val partsWithMC = pi.thisAndChildrenDeep.filter(_.moveCapability.nonEmpty)
    if partsWithMC.exists(_.isDestroyedOnlyThisPart) then MoveCapability.Empty
    else
      val partsWithMC = pi.notDestroyedPartsIncludingThisIfNotDestroyed.filter(_.moveCapability.nonEmpty)
      MoveCapability.summarize(partsWithMC.map(_.activeMoveCapability).toList)
