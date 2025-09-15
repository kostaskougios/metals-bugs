package org.easygame.view

/** Geometry model-view
  */
final case class GMV(
    id: String,
    mesh: Mesh,
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val children: Seq[ModelIdentifiable] = Nil,
    override val userData: Any = null
) extends ModelIdentifiable:
  // override val props = PositionProp(position) :: RotationProp(rotation) :: ScaleProp(scale) :: MaterialProp(material) :: Nil
  override def withChildren(children: Seq[ModelIdentifiable]) = copy(children = children)
  def template(
      id: String = null,
      createProps: List[MiProp] = null,
      props: List[MiProp] = null,
      children: Seq[ModelIdentifiable] = null
  ): GMV = copy(
    id = if id != null then id else this.id,
    createProps = if createProps != null then createProps ::: this.createProps else this.createProps,
    props = if props != null then props ::: this.props else this.props,
    children = if children != null then this.children ++ children else this.children
  )
