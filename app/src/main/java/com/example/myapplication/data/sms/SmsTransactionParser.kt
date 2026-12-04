package com.example.myapplication.data.sms

object SmsTransactionParser {

    data class Parsed(
        val amountMinor: Long,
        val isCredit: Boolean,
        val category: TransactionCategory,
        val linkKeys: Set<String> = emptySet()
    )

    private enum class Direction { DEBIT, CREDIT }

    private val currencyAmountRegex = Regex(
        pattern = "(?:rs\\.?|inr|₹)\\s*([0-9][0-9,]*(?:\\.[0-9]{1,2})?)",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val debitWords = listOf("debited", "spent", "paid", "purchase", "deducted", "withdrawn", "sent")
    private val creditWords = listOf("credited", "deposited", "refund", "refunded", "received", "added to")

    private val otpNoiseRegex = Regex(
        pattern = "\\b(otp|one[ -]time password|password)\\b",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    /**
     * Messages describing intents/setups rather than completed money movement:
     * "collect request of Rs X", "...has requested money and Rs X will be deducted",
     * "UPI mandate created/approved", "SIP registered", "txn pending/initiated/scheduled".
     * The real debit/credit always arrives as a separate follow-up SMS.
     */
    private val nonFinalStateRegexes = listOf(
        Regex("\\bwill be (debited|deducted|charged|credited)\\b", RegexOption.IGNORE_CASE),
        Regex("\\b(collect )?request(ed)? (money|of|for|raised|towards)\\b", RegexOption.IGNORE_CASE),
        Regex("\\b(request )?(e-?mandate|nach|upi autopay|auto ?pay)\\b.*\\b(created|approved|registered|activated|authorised|authorized|set ?up|successful)\\b", RegexOption.IGNORE_CASE),
        Regex("\\b(sip|mandate) (created|registered|approved|activated|paused|cancelled)\\b", RegexOption.IGNORE_CASE),
        Regex("\\b(pending|awaiting approval|initiated|scheduled|order placed|placed successfully)\\b", RegexOption.IGNORE_CASE)
    )

    /**
     * FD/RD booking confirmations move money into an investment without using any
     * debit verb, e.g. "Your fixed deposit of INR 8000 is successfully created".
     * Treated as a debit (outflow from spendable balance).
     */
    private val investmentBookingRegex = Regex(
        "\\b(fixed deposit|recurring deposit|fd|fds)\\b.{0,80}?\\b(created|booked|opened|placed)\\b|" +
            "\\b(created|booked|opened|placed)\\b.{0,80}?\\b(fixed deposit|recurring deposit|fd|fds)\\b",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    fun parse(body: String): Parsed? {
        if (otpNoiseRegex.containsMatchIn(body)) return null
        if (nonFinalStateRegexes.any { it.containsMatchIn(body) }) return null

        val keywordHits = buildList {
            debitWords.forEach { word ->
                Regex("\\b$word\\b", RegexOption.IGNORE_CASE)
                    .findAll(body)
                    .forEach { add(it.range.first to Direction.DEBIT) }
            }
            creditWords.forEach { word ->
                Regex("\\b$word\\b", RegexOption.IGNORE_CASE)
                    .findAll(body)
                    .forEach { add(it.range.first to Direction.CREDIT) }
            }
        }
        if (keywordHits.isEmpty() && !investmentBookingRegex.containsMatchIn(body)) return null

        val amounts = currencyAmountRegex.findAll(body).mapNotNull { match ->
            toPaise(match.groupValues[1])?.let { paise -> match.range.first to paise }
        }.toList()
        if (amounts.isEmpty()) return null

        val direction: Direction
        val anchorPos: Int
        val firstHit = keywordHits.firstOrNull()
        if (firstHit != null) {
            anchorPos = firstHit.first
            direction = firstHit.second
        } else {
            // Booking-style message without debit/credit verbs: money is locked away
            direction = Direction.DEBIT
            anchorPos = 0
        }
        val isCredit = direction == Direction.CREDIT

        return Parsed(
            amountMinor = amounts.minBy { (amountPos, _) ->
                kotlin.math.abs(amountPos - anchorPos)
            }.second,
            isCredit = isCredit,
            category = CategoryResolver.resolve(body.uppercase(), isCredit),
            linkKeys = CategoryResolver.extractLinkKeys(body.uppercase())
        )
    }

    private fun toPaise(text: String): Long? {
        val decimal = text.replace(",", "").toBigDecimalOrNull() ?: return null
        return runCatching {
            decimal.movePointRight(2).setScale(0, java.math.RoundingMode.HALF_UP).longValueExact()
        }.getOrNull()?.takeIf { it > 0 }
    }
}
