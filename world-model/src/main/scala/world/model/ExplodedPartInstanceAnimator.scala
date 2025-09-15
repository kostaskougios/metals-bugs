package world.model
import org.easygame.maths.MathExt.Pi
import org.easygame.model.Vector3d
import world.model.ExplodedPartInstanceAnimator.DecayRate
import world.model.ExplodedPartInstanceAnimator.Gravity
import world.model.ExplodedPartInstanceAnimator.Strength

case class ExplodedPartInstanceAnimator(startTime: ReplayTime, bulletVelocity: Vector3d, originalPrs: PositionRotationScale) extends PartInstanceAnimator:
  def id                = "exp-pi"
  private val velocity  = bulletVelocity / 2
  private val dRotation = velocity * Vector3d(Pi, Pi, Pi) / 50

  override def animate(time: ReplayTime, di: DesignInstance, pi: PartInstance) =
    val dt = time - startTime
    if dt.time > 5 * 60 then AnimateResults(false, pi.withVisible(false))
    else
      val t           = dt.time / 100d
      // Upward burst modifier (decays quickly)
      val upwardBurst =
        val burstY = math.exp(-DecayRate * t) * Strength // exponential decay
        Vector3d(0, burstY, 0)

      val adjustedVelocity = velocity + upwardBurst
      val displacement     = adjustedVelocity * dt.time + Gravity * (0.5 * t * t)
      val dPos             = originalPrs.position + displacement
      val rot              = originalPrs.rotation + dRotation * dt.time
      AnimateResults(true, pi.withPositionAndRotationDetached(dPos, rot))

object ExplodedPartInstanceAnimator:
  val Gravity   = Vector3d(0, -9.81, 0)
  val Strength  = 1.25
  val DecayRate = 2.0
