package org.easygame.view

case class RootNode(override val children: Seq[ModelIdentifiable]) extends ModelIdentifiable:
  override def id                                                                = "/root"
  override def props                                                             = Nil
  override def createProps                                                       = Nil
  override def createIfNotInScene                                                = false
  override def withChildren(children: Seq[ModelIdentifiable]): ModelIdentifiable = copy(children = children)
