package com.example.myapplication.data.sms

import com.example.myapplication.data.local.TransactionEntity

/**
 * Collapses dual notifications for one real payment. Indian payment chains produce
 * up to 2-3 SMS for a single movement (bank debit SMS, wallet/app confirmation,
 * broker booking confirmation). Merge when same direction + same amount and:
 *
 * 1. [BASE_WINDOW_MS] gap - bank and app notifications arrive seconds apart, OR
 * 2. [CATEGORY_MATCHED_WINDOW_MS] gap with identical category - e.g. two
 *    Investment-chain messages minutes apart, OR
 * 3. [LINKED_WINDOW_MS] gap while sharing a counterparty/entity token - the bank
 *    SMS says "Suryoday Small credited" while the broker SMS says "with Suryoday
 *    Small Finance Bank". Entity overlap identifies the same movement no matter
 *    how long the chain takes; time windows alone keep failing on real delays.
 *
 * Trade-off: two genuinely separate same-amount transactions of the same provider
 * within a day merge into one. Rare enough to accept.
 */
object TransactionDeduplicator {

    const val BASE_WINDOW_MS = 180_000L // 3 minutes

    const val CATEGORY_MATCHED_WINDOW_MS = 1_800_000L // 30 minutes

    const val LINKED_WINDOW_MS = 86_400_000L // 24 hours

    fun dedupe(
        transactions: List<TransactionEntity>,
        linkKeysBySmsId: Map<Long, Set<String>> = emptyMap()
    ): List<TransactionEntity> {
        val sorted = transactions.sortedBy { it.timestampMillis }
        val kept = mutableListOf<TransactionEntity>()
        for (txn in sorted) {
            val isDuplicate = kept.any { previous ->
                previous.isCredit == txn.isCredit &&
                    previous.amountMinor == txn.amountMinor &&
                    withinWindow(previous, txn, linkKeysBySmsId)
            }
            if (!isDuplicate) kept += txn
        }
        return kept
    }

    private fun withinWindow(
        previous: TransactionEntity,
        txn: TransactionEntity,
        linkKeysBySmsId: Map<Long, Set<String>>
    ): Boolean {
        val gap = kotlin.math.abs(previous.timestampMillis - txn.timestampMillis)
        if (gap <= BASE_WINDOW_MS) return true
        if (gap <= CATEGORY_MATCHED_WINDOW_MS && previous.category == txn.category) return true
        if (gap <= LINKED_WINDOW_MS) {
            val sharedKeys = (linkKeysBySmsId[previous.smsId] ?: emptySet())
                .intersect(linkKeysBySmsId[txn.smsId] ?: emptySet())
            if (sharedKeys.isNotEmpty()) return true
        }
        return false
    }
}
