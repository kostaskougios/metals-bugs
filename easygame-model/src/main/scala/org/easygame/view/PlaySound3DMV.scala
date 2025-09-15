package org.easygame.view

import game.collections.FastList.listOf

final case class PlaySound3DMV(
    id: String,
    stream: Option[String] = None
) extends ModelIdentifiable:
  override def createIfNotInScene                             = false
  override val props                                          = listOf(PlaySoundProp(stream))
  override def createProps                                    = Nil
  override def withChildren(children: Seq[ModelIdentifiable]) = this
