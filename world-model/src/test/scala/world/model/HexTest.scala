package world.model

import game.AbstractFunSuite
import org.easygame.model.HitBoxes
import world.model.WorldBuilders.*

class HexTest extends AbstractFunSuite:
  test("hitboxes"):
    val c  = coords(5, 10, 15)
    val hb = hex(c).toHitBoxes
    hb.filter(_.isInside(c.toWorldXYZ)) should be(hb)

  test("hitboxes x adj"):
    val c  = coords(5, 10, 15)
    val hb = hex(c).toHitBoxes
    val dx = (c.toWorldXYZ - c.withX(6).toWorldXYZ) / 3
    hb.filter(_.isInside(c.toWorldXYZ + dx)) should be(hb)
    hb.filter(_.isInside(c.toWorldXYZ - dx)) should be(hb)

  test("hitboxes y adj"):
    val c  = coords(5, 10, 15)
    val hb = hex(c).toHitBoxes
    val dy = (c.toWorldXYZ - c.withY(11).toWorldXYZ) / 3
    hb.filter(_.isInside(c.toWorldXYZ + dy)) should be(hb)
    hb.filter(_.isInside(c.toWorldXYZ - dy)) should be(hb)

  test("hitboxes z adj"):
    val c  = coords(5, 10, 15)
    val hb = hex(c).toHitBoxes
    val dz = (c.toWorldXYZ - c.withZ(16).toWorldXYZ) / 3
    hb.filter(_.isInside(c.toWorldXYZ + dz)) should be(hb)
    hb.filter(_.isInside(c.toWorldXYZ - dz)) should be(hb)

  test("crossing hitboxes on X"):
    val c        = coords(5, 10, 15)
    val h        = hex(c)
    val hb       = h.toHitBoxes
    val firstHit = HitBoxes.raycastFirstCollision(c.withX(4).toWorldXYZ, c.withX(6).toWorldXYZ): at =>
      hb.find(_.isInside(at)).map(_.model)
    firstHit should be(Some(h))

  test("crossing hitboxes on Z"):
    val c        = coords(5, 10, 15)
    val h        = hex(c)
    val hb       = h.toHitBoxes
    val firstHit = HitBoxes.raycastFirstCollision(c.withZ(14).toWorldXYZ, c.withX(6).withZ(16).toWorldXYZ): at =>
      hb.find(_.isInside(at)).map(_.model)
    firstHit should be(Some(h))
