// package org.easygame.model.animations

// import org.easygame.view.ModelIdentifiable
// import org.easygame.view.ModelIdentifiable.Visibility
// import org.easygame.view.toExistingNodes

// class VisibilityAnimation(val id: String, spatialIdsHierarchies: Seq[Seq[String]], visibilityWhenAnimating: Boolean = true, afterMs: Long = 0)
//     extends SpatialAnimation:

//   private val startTime = System.currentTimeMillis
//   private case class P(spatialId: String, parents: Seq[String])
//   private val ps        = spatialIdsHierarchies.map: h =>
//     P(h.last, h.reverse.tail.reverse)

//   override def finished: Boolean = false

//   override def run: Seq[ModelIdentifiable] =
//     if System.currentTimeMillis > startTime + afterMs then
//       ps.flatMap: p =>
//         p.parents.toExistingNodes(
//           MVVisibility(p.spatialId, visibilityWhenAnimating)
//         )
//     else Nil

//   override def onRemoved: Seq[ModelIdentifiable] =
//     ps.flatMap: p =>
//       p.parents.toExistingNodes(
//         MVVisibility(p.spatialId, !visibilityWhenAnimating)
//       )

// case class MVVisibility(id: String, visible: Boolean) extends ModelIdentifiable with Visibility:
//   override def createIfNotInScene = false
