package world.util

import java.util.Objects

import scala.collection.concurrent.TrieMap
import scala.compiletime.uninitialized

import game.utils.LoggerFactory.loggerFor
import world.model.CoordsXZ
import world.model.Map3D

class CoordsXZCache:
  private val m          = TrieMap.empty[(CoordsXZ, Int), Set[CoordsXZ]]
  private val mmm        = TrieMap.empty[(CoordsXZ, Int, Int), Set[CoordsXZ]]
  private var map: Map3D = uninitialized
  private val logger     = loggerFor(this)

  def nearbyXZ(start: CoordsXZ, maxDistance: Int, map: Map3D): Set[CoordsXZ] =
    if map.ne(this.map) then
      logger.info(
        s"map changed from ${if this.map == null then null else Objects.toIdentityString(this.map)} to ${Objects.toIdentityString(map)}, clearing cache. this=$this"
      )
      this.map = map
      clear()
    else if m.size > 40000 then clear()
    m.getOrElseUpdate((start, maxDistance), start.nearbyXZ(maxDistance, map))

  def nearbyXZ(start: CoordsXZ, minDistance: Int, maxDistance: Int, map: Map3D): Set[CoordsXZ] =
    mmm.getOrElseUpdate((start, minDistance, maxDistance), nearbyXZ(start, maxDistance, map) -- nearbyXZ(start, minDistance, map))

  private def clear(): Unit =
    m.clear()
    mmm.clear()
