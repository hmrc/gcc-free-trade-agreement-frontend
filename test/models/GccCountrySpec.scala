package models

import org.scalacheck.Arbitrary.arbitrary
import org.scalacheck.Gen
import org.scalatestplus.scalacheck.ScalaCheckPropertyChecks
import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.must.Matchers
import org.scalatest.OptionValues
import play.api.libs.json.{JsError, JsString, Json}

class GccCountrySpec extends AnyFreeSpec with Matchers with ScalaCheckPropertyChecks with OptionValues {

  "GccCountry" - {

    "must deserialise valid values" in {

      val gen = Gen.oneOf(GccCountry.values.toSeq)

      forAll(gen) {
        gccCountry =>

          JsString(gccCountry.toString).validate[GccCountry].asOpt.value mustEqual gccCountry
      }
    }

    "must fail to deserialise invalid values" in {

      val gen = arbitrary[String] suchThat (!GccCountry.values.map(_.toString).contains(_))

      forAll(gen) {
        invalidValue =>

          JsString(invalidValue).validate[GccCountry] mustEqual JsError("error.invalid")
      }
    }

    "must serialise" in {

      val gen = Gen.oneOf(GccCountry.values.toSeq)

      forAll(gen) {
        gccCountry =>

          Json.toJson(gccCountry) mustEqual JsString(gccCountry.toString)
      }
    }
  }
}
