package game.collections

import scala.jdk.CollectionConverters.*

object KotlinToScala:
  def listToSeq[A](l: java.util.List[A]): List[A] = l.asScala.toList
