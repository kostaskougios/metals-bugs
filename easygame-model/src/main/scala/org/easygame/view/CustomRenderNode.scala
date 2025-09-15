package org.easygame.view

import game.collections.FastList.listOf

final case class CustomRenderNode[N](
    id: String,
    override val children: Seq[ModelIdentifiable] = Nil,
    create: () => N = () => ???,
    render: N => Unit
) extends ModelIdentifiable:
  override val props       =
    listOf(CustomRenderExistingProp(render))
  override def createProps = Nil

  override def withChildren(children: Seq[ModelIdentifiable]) = copy(children = children)
