package game.collections

import scala.collection.immutable.ListMap

extension [A, ID](seq: Seq[A])
  def groupByPreservingOrder(f: A => ID): ListMap[ID, Seq[A]] =
    // Group elements by id using a mutable LinkedHashMap to preserve the order of insertion
    val grouped = scala.collection.mutable.LinkedHashMap[ID, Seq[A]]()

    seq.foreach { item =>
      grouped.updateWith(f(item)) {
        case Some(existing) => Some(existing :+ item)
        case None           => Some(Seq(item))
      }
    }

    // Convert to an immutable ListMap to return
    ListMap.from(grouped)

extension (s: Seq[Int])
  def avg: Int =
    if s.isEmpty then 0 else s.sum / s.size
