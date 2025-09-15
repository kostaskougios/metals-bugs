package org.easygame.model

import game.model.AnyValue
import game.model.IdTree

final case class Model(
    name: String,
    position: Vector3d,
    rotation: Vector3d,
    scale: Vector3d,
    size: Option[Vector3d],
    children: Seq[Model],
    meta: Map[String, AnyValue[?]]
) extends IdTree[String, Model]:
  override def id                                 = name
  override def withChildren(children: Seq[Model]) = copy(children = children)

  def hasMeta(name: String): Boolean      = meta.contains(name)
  def metaAs[A](name: String): A          = meta(name).value.asInstanceOf[A]
  def metaOpt[A](name: String): Option[A] = meta.get(name).map(_.value.asInstanceOf[A])

object Model:
  val Invalid = Model("invalid-not-loaded?", Vector3d.Zero, Vector3d.Zero, Vector3d.Zero, None, Nil, Map.empty)
