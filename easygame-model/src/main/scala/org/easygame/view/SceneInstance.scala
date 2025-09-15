package org.easygame.view

import org.easygame.model.feedback.ReturnProperties

/** pre-loaded 2d Control scene instantiation. Root node of the scene must be a Control
  */
final case class SceneInstance(
    id: String,
    sceneName: String,
    props: List[MiProp] = Nil,
    createProps: List[MiProp] = Nil,
    override val children: Seq[ModelIdentifiable] = Nil,
    override val createIfNotInScene: Boolean = true,
    override val leaveInSceneAfterRemoval: Boolean = false,
    override val warnIfNodeNotFound: Boolean = true,
    override val userData: Any = null,
    override val returnProperties: List[ReturnProperties] = Nil,
    usePool: Boolean = false
) extends ModelIdentifiable:
  override def withChildren(children: Seq[ModelIdentifiable]): SceneInstance = copy(children = children)
