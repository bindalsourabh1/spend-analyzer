package com.example.myapplication.data.sms

import com.example.myapplication.data.local.TransactionEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionDeduplicatorTest {

    private fun txn(
        id: Long,
        amountMinor: Long,
        isCredit: Boolean,
        atMillis: Long
    ) = TransactionEntity(
        smsId = id,
        bank = "TEST",
        amountMinor = amountMinor,
        isCredit = isCredit,
        timestampMillis = atMillis,
        category = TransactionCategory.Other.name
    )

    @Test
    fun `app and bank notification for same payment collapse to one`() {
        val t0 = 1_000_000L
        val result = TransactionDeduplicator.dedupe(
            listOf(
                txn(id = 1, amountMinor = 50_000, isCredit = false, atMillis = t0),
                txn(id = 2, amountMinor = 50_000, isCredit = false, atMillis = t0 + 25_000)
            )
        )
        assertEquals(1, result.size)
        assertEquals(1L, result.single().smsId)
    }

    @Test
    fun `different categories just beyond base window are both kept`() {
        val t0 = 1_000_000L
        val result = TransactionDeduplicator.dedupe(
            listOf(
                txnWithCategory(1, 50_000, false, t0, TransactionCategory.Shopping),
                txnWithCategory(
                    id = 2,
                    amountMinor = 50_000,
                    isCredit = false,
                    atMillis = t0 + TransactionDeduplicator.BASE_WINDOW_MS + 1,
                    category = TransactionCategory.FoodDrinks
                )
            )
        )
        assertEquals(2, result.size)
    }

    @Test
    fun `credit and debit of same amount are not merged`() {
        val t0 = 1_000_000L
        val result = TransactionDeduplicator.dedupe(
            listOf(
                txn(id = 1, amountMinor = 50_000, isCredit = false, atMillis = t0),
                txn(id = 2, amountMinor = 50_000, isCredit = true, atMillis = t0 + 10_000)
            )
        )
        assertEquals(2, result.size)
    }

    @Test
    fun `different amounts never merge`() {
        val t0 = 1_000_000L
        val result = TransactionDeduplicator.dedupe(
            listOf(
                txn(id = 1, amountMinor = 50_000, isCredit = false, atMillis = t0),
                txn(id = 2, amountMinor = 51_000, isCredit = false, atMillis = t0 + 5_000)
            )
        )
        assertEquals(2, result.size)
    }

    private fun txnWithCategory(
        id: Long,
        amountMinor: Long,
        isCredit: Boolean,
        atMillis: Long,
        category: TransactionCategory
    ) = TransactionEntity(
        smsId = id,
        bank = "TEST",
        amountMinor = amountMinor,
        isCredit = isCredit,
        timestampMillis = atMillis,
        category = category.name
    )

    @Test
    fun `fd broker confirmation and bank debit merge within extended window`() {
        val t0 = 1_000_000L
        val gap = 10 * 60 * 1000L // 10 minutes apart, same category
        val result = TransactionDeduplicator.dedupe(
            listOf(
                txnWithCategory(1, 800_000, false, t0, TransactionCategory.Investments),
                txnWithCategory(2, 800_000, false, t0 + gap, TransactionCategory.Investments)
            )
        )
        assertEquals(1, result.size)
    }

    @Test
    fun `same amounts same window but different categories stay beyond base window`() {
        val t0 = 1_000_000L
        val gap = 10 * 60 * 1000L
        val result = TransactionDeduplicator.dedupe(
            listOf(
                txnWithCategory(1, 800_000, false, t0, TransactionCategory.Investments),
                txnWithCategory(2, 800_000, false, t0 + gap, TransactionCategory.Shopping)
            )
        )
        assertEquals(2, result.size)
    }

    @Test
    fun `same category pair beyond extended window stays`() {
        val t0 = 1_000_000L
        val gap = 31 * 60 * 1000L
        val result = TransactionDeduplicator.dedupe(
            listOf(
                txnWithCategory(1, 800_000, false, t0, TransactionCategory.Investments),
                txnWithCategory(2, 800_000, false, t0 + gap, TransactionCategory.Investments)
            )
        )
        assertEquals(2, result.size)
    }

    @Test
    fun `bank sms and broker confirmation sharing counterparty merge even 40 minutes apart`() {
        // Real case: ICICI debit at 20:09 naming "Suryoday Small credited", Stable
        // Money booking confirmation at 20:49 - 40 min gap defeated time windows.
        val t0 = 1_000_000L
        val gap = 40 * 60 * 1000L
        val linkKeys = mapOf(
            1L to setOf("suryoday"),
            2L to setOf("fixed deposit", "suryoday")
        )
        val result = TransactionDeduplicator.dedupe(
            listOf(
                txnWithCategory(1, 800_000, false, t0, TransactionCategory.Investments),
                txnWithCategory(2, 800_000, false, t0 + gap, TransactionCategory.Investments)
            ),
            linkKeys
        )
        assertEquals(1, result.size)
    }

    @Test
    fun `linked pair beyond 24 hours stays separate`() {
        val t0 = 1_000_000L
        val gap = 25 * 60 * 60 * 1000L
        val linkKeys = mapOf(1L to setOf("suryoday"), 2L to setOf("suryoday"))
        val result = TransactionDeduplicator.dedupe(
            listOf(
                txnWithCategory(1, 800_000, false, t0, TransactionCategory.Investments),
                txnWithCategory(2, 800_000, false, t0 + gap, TransactionCategory.Investments)
            ),
            linkKeys
        )
        assertEquals(2, result.size)
    }
}
