package org.easygame.view

final case class EmptyNode3D(
    id: String,
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val children: Seq[ModelIdentifiable] = Nil,
    override val leaveInSceneAfterRemoval: Boolean = false
) extends ModelIdentifiable:
  override def withChildren(children: Seq[ModelIdentifiable]) = copy(children = children)

  def template(
      id: String = null,
      createProps: List[MiProp] = null,
      props: List[MiProp] = null,
      children: Seq[ModelIdentifiable] = null
  ): EmptyNode3D = copy(
    id = if id != null then id else this.id,
    createProps = if createProps != null then createProps ::: this.createProps else this.createProps,
    props = if props != null then props ::: this.props else this.props,
    children = if children != null then this.children ++ children else this.children
  )
