package world.model

object HitAnimator extends PartInstanceAnimator:
  def id = "hit"

  override def animate(time: ReplayTime, di: DesignInstance, pi: PartInstance) =
    val finished = time.time - pi.workProgress.lastHitAt.time > 10
    AnimateResults(!finished, if finished then pi.withWorkProgress(pi.workProgress.clearShowAsBeenHit) else pi)
