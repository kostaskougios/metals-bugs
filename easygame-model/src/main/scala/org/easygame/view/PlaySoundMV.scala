package org.easygame.view

import game.collections.FastList.listOf

final case class PlaySoundMV(
    id: String,
    stream: Option[String] = None,
    override val createIfNotInScene: Boolean = false,
    override val leaveInSceneAfterRemoval: Boolean = false
) extends ModelIdentifiable:
  override val props                                          = listOf(PlaySoundProp(stream))
  override def createProps                                    = Nil
  override def withChildren(children: Seq[ModelIdentifiable]) = this
