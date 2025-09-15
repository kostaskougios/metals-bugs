package org.easygame.model

import game.model.AnyValue
import org.easygame.model.feedback.ReturnProperties
import org.easygame.view.*
import org.easygame.view.ui.*

object EasyGameModelBuilders:
  def normalCamera(
      name: String = "cam-name",
      width: Int = 1024,
      height: Int = 768,
      frustumPerspective: FrustumPerspective = frustumPerspective(),
      location: Vector3d = vector3d(),
      lookAt: LookAt = lookAt()
  ) = NormalCamera(
    name,
    width,
    height,
    frustumPerspective,
    location,
    lookAt
  )

  def frustumPerspective(
      fovY: Float = 1,
      aspect: Float = 2,
      near: Float = 3,
      far: Float = 4
  ) = FrustumPerspective(
    fovY,
    aspect,
    near,
    far
  )

  def vector3d(x: Double = 1, y: Double = 2, z: Double = 3)                    = Vector3d(x, y, z)
  def lookAt(pos: Vector3d = vector3d(), worldUpVector: Vector3d = vector3d()) = LookAt(pos, worldUpVector)

  def colorRGBA(r: Float = 1, g: Float = 1, b: Float = 1, a: Float = 1) = ColorRGBA(r, g, b, a)

  def sceneInstance(
      id: String = "scene-instance-test-id",
      sceneName: String = "test-scene-name",
      props: List[MiProp] = Nil,
      createProps: List[MiProp] = Nil,
      children: Seq[ModelIdentifiable] = Nil,
      createIfNotInScene: Boolean = true,
      leaveInSceneAfterRemoval: Boolean = false,
      warnIfNodeNotFound: Boolean = true,
      userData: Any = null,
      returnProperties: List[ReturnProperties] = Nil,
      usePool: Boolean = false
  ) = SceneInstance(
    id,
    sceneName,
    props,
    createProps,
    children: Seq[ModelIdentifiable],
    createIfNotInScene,
    leaveInSceneAfterRemoval,
    warnIfNodeNotFound,
    userData,
    returnProperties,
    usePool
  )

  def gmv(
      id: String = "gmv-1",
      mesh: Mesh = quad(),
      props: List[MiProp] = Nil,
      createProps: List[MiProp] = Nil
  ) = GMV(
    id,
    mesh,
    props,
    createProps
  )

  def quad(width: Float = 1f, height: Float = 2f) = Quad(width, height)

  def material(
      color: ColorRGBA = ColorRGBA.White
  ) = Material(
    color
  )

  def existingNode(
      id: String = "existing-node",
      props: List[MiProp] = Nil,
      createProps: List[MiProp] = Nil,
      children: Seq[ModelIdentifiable] = Nil,
      warnIfNodeNotFound: Boolean = false
  ) =
    ExistingNode(id, props, createProps, children, warnIfNodeNotFound)

  def colorPicker(id: String = "color-picker-id", color: ColorRGBA = ColorRGBA.Black, disabled: Boolean = false) = ColorPicker(id, color, disabled)

  def model(
      name: String = "test-model",
      position: Vector3d = Vector3d.Zero,
      rotation: Vector3d = Vector3d.Zero,
      scale: Vector3d = Vector3d.One,
      size: Option[Vector3d] = Some(Vector3d.One),
      children: Seq[Model] = Nil,
      meta: Map[String, AnyValue[?]] = Map.empty
  ) = Model(
    name,
    position,
    rotation,
    scale,
    size,
    children,
    meta
  )
  def hitBox[M](
      position: Vector3d = Vector3d.Zero,
      rotation: Vector3d = Vector3d.Zero,
      size: Vector3d = Vector3d.One, // relative to position
      model: M = "model"
  ) = HitBox(
    position,
    rotation,
    size,
    model
  )

  def textureDef(
      resource: String = "texture-resource"
  ) = TextureDef(
    resource: String
  )
