package com.example.tipcalculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.math.BigDecimal

/**
 * Unit-тесты для бизнес-логики [TipCalculator].
 */
class TipCalculatorTest {

    // --- parseBill ---

    @Test
    fun parseBill_validNumber() {
        assertEquals(BigDecimal("1250.50"), TipCalculator.parseBill("1250.50"))
    }

    @Test
    fun parseBill_acceptsComma() {
        assertEquals(BigDecimal("100.25"), TipCalculator.parseBill("100,25"))
    }

    @Test
    fun parseBill_emptyThrows() {
        assertThrows(ValidationException::class.java) { TipCalculator.parseBill("") }
    }

    @Test
    fun parseBill_notNumberThrows() {
        assertThrows(ValidationException::class.java) { TipCalculator.parseBill("abc") }
    }

    @Test
    fun parseBill_negativeThrows() {
        assertThrows(ValidationException::class.java) { TipCalculator.parseBill("-5") }
    }

    // --- parsePercent ---

    @Test
    fun parsePercent_emptyUsesDefault() {
        assertEquals(15, TipCalculator.parsePercent(""))
    }

    @Test
    fun parsePercent_valid() {
        assertEquals(20, TipCalculator.parsePercent("20"))
    }

    @Test
    fun parsePercent_belowMinThrows() {
        assertThrows(ValidationException::class.java) { TipCalculator.parsePercent("4") }
    }

    @Test
    fun parsePercent_aboveMaxThrows() {
        assertThrows(ValidationException::class.java) { TipCalculator.parsePercent("31") }
    }

    @Test
    fun parsePercent_notIntegerThrows() {
        assertThrows(ValidationException::class.java) { TipCalculator.parsePercent("12.5") }
    }

    // --- parsePeople ---

    @Test
    fun parsePeople_emptyUsesDefault() {
        assertEquals(1, TipCalculator.parsePeople(""))
    }

    @Test
    fun parsePeople_valid() {
        assertEquals(4, TipCalculator.parsePeople("4"))
    }

    @Test
    fun parsePeople_belowMinThrows() {
        assertThrows(ValidationException::class.java) { TipCalculator.parsePeople("0") }
    }

    @Test
    fun parsePeople_aboveMaxThrows() {
        assertThrows(ValidationException::class.java) { TipCalculator.parsePeople("21") }
    }

    // --- calculate ---

    @Test
    fun calculate_nearestRounding() {
        // 1000 * 15% = 150.00 -> nearest -> 150.00
        val r = TipCalculator.calculate(BigDecimal("1000"), 15, 1, RoundingMode2.NEAREST)
        assertEquals(BigDecimal("150.00"), r.tip)
        assertEquals(BigDecimal("1150.00"), r.total)
        assertEquals(BigDecimal("1150.00"), r.perPerson)
    }

    @Test
    fun calculate_downRounding() {
        // 1234 * 15% = 185.10 -> down -> 185.00
        val r = TipCalculator.calculate(BigDecimal("1234"), 15, 1, RoundingMode2.DOWN)
        assertEquals(BigDecimal("185.00"), r.tip)
    }

    @Test
    fun calculate_upRounding() {
        // 1234 * 15% = 185.10 -> up -> 186.00
        val r = TipCalculator.calculate(BigDecimal("1234"), 15, 1, RoundingMode2.UP)
        assertEquals(BigDecimal("186.00"), r.tip)
    }

    @Test
    fun calculate_nearestHalfUp() {
        // 1235 * 15% = 185.25 -> nearest -> 185.00
        val r1 = TipCalculator.calculate(BigDecimal("1235"), 15, 1, RoundingMode2.NEAREST)
        assertEquals(BigDecimal("185.00"), r1.tip)

        // 1237 * 15% = 185.55 -> nearest -> 186.00
        val r2 = TipCalculator.calculate(BigDecimal("1237"), 15, 1, RoundingMode2.NEAREST)
        assertEquals(BigDecimal("186.00"), r2.tip)
    }

    @Test
    fun calculate_splitBetweenPeople() {
        // bill 1000, 15% = 150 tip, total 1150, /4 = 287.50
        val r = TipCalculator.calculate(BigDecimal("1000"), 15, 4, RoundingMode2.NEAREST)
        assertEquals(BigDecimal("287.50"), r.perPerson)
    }

    @Test
    fun calculate_perPersonRoundsHalfUp() {
        // total 1150 / 3 = 383.333... -> 383.33
        val r = TipCalculator.calculate(BigDecimal("1000"), 15, 3, RoundingMode2.NEAREST)
        assertEquals(BigDecimal("383.33"), r.perPerson)
    }
}
