package org.easygame.model

import scala.annotation.tailrec

import game.collections.Array2DCache

class HitBoxes[M](all: Iterable[HitBox[M]]):
  // optimized for performance
  private val maxSz    = if all.isEmpty then 1.0 else all.map(_.maxSizeDimension).max
  private val maxSzBy2 = maxSz / 2

  private def c2c(a: Double) = ((a - maxSzBy2) / maxSz).toInt
  private val sectors        =
    val a = Array2DCache.manuallyPopulateAllowingNegativeXY[List[HitBox[M]]](Nil)
    for
      hb <- all
      hbHalfMaxSz = hb.maxSizeDimension / 2
      x <- c2c(hb.centerPosition.x - hbHalfMaxSz) to c2c(hb.centerPosition.x + hbHalfMaxSz)
      z <- c2c(hb.centerPosition.z - hbHalfMaxSz) to c2c(hb.centerPosition.z + hbHalfMaxSz)
    do
      val l = a(x, z)
      a.add(x, z, hb :: l)
    a

  private inline def v2cx(at: Vector3d) = (at.x / maxSz).toInt
  private inline def v2cz(at: Vector3d) = (at.z / maxSz).toInt

  def hits(at: Vector3d): List[HitBox[M]] =
    val hbs = sectors(v2cx(at), v2cz(at))
    hbs.filter(_.isInside(at))

  def firstHit(at: Vector3d, filter: HitBox[M] => Boolean): Option[HitBox[M]] =
    val hbs = sectors(v2cx(at), v2cz(at))
    hbs.find(h => filter(h) && h.isInside(at))

object HitBoxes:
  val MinHitBoxSz = 2.0 // optimizes ray casting by stepping by this value , making sure all hitboxes are minimum this value per axis to avoid missing a hitbox.

  /** casts a ray between from -> to and calls the hitF for each point in the ray (incremented by step). Returns all hits found by hitF in the order they were
    * encountered
    */
  def raycast[M](from: Vector3d, to: Vector3d, step: Double = MinHitBoxSz)(hitF: Vector3d => List[M]): LazyList[M] =
    val (speed, numOfSteps) = from.dSpeed(to, step)

    def calc(at: Vector3d, stepsRemaining: Int): LazyList[M] =
      if stepsRemaining < 0 then LazyList.empty
      else LazyList(hitF(at)*) #::: calc(at + speed, stepsRemaining - 1)
    calc(from, numOfSteps)

  def raycastFirstCollision[M](from: Vector3d, to: Vector3d, step: Double = MinHitBoxSz)(hitF: Vector3d => Option[M]): Option[M] =
    val (speed, numOfSteps) = from.dSpeed(to, step)

    @tailrec
    def calc(at: Vector3d, stepsRemaining: Int): Option[M] =
      if stepsRemaining < 0 then None
      else
        val firstCollision = hitF(at)
        if firstCollision.isEmpty then calc(at + speed, stepsRemaining - 1) else firstCollision

    calc(from, numOfSteps)
