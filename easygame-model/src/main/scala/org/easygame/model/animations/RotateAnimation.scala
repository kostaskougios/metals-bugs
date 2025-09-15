// package org.easygame.model.animations

// import org.easygame.maths.MathExt.Pi
// import org.easygame.maths.MathExt.TwoPi
// import org.easygame.model.Vector3d
// import org.easygame.view.ModelIdentifiable
// import org.easygame.view.ModelIdentifiable.Rotation

// class RotateAnimation(
//     val id: String,
//     spatialId: String,
//     startRotation: Vector3d,
//     endRotation: Vector3d,
//     durationInMs: Long,
//     timeProvider: () => Long = () => System.currentTimeMillis()
// ) extends SpatialAnimation:
//   private val startTime = timeProvider()

//   override def onRemoved: Seq[ModelIdentifiable] = Seq(MVRotate(spatialId, endRotation))
//   override def run: Seq[ModelIdentifiable]       = Seq(
//     MVRotate(spatialId, calcRotation)
//   )

//   private def calcRotation =
//     val now = timeProvider()
//     if now > startTime + durationInMs then endRotation
//     else
//       val d    = (now - startTime).toDouble / durationInMs.toDouble
//       val newX = calcD(d, startRotation.x, endRotation.x)
//       val newY = calcD(d, startRotation.y, endRotation.y)
//       val newZ = calcD(d, startRotation.z, endRotation.z)
//       Vector3d(newX, newY, newZ)

//   private def calcD(d: Double, s: Double, e: Double) =
//     val startNorm = normalizeAngle(s)
//     val endNorm   = normalizeAngle(e)
//     val sdelta    = endNorm - startNorm
//     val delta     =
//       if sdelta > Pi then sdelta - TwoPi
//       else if sdelta < -Pi then sdelta + TwoPi
//       else sdelta
//     normalizeAngle(startNorm + d * delta)

//   override def finished: Boolean =
//     val now = timeProvider()
//     now > startTime + durationInMs

//   // Function to normalize an angle to the range [-Pi, Pi]
//   private def normalizeAngle(angle: Double): Double =
//     val sn = angle % TwoPi
//     if sn > Pi then sn - TwoPi
//     else if sn < -Pi then sn + TwoPi
//     else sn

// case class MVRotate(id: String, rotation: Vector3d) extends ModelIdentifiable with Rotation:
//   override def createIfNotInScene = false
