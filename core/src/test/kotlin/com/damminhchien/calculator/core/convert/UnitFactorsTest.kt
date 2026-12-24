package com.damminhchien.calculator.core.convert

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UnitFactorsTest {
    /** Sai số tương đối. */
    private fun check(value: Double, from: MeasureUnit, to: MeasureUnit, expected: Double) =
        assertEquals(expected, from.convert(value, to), maxOf(kotlin.math.abs(expected), 1.0) * 1e-9)

    @Test
    fun kilometerToMeter() = check(1.0, MeasureUnit.KILOMETER, MeasureUnit.METER, 1000.0)

    @Test
    fun meterToDecimeter() = check(1.0, MeasureUnit.METER, MeasureUnit.DECIMETER, 10.0)

    @Test
    fun meterToCentimeter() = check(1.0, MeasureUnit.METER, MeasureUnit.CENTIMETER, 100.0)

    @Test
    fun meterToMillimeter() = check(1.0, MeasureUnit.METER, MeasureUnit.MILLIMETER, 1000.0)

    @Test
    fun millimeterToMicrometer() = check(1.0, MeasureUnit.MILLIMETER, MeasureUnit.MICROMETER, 1000.0)

    @Test
    fun micrometerToNanometer() = check(1.0, MeasureUnit.MICROMETER, MeasureUnit.NANOMETER, 1000.0)

    @Test
    fun inchToCentimeter() = check(1.0, MeasureUnit.INCH, MeasureUnit.CENTIMETER, 2.54)

    @Test
    fun footToInch() = check(1.0, MeasureUnit.FOOT, MeasureUnit.INCH, 12.0)

    @Test
    fun yardToFoot() = check(1.0, MeasureUnit.YARD, MeasureUnit.FOOT, 3.0)

    @Test
    fun mileToFoot() = check(1.0, MeasureUnit.MILE, MeasureUnit.FOOT, 5280.0)

    @Test
    fun nauticalMileToMeter() = check(1.0, MeasureUnit.NAUTICAL_MILE, MeasureUnit.METER, 1852.0)

    @Test
    fun squareKilometerToHectare() = check(1.0, MeasureUnit.SQUARE_KILOMETER, MeasureUnit.HECTARE, 100.0)

    @Test
    fun hectareToSquareMeter() = check(1.0, MeasureUnit.HECTARE, MeasureUnit.SQUARE_METER, 10000.0)

    @Test
    fun squareMeterToSquareCentimeter() = check(1.0, MeasureUnit.SQUARE_METER, MeasureUnit.SQUARE_CENTIMETER, 10000.0)

    @Test
    fun squareCentimeterToSquareMillimeter() =
        check(1.0, MeasureUnit.SQUARE_CENTIMETER, MeasureUnit.SQUARE_MILLIMETER, 100.0)

    @Test
    fun acreToSquareFoot() = check(1.0, MeasureUnit.ACRE, MeasureUnit.SQUARE_FOOT, 43560.0)

    @Test
    fun cubicMeterToLiter() = check(1.0, MeasureUnit.CUBIC_METER, MeasureUnit.LITER, 1000.0)

    @Test
    fun literToMilliliter() = check(1.0, MeasureUnit.LITER, MeasureUnit.MILLILITER, 1000.0)

    @Test
    fun usGallonToLiter() = check(1.0, MeasureUnit.US_GALLON, MeasureUnit.LITER, 3.785411784)

    @Test
    fun cubicFootToGallon() = check(1.0, MeasureUnit.CUBIC_FOOT, MeasureUnit.US_GALLON, 7.480519480519481)

    @Test
    fun tonneToKilogram() = check(1.0, MeasureUnit.TONNE, MeasureUnit.KILOGRAM, 1000.0)

    @Test
    fun tonneToQuintal() = check(1.0, MeasureUnit.TONNE, MeasureUnit.QUINTAL, 10.0)

    @Test
    fun kilogramToGram() = check(1.0, MeasureUnit.KILOGRAM, MeasureUnit.GRAM, 1000.0)

    @Test
    fun gramToMilligram() = check(1.0, MeasureUnit.GRAM, MeasureUnit.MILLIGRAM, 1000.0)

    @Test
    fun poundToOunce() = check(1.0, MeasureUnit.POUND, MeasureUnit.OUNCE, 16.0)

    @Test
    fun kilogramToPound() = check(1.0, MeasureUnit.KILOGRAM, MeasureUnit.POUND, 2.2046226218487757)

    @Test
    fun freezingPointFahrenheit() = check(0.0, MeasureUnit.CELSIUS, MeasureUnit.FAHRENHEIT, 32.0)

    @Test
    fun minusFortyIsSame() = check(-40.0, MeasureUnit.FAHRENHEIT, MeasureUnit.CELSIUS, -40.0)

    @Test
    fun bodyTemperature() = check(98.6, MeasureUnit.FAHRENHEIT, MeasureUnit.CELSIUS, 37.0)

    @Test
    fun celsiusToKelvin() = check(25.0, MeasureUnit.CELSIUS, MeasureUnit.KELVIN, 298.15)

    @Test
    fun absoluteZeroFahrenheit() = check(0.0, MeasureUnit.KELVIN, MeasureUnit.FAHRENHEIT, -459.67)

    @Test
    fun secondToMillisecond() = check(1.0, MeasureUnit.SECOND, MeasureUnit.MILLISECOND, 1000.0)

    @Test
    fun hourToMinute() = check(1.0, MeasureUnit.HOUR, MeasureUnit.MINUTE, 60.0)

    @Test
    fun minuteToSecond() = check(1.0, MeasureUnit.MINUTE, MeasureUnit.SECOND, 60.0)

    @Test
    fun dayToHour() = check(1.0, MeasureUnit.DAY, MeasureUnit.HOUR, 24.0)

    @Test
    fun weekToDay() = check(1.0, MeasureUnit.WEEK, MeasureUnit.DAY, 7.0)

    @Test
    fun yearToDay() = check(1.0, MeasureUnit.YEAR, MeasureUnit.DAY, 365.0)

    @Test
    fun kilometerPerHour() = check(90.0, MeasureUnit.KILOMETER_PER_HOUR, MeasureUnit.METER_PER_SECOND, 25.0)

    @Test
    fun milePerHour() = check(60.0, MeasureUnit.MILE_PER_HOUR, MeasureUnit.KILOMETER_PER_HOUR, 96.56064)

    @Test
    fun knotToKilometerPerHour() = check(1.0, MeasureUnit.KNOT, MeasureUnit.KILOMETER_PER_HOUR, 1.852)

    @Test
    fun kilopascalToPascal() = check(1.0, MeasureUnit.KILOPASCAL, MeasureUnit.PASCAL, 1000.0)

    @Test
    fun barToKilopascal() = check(1.0, MeasureUnit.BAR, MeasureUnit.KILOPASCAL, 100.0)

    @Test
    fun atmosphereToMmhg() = check(1.0, MeasureUnit.ATMOSPHERE, MeasureUnit.MMHG, 759.9998919110441)

    @Test
    fun atmosphereToPsi() = check(1.0, MeasureUnit.ATMOSPHERE, MeasureUnit.PSI, 14.695948775513449)

    @Test
    fun kilojouleToJoule() = check(1.0, MeasureUnit.KILOJOULE, MeasureUnit.JOULE, 1000.0)

    @Test
    fun kilocalorieToCalorie() = check(1.0, MeasureUnit.KILOCALORIE, MeasureUnit.CALORIE, 1000.0)

    @Test
    fun calorieToJoule() = check(1.0, MeasureUnit.CALORIE, MeasureUnit.JOULE, 4.184)

    @Test
    fun wattHourToKilojoule() = check(1.0, MeasureUnit.WATT_HOUR, MeasureUnit.KILOJOULE, 3.6)

    @Test
    fun kilowattHourToWattHour() = check(1.0, MeasureUnit.KILOWATT_HOUR, MeasureUnit.WATT_HOUR, 1000.0)

    @Test
    fun jouleToElectronvolt() = check(1.0, MeasureUnit.JOULE, MeasureUnit.ELECTRONVOLT, 6.241509074460763e18)

    @Test
    fun kilowattToWatt() = check(1.0, MeasureUnit.KILOWATT, MeasureUnit.WATT, 1000.0)

    @Test
    fun megawattToKilowatt() = check(1.0, MeasureUnit.MEGAWATT, MeasureUnit.KILOWATT, 1000.0)

    @Test
    fun horsepowerToWatt() = check(1.0, MeasureUnit.HORSEPOWER, MeasureUnit.WATT, 745.6998715822702)

    @Test
    fun byteToBit() = check(1.0, MeasureUnit.BYTE, MeasureUnit.BIT, 8.0)

    @Test
    fun kilobyteToByte() = check(1.0, MeasureUnit.KILOBYTE, MeasureUnit.BYTE, 1024.0)

    @Test
    fun megabyteToKilobyte() = check(1.0, MeasureUnit.MEGABYTE, MeasureUnit.KILOBYTE, 1024.0)

    @Test
    fun gigabyteToMegabyte() = check(1.0, MeasureUnit.GIGABYTE, MeasureUnit.MEGABYTE, 1024.0)

    @Test
    fun terabyteToGigabyte() = check(1.0, MeasureUnit.TERABYTE, MeasureUnit.GIGABYTE, 1024.0)

    @Test
    fun straightAngle() = check(180.0, MeasureUnit.DEGREE, MeasureUnit.RADIAN, PI)

    @Test
    fun rightAngleGrad() = check(100.0, MeasureUnit.GRADIAN, MeasureUnit.DEGREE, 90.0)

    @Test
    fun degreeToArcMinute() = check(1.0, MeasureUnit.DEGREE, MeasureUnit.ARC_MINUTE, 60.0)

    @Test
    fun arcMinuteToArcSecond() = check(1.0, MeasureUnit.ARC_MINUTE, MeasureUnit.ARC_SECOND, 60.0)

    @Test
    fun turnToRadian() = check(1.0, MeasureUnit.TURN, MeasureUnit.RADIAN, 2 * PI)

    @Test
    fun everyPairRoundTrips() {
        for (from in MeasureUnit.entries) {
            for (to in from.category.units) {
                val back = to.convert(from.convert(123.456, to), from)
                assertEquals(123.456, back, 1e-6, "$from -> $to")
            }
        }
    }

    @Test
    fun sameUnitIsExact() = MeasureUnit.entries.forEach { assertEquals(0.1, it.convert(0.1, it)) }

    @Test
    fun differentCategoriesAreRejected() {
        assertFailsWith<IllegalArgumentException> { MeasureUnit.METER.convert(1.0, MeasureUnit.KILOGRAM) }
    }

    @Test
    fun categoriesPartitionUnits() =
        assertEquals(MeasureUnit.entries.toList(), UnitCategory.entries.flatMap { it.units })
}
