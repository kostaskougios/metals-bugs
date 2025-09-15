package world.model.capabilities

import world.model.Types.DistanceInHexes

final case class AccuracyPerDistance(
    accuracy: Double,       // 0 to 1, where 1 is 100% chance of hitting target
    damageModifier: Double, // 0 to 1
    range: DistanceInHexes
):
  if accuracy < 0 || accuracy > 1 then throw IllegalArgumentException(s"invalid accuracy of $accuracy")

object AccuracyPerDistance:
  // last AccuracyPerDistance is the out-of-range one
  val Acc45mm   = List(AccuracyPerDistance(0.8, 1, 1), AccuracyPerDistance(0.6, 0.9, 2), AccuracyPerDistance(0.4, 0.8, 3), AccuracyPerDistance(0.3, 0.2, 4))
  val Acc75mm   = List(AccuracyPerDistance(0.6, 1, 1), AccuracyPerDistance(0.6, 0.9, 4), AccuracyPerDistance(0.5, 0.8, 6), AccuracyPerDistance(0.2, 0.2, 8))
  val Acc90mm   = List(AccuracyPerDistance(0.5, 1, 1), AccuracyPerDistance(0.5, 0.9, 4), AccuracyPerDistance(0.5, 0.8, 8), AccuracyPerDistance(0.3, 0.2, 10))
  val Acc120mm  = List(AccuracyPerDistance(0.4, 1, 1), AccuracyPerDistance(0.5, 0.9, 4), AccuracyPerDistance(0.5, 0.8, 10), AccuracyPerDistance(0.3, 0.2, 12))
  val Acc12_7mm = List(AccuracyPerDistance(0.8, 1, 1), AccuracyPerDistance(0.7, 0.9, 2), AccuracyPerDistance(0.5, 0.8, 3), AccuracyPerDistance(0.3, 0.2, 4))
  val Acc7_62mm = List(AccuracyPerDistance(0.8, 1, 1), AccuracyPerDistance(0.7, 0.9, 2))
