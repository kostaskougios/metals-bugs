package world.model
import game.model.Id

trait Animator[A]

case class AnimateResults[A](continue: Boolean /* true to continue animating, false to remove animation */, result: A)

trait PartInstanceAnimator extends Animator[PartInstance] with Id[String, PartInstanceAnimator]:
  def animate(time: ReplayTime, di: DesignInstance, pi: PartInstance): AnimateResults[PartInstance]
