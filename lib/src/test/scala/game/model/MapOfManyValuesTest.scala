package game.model

import game.AbstractFunSuite
import game.collections.MapOfManyValues

import MapOfManyValues.*

class MapOfManyValuesTest                                 extends AbstractFunSuite:
  test("+"):
    (game.collections.MapOfManyValues.empty[String, TV] + ("key1" -> TV())).apply("key1") should be(List(TV()))

  test("+ multi values"):
    (game.collections.MapOfManyValues.empty[String, TV] + ("key1" -> TV()) + ("key1" -> TV(2))).apply("key1") should be(List(TV(2), TV()))

  test("|+"):
    (game.collections.MapOfManyValues.empty[String, TV] |+ TV()).apply("one") should be(List(TV()))

  test("|+ multi values"):
    (game.collections.MapOfManyValues.empty[String, TV] |+ TV() |+ TV(2)).apply("one") should be(List(TV(2), TV()))

  test("|-"):
    (game.collections.MapOfManyValues.empty[String, TV] |+ TV() |- TV()).apply("one") should be(Nil)

  test("|- doesn't retain the key in the map"):
    (game.collections.MapOfManyValues.empty[String, TV] |+ TV() |- TV()).toMap should be(Map.empty)

  test("|- multi values"):
    (game.collections.MapOfManyValues.empty[String, TV] |+ TV() |+ TV(2) |- TV()).apply("one") should be(List(TV(2)))
private case class TV(id: Int = 1, value: String = "one") extends Id[Int, TV]
private given Key[String, TV] with
  def key(t: TV) = t.value
