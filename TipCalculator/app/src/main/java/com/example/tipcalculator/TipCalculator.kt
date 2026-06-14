package com.example.tipcalculator

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Способ округления суммы чаевых.
 */
enum class RoundingMode2 {
    /** Округление в меньшую сторону (вниз). */
    DOWN,

    /** Округление в большую сторону (вверх). */
    UP,

    /** Округление до ближайшего целого. */
    NEAREST
}

/**
 * Результат расчёта чаевых.
 *
 * @property tip        сумма чаевых (с учётом округления)
 * @property total      общая сумма (счёт + чаевые)
 * @property perPerson  сумма на каждого человека
 */
data class TipResult(
    val tip: BigDecimal,
    val total: BigDecimal,
    val perPerson: BigDecimal
)

/**
 * Исключение, выбрасываемое при некорректных входных данных.
 */
class ValidationException(message: String) : Exception(message)

/**
 * Калькулятор чаевых. Содержит чистую бизнес-логику без привязки к Android,
 * что позволяет покрыть её unit-тестами.
 */
object TipCalculator {

    const val MIN_PERCENT = 5
    const val MAX_PERCENT = 30
    const val DEFAULT_PERCENT = 15

    const val MIN_PEOPLE = 1
    const val MAX_PEOPLE = 20
    const val DEFAULT_PEOPLE = 1

    /**
     * Разбирает сумму счёта из строки.
     *
     * @param raw введённая пользователем строка
     * @return сумма счёта как BigDecimal
     * @throws ValidationException если строка пуста, не число или число отрицательное
     */
    fun parseBill(raw: String): BigDecimal {
        val text = raw.trim().replace(',', '.')
        if (text.isEmpty()) {
            throw ValidationException("Введите сумму счёта")
        }
        val value = text.toBigDecimalOrNull()
            ?: throw ValidationException("Сумма счёта должна быть числом")
        if (value < BigDecimal.ZERO) {
            throw ValidationException("Сумма счёта не может быть отрицательной")
        }
        return value
    }

    /**
     * Разбирает процент чаевых из строки. Пустая строка трактуется как значение
     * по умолчанию (15%).
     *
     * @param raw введённая пользователем строка
     * @return целочисленный процент чаевых
     * @throws ValidationException если значение не целое число или вне диапазона 5..30
     */
    fun parsePercent(raw: String): Int {
        val text = raw.trim()
        if (text.isEmpty()) {
            return DEFAULT_PERCENT
        }
        val value = text.toIntOrNull()
            ?: throw ValidationException("Процент чаевых должен быть целым числом")
        if (value < MIN_PERCENT || value > MAX_PERCENT) {
            throw ValidationException("Процент чаевых должен быть от $MIN_PERCENT до $MAX_PERCENT")
        }
        return value
    }

    /**
     * Разбирает количество человек из строки. Пустая строка трактуется как
     * значение по умолчанию (1).
     *
     * @param raw введённая пользователем строка
     * @return целочисленное количество человек
     * @throws ValidationException если значение не целое число или вне диапазона 1..20
     */
    fun parsePeople(raw: String): Int {
        val text = raw.trim()
        if (text.isEmpty()) {
            return DEFAULT_PEOPLE
        }
        val value = text.toIntOrNull()
            ?: throw ValidationException("Количество человек должно быть целым числом")
        if (value < MIN_PEOPLE || value > MAX_PEOPLE) {
            throw ValidationException("Количество человек должно быть от $MIN_PEOPLE до $MAX_PEOPLE")
        }
        return value
    }

    /**
     * Выполняет расчёт чаевых.
     *
     * @param bill     сумма счёта
     * @param percent  процент чаевых (целое число)
     * @param people   количество человек
     * @param rounding способ округления чаевых
     * @return [TipResult] с суммой чаевых, общей суммой и суммой на человека,
     *         все значения нормализованы до двух знаков после запятой
     */
    fun calculate(
        bill: BigDecimal,
        percent: Int,
        people: Int,
        rounding: RoundingMode2
    ): TipResult {
        // Чаевые до округления: bill * percent / 100
        val rawTip = bill.multiply(BigDecimal(percent)).divide(BigDecimal(100))

        val roundedTip = when (rounding) {
            RoundingMode2.DOWN -> rawTip.setScale(0, RoundingMode.FLOOR)
            RoundingMode2.UP -> rawTip.setScale(0, RoundingMode.CEILING)
            RoundingMode2.NEAREST -> rawTip.setScale(0, RoundingMode.HALF_UP)
        }

        val tip = roundedTip.setScale(2, RoundingMode.HALF_UP)
        val total = bill.add(tip).setScale(2, RoundingMode.HALF_UP)
        val perPerson = total.divide(BigDecimal(people), 2, RoundingMode.HALF_UP)

        return TipResult(tip = tip, total = total, perPerson = perPerson)
    }
}
