package com.example.myapplication.data.sms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SmsTransactionParserTest {

    @Test
    fun `debit before keyword`() {
        val parsed = SmsTransactionParser.parse(
            "Rs 1,250 debited from A/c XX1234 on 12-08-26 for purchase at AMAZON"
        )
        assertEquals(125_000L, parsed?.amountMinor)
        assertEquals(false, parsed?.isCredit)
    }

    @Test
    fun `credit with comma and decimals`() {
        val parsed = SmsTransactionParser.parse(
            "INR 25,000.75 credited to your a/c **4567 towards salary Aug"
        )
        assertEquals(2_500_075L, parsed?.amountMinor)
        assertEquals(true, parsed?.isCredit)
    }

    @Test
    fun `upi paid is debit`() {
        val parsed = SmsTransactionParser.parse("You have paid Rs 99.5 to ZOMATO via UPI")
        assertEquals(9_950L, parsed?.amountMinor)
        assertEquals(false, parsed?.isCredit)
    }

    @Test
    fun `keyword after amount - refund is credit`() {
        val parsed = SmsTransactionParser.parse("Rs 499 refunded to your card xx1234")
        assertEquals(49_900L, parsed?.amountMinor)
        assertEquals(true, parsed?.isCredit)
    }

    @Test
    fun `otp messages ignored`() {
        assertNull(SmsTransactionParser.parse("Your OTP is 4821 for txn of Rs 500. Do not share"))
    }

    @Test
    fun `balance only message ignored`() {
        assertNull(SmsTransactionParser.parse("Your avail bal is Rs 15,000 as on 12-08"))
    }

    @Test
    fun `nearest amount wins over balance`() {
        val parsed = SmsTransactionParser.parse(
            "Rs 20,000 debited from a/c xx11. Avail Bal Rs 5,000"
        )
        assertEquals(2_000_000L, parsed?.amountMinor)
        assertEquals(false, parsed?.isCredit)
    }

    @Test
    fun `prepaid word does not count as paid`() {
        assertNull(SmsTransactionParser.parse("Your prepaid pack renews soon. Balance Rs 100"))
    }

    @Test
    fun `atm withdrawal is debit`() {
        val parsed = SmsTransactionParser.parse("Rs 2,000 withdrawn at ATM SBI Andheri")
        assertEquals(200_000L, parsed?.amountMinor)
        assertEquals(false, parsed?.isCredit)
    }

    @Test
    fun `sent keyword is debit`() {
        val parsed = SmsTransactionParser.parse("Rs 100 sent to Ravi Kumar via IMPS")
        assertEquals(10_000L, parsed?.amountMinor)
        assertEquals(false, parsed?.isCredit)
    }

    @Test
    fun `no amount means no transaction`() {
        assertNull(SmsTransactionParser.parse("Amount debited from your account today"))
    }

    @Test
    fun `upi collect request is not a completed transaction`() {
        assertNull(
            SmsTransactionParser.parse(
                "You have received a collect request of INR 5,000 from COIN BY ZERODHA"
            )
        )
    }

    @Test
    fun `requested money with future debit is not a transaction`() {
        assertNull(
            SmsTransactionParser.parse(
                "Indian Clearing Corp has requested money and Rs 5,000 will be deducted from your A/c XX11 towards SIP"
            )
        )
    }

    @Test
    fun `mandate creation message ignored`() {
        assertNull(
            SmsTransactionParser.parse(
                "Your UPI autopay e-mandate of Rs 999 for NETFLIX has been created successfully"
            )
        )
    }

    @Test
    fun `pending investment order ignored`() {
        assertNull(
            SmsTransactionParser.parse("Request for purchase of Rs 5,000 placed successfully")
        )
    }

    @Test
    fun `real autopay debit still counted`() {
        val parsed = SmsTransactionParser.parse(
            "Rs 2,500 debited from A/c XX1234 via UPI AUTOPAY towards SIP. Bal Rs 10,000"
        )
        assertEquals(250_000L, parsed?.amountMinor)
        assertEquals(false, parsed?.isCredit)
    }

    @Test
    fun `fixed deposit booking without debit verb counts as investment outflow`() {
        val parsed = SmsTransactionParser.parse(
            "Your fixed deposit of INR 8000.00 with Suryoday Small Finance Bank is successfully created & delivered to your dashboard. You can now track all your FDs on the dashboard"
        )
        assertEquals(800_000L, parsed?.amountMinor)
        assertEquals(false, parsed?.isCredit)
        assertEquals(TransactionCategory.Investments, parsed?.category)
    }

    @Test
    fun `fd maturity credit is a credit not an outflow`() {
        val parsed = SmsTransactionParser.parse(
            "Your FD of Rs 8,500 has matured. INR 8,500 credited to your A/c XX12"
        )
        assertEquals(850_000L, parsed?.amountMinor)
        assertEquals(true, parsed?.isCredit)
        assertEquals(TransactionCategory.Investments, parsed?.category)
    }

    @Test
    fun `fd creation with pending language still ignored`() {
        assertNull(
            SmsTransactionParser.parse(
                "Your FD request of INR 8,000 will be debited once approved by Suryoday Bank"
            )
        )
    }

    @Test
    fun `icici debit naming fd counterparty is investment`() {
        val parsed = SmsTransactionParser.parse(
            "ICICI Bank Acct XX790 debited for Rs 8000.00 on 19-Aug-26; Suryoday Small credited. UPI:6696996. Call 18002662 for dispute. SMS BLOCK 705 to 9215676766."
        )
        assertEquals(800_000L, parsed?.amountMinor)
        assertEquals(false, parsed?.isCredit)
        assertEquals(TransactionCategory.Investments, parsed?.category)
    }
}
