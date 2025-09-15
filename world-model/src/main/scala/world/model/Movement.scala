package world.model

case class Movement(
    to: Coords,
    cost: Double /* cost to come up to here, between 0 and 1, additive over previous movements */
):
  def withCost(cost: Double): Movement   = copy(cost = cost)
  def addToCost(dCost: Double): Movement = copy(cost = cost + dCost)

  def toSummaryString: String = s"${to.toSummaryString} cost:$cost"
