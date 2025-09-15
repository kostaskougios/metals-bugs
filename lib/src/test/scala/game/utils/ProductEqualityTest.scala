package game.utils

import game.AbstractFunSuite
import game.utils.ProductEquality.*

class ProductEqualityTest extends AbstractFunSuite:
  case class A(id: Int, name: String)

  test("equality positive"):
    partialCompareIfEquals(A(5, "x"), A(5, "x"), Set.empty) should be(true)

  test("equality negative"):
    partialCompareIfEquals(A(4, "x"), A(5, "x"), Set.empty) should be(false)
    partialCompareIfEquals(A(5, "y"), A(5, "x"), Set.empty) should be(false)

  test("partial equality positive"):
    partialCompareIfEquals(A(5, "x"), A(5, "y"), Set("name")) should be(true)

  test("partial equality negative"):
    partialCompareIfEquals(A(5, "x"), A(6, "x"), Set("name")) should be(false)

  test("createListOfValues"):
    createComparableListOfValues(A(5, "x"), Set.empty) should be(List(5, "x"))

  test("createListOfValues with excluded field"):
    createComparableListOfValues(A(5, "x"), Set("name")) should be(List(5))
    createComparableListOfValues(A(5, "x"), Set("id")) should be(List("x"))
