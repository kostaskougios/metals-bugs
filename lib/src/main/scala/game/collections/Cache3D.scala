package game.collections

import scala.collection.immutable.IntMap
import scala.reflect.ClassTag

/** quick cache thet uses a lot of memory to quickly fetch a cached item based on x,y,z. y coord fast caching is limited to maxFastY and a dy is used to get the
  * cached item from an array a(y+dy) if possible, otherwise an IntMap is used to cache it.
  */
trait Cache3D[A]:
  def apply(x: Int, y: Int, z: Int): A

object Cache3D:
  def apply[A: ClassTag](maxX: Int, maxZ: Int, maxFastY: Int, dy: Int)(factory: (x: Int, y: Int, z: Int) => A): Cache3D[A] =
    val a = new Array[Array[AMap[A]]](maxX) // X-Z-Y array
    for x <- 0 until maxX do
      val az = new Array[AMap[A]](maxZ)
      a(x) = az
      for z <- 0 until maxZ do az(z) = AMap(new Array[A](maxFastY))
    (x: Int, y: Int, z: Int) =>
      val actualY = y + dy
      val axz     = a(x)(z)
      if actualY >= 0 && actualY < maxFastY then
        // we can use the fast array
        val v0 = axz.array(actualY)
        if v0 == null then
          val v = factory(x, y, z)
          axz.array(actualY) = v
          v
        else v0
      else
        // we have to use the IntMap
        axz.map.get(actualY) match
          case None    =>
            val v = factory(x, y, z)
            a(x)(z) = axz.copy(map = axz.map + (actualY -> v))
            v
          case Some(v) => v

private case class AMap[A](array: Array[A], map: IntMap[A] = IntMap.empty)
