package org.easygame.view

import org.easygame.model.ColorRGBA
import org.easygame.model.Vector3d

case class ArrayMesh(
    vertices: Seq[Vector3d],
    colors: Seq[ColorRGBA]
) extends Mesh
