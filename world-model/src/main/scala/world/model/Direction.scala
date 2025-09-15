package world.model

import org.easygame.maths.MathExt.Pi
import org.easygame.model.Vector3d

enum Direction:
  case NE
  case NW
  case E
  case W
  case SE
  case SW

  def rotationFor: Double               = this match
    case Direction.E  => Pi / 2
    case Direction.SE => Pi / 2 + 1
    case Direction.SW => -Pi / 2 - 1
    case Direction.W  => -Pi / 2
    case Direction.NW => -0.55
    case Direction.NE => 0.55
  def rotationVectorForFacing: Vector3d = Vector3d(0, rotationFor, 0)
