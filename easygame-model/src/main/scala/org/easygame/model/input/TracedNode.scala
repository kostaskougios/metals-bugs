package org.easygame.model.input

import org.easygame.model.Vector3d

final case class TracedNode(
    model: AnyRef,
    position: Vector3d,
    mask: Int,
    distance: Double,
    globalPosition: Vector3d,
    meta: Seq[TracedMeta]
):
  lazy val metaMap: Map[String, Any] = meta.map(tm => (tm.name, tm.value)).toMap
  def toStringSummarized: String     = s"TracedNode($model, distance=$distance)"

object TracedNode:
  /* orders TracedNode so that if they are on the same distance then mask 2 (slots) to have presidence over mask 1 */
  given Ordering[TracedNode] = (x, y) => if x.distance == y.distance then y.mask - x.mask else x.distance.compare(y.distance)

case class TracedMeta(name: String, value: Any)
