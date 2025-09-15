package org.easygame.model.state

import org.easygame.model.feedback.ReturnProperty
import org.easygame.model.input.Action

case class Update[S](
    state: S,
    actions: Seq[Action[?]],
    frameReturnedProps: List[ReturnProperty],
    delta: Double
):
  def clearActions: Update[S]                                  = copy(actions = Nil)
  def removeActions(toRemove: Seq[Action[?]]): Update[S]       = copy(
    actions = actions.filterNot(toRemove.contains)
  )
  def frameReturnedPropsMap: Map[String, List[ReturnProperty]] = frameReturnedProps.groupBy(_.id)
