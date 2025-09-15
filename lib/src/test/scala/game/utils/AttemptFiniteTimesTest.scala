package game.utils

import game.AbstractFunSuite
import game.utils.AttemptFiniteTimes.attemptFiniteTimes

class AttemptFiniteTimesTest extends AbstractFunSuite:
  test("positive"):
    var attempt = 0
    val r       = attemptFiniteTimes(10):
      attempt += 1
      if attempt < 5 then None else Some(5)
    r should be(Some(5))
    attempt should be(5)

  test("negative"):
    attemptFiniteTimes(10)(None) should be(None)
