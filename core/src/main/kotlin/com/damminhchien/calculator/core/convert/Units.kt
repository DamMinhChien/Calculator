package com.damminhchien.calculator.core.convert

import kotlin.math.PI

enum class UnitCategory(val label: String) {
    LENGTH("Độ dài"),
    AREA("Diện tích"),
    VOLUME("Thể tích"),
    MASS("Khối lượng"),
    TEMPERATURE("Nhiệt độ"),
    TIME("Thời gian"),
    SPEED("Tốc độ"),
    PRESSURE("Áp suất"),
    ENERGY("Năng lượng"),
    POWER("Công suất"),
    DATA("Dữ liệu"),
    ANGLE("Góc"),
    ;

    val units get() = MeasureUnit.entries.filter { it.category == this }
}

/** Giá trị theo đơn vị gốc của nhóm = (giá trị + [offset]) × [factor]. */
enum class MeasureUnit(val category: UnitCategory, val label: String, val factor: Double, val offset: Double = 0.0) {
    METER(UnitCategory.LENGTH, "m", 1.0),
    KILOMETER(UnitCategory.LENGTH, "km", 1000.0),
    DECIMETER(UnitCategory.LENGTH, "dm", 0.1),
    CENTIMETER(UnitCategory.LENGTH, "cm", 0.01),
    MILLIMETER(UnitCategory.LENGTH, "mm", 1e-3),
    MICROMETER(UnitCategory.LENGTH, "µm", 1e-6),
    NANOMETER(UnitCategory.LENGTH, "nm", 1e-9),
    INCH(UnitCategory.LENGTH, "inch", 0.0254),
    FOOT(UnitCategory.LENGTH, "foot", 0.3048),
    YARD(UnitCategory.LENGTH, "yard", 0.9144),
    MILE(UnitCategory.LENGTH, "dặm", 1609.344),
    NAUTICAL_MILE(UnitCategory.LENGTH, "hải lý", 1852.0),

    SQUARE_METER(UnitCategory.AREA, "m²", 1.0),
    SQUARE_KILOMETER(UnitCategory.AREA, "km²", 1e6),
    SQUARE_CENTIMETER(UnitCategory.AREA, "cm²", 1e-4),
    SQUARE_MILLIMETER(UnitCategory.AREA, "mm²", 1e-6),
    HECTARE(UnitCategory.AREA, "ha", 1e4),
    ACRE(UnitCategory.AREA, "acre", 4046.8564224),
    SQUARE_FOOT(UnitCategory.AREA, "ft²", 0.09290304),

    LITER(UnitCategory.VOLUME, "lít", 1.0),
    MILLILITER(UnitCategory.VOLUME, "ml (cm³)", 1e-3),
    CUBIC_METER(UnitCategory.VOLUME, "m³", 1000.0),
    US_GALLON(UnitCategory.VOLUME, "gallon (Mỹ)", 3.785411784),
    CUBIC_FOOT(UnitCategory.VOLUME, "ft³", 28.316846592),

    KILOGRAM(UnitCategory.MASS, "kg", 1.0),
    GRAM(UnitCategory.MASS, "g", 1e-3),
    MILLIGRAM(UnitCategory.MASS, "mg", 1e-6),
    TONNE(UnitCategory.MASS, "tấn", 1000.0),
    QUINTAL(UnitCategory.MASS, "tạ", 100.0),
    POUND(UnitCategory.MASS, "pound", 0.45359237),
    OUNCE(UnitCategory.MASS, "ounce", 0.028349523125),

    CELSIUS(UnitCategory.TEMPERATURE, "°C", 1.0, 273.15),
    FAHRENHEIT(UnitCategory.TEMPERATURE, "°F", 5.0 / 9.0, 459.67),
    KELVIN(UnitCategory.TEMPERATURE, "K", 1.0),

    SECOND(UnitCategory.TIME, "giây", 1.0),
    MILLISECOND(UnitCategory.TIME, "mili giây", 1e-3),
    MINUTE(UnitCategory.TIME, "phút", 60.0),
    HOUR(UnitCategory.TIME, "giờ", 3600.0),
    DAY(UnitCategory.TIME, "ngày", 86400.0),
    WEEK(UnitCategory.TIME, "tuần", 604800.0),
    YEAR(UnitCategory.TIME, "năm (365 ngày)", 31536000.0),

    METER_PER_SECOND(UnitCategory.SPEED, "m/s", 1.0),
    KILOMETER_PER_HOUR(UnitCategory.SPEED, "km/h", 1.0 / 3.6),
    MILE_PER_HOUR(UnitCategory.SPEED, "dặm/giờ", 0.44704),
    KNOT(UnitCategory.SPEED, "knot", 1852.0 / 3600.0),

    PASCAL(UnitCategory.PRESSURE, "Pa", 1.0),
    KILOPASCAL(UnitCategory.PRESSURE, "kPa", 1000.0),
    BAR(UnitCategory.PRESSURE, "bar", 1e5),
    ATMOSPHERE(UnitCategory.PRESSURE, "atm", 101325.0),
    MMHG(UnitCategory.PRESSURE, "mmHg", 133.322387415),
    PSI(UnitCategory.PRESSURE, "psi", 6894.757293168),

    JOULE(UnitCategory.ENERGY, "J", 1.0),
    KILOJOULE(UnitCategory.ENERGY, "kJ", 1000.0),
    CALORIE(UnitCategory.ENERGY, "cal", 4.184),
    KILOCALORIE(UnitCategory.ENERGY, "kcal", 4184.0),
    WATT_HOUR(UnitCategory.ENERGY, "Wh", 3600.0),
    KILOWATT_HOUR(UnitCategory.ENERGY, "kWh", 3.6e6),
    ELECTRONVOLT(UnitCategory.ENERGY, "eV", 1.602176634e-19),

    WATT(UnitCategory.POWER, "W", 1.0),
    KILOWATT(UnitCategory.POWER, "kW", 1000.0),
    MEGAWATT(UnitCategory.POWER, "MW", 1e6),
    HORSEPOWER(UnitCategory.POWER, "mã lực (hp)", 745.69987158227022),

    BYTE(UnitCategory.DATA, "B", 1.0),
    BIT(UnitCategory.DATA, "bit", 0.125),
    KILOBYTE(UnitCategory.DATA, "KB (1024 B)", 1024.0),
    MEGABYTE(UnitCategory.DATA, "MB", 1048576.0),
    GIGABYTE(UnitCategory.DATA, "GB", 1073741824.0),
    TERABYTE(UnitCategory.DATA, "TB", 1099511627776.0),

    DEGREE(UnitCategory.ANGLE, "độ", PI / 180),
    RADIAN(UnitCategory.ANGLE, "rad", 1.0),
    GRADIAN(UnitCategory.ANGLE, "grad", PI / 200),
    ARC_MINUTE(UnitCategory.ANGLE, "phút góc", PI / 10800),
    ARC_SECOND(UnitCategory.ANGLE, "giây góc", PI / 648000),
    TURN(UnitCategory.ANGLE, "vòng", 2 * PI),
    ;

    fun convert(value: Double, to: MeasureUnit): Double {
        require(category == to.category) { "Hai đơn vị khác nhóm" }
        return if (this == to) value else (value + offset) * factor / to.factor - to.offset
    }
}
