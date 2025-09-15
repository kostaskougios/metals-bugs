package world.model.capabilities

import world.model.PartInstance

trait MoveRule:
  def moveCapabilitySummary(pi: PartInstance): MoveCapability

case class RuleError(error: String)
