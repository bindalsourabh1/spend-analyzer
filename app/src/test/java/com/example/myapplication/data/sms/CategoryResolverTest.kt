package com.example.myapplication.data.sms

import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryResolverTest {

    @Test
    fun `food delivery merchant`() {
        assertEquals(
            TransactionCategory.FoodDrinks,
            CategoryResolver.resolve("RS 350 PAID TO SWIGGY VIA UPI", false)
        )
    }

    @Test
    fun `grocery beats food when instamart mentioned`() {
        assertEquals(
            TransactionCategory.Groceries,
            CategoryResolver.resolve("RS 500 SPENT ON SWIGGY INSTAMART ORDER", false)
        )
    }

    @Test
    fun `zerodha coin investment debit`() {
        assertEquals(
            TransactionCategory.Investments,
            CategoryResolver.resolve("RS 5,000 DEBITED TOWARDS ICCL COIN BY ZERODHA SIP", false)
        )
    }

    @Test
    fun `fixed deposit booking is investment`() {
        assertEquals(
            TransactionCategory.Investments,
            CategoryResolver.resolve(
                "YOUR FIXED DEPOSIT OF INR 8000 WITH SURYODAY SMALL FINANCE BANK IS SUCCESSFULLY CREATED",
                false
            )
        )
    }

    @Test
    fun `salary credit is income`() {
        assertEquals(
            TransactionCategory.Income,
            CategoryResolver.resolve("INR 75,000 CREDITED TOWARDS SALARY AUG", true)
        )
    }

    @Test
    fun `fuel station travel`() {
        assertEquals(
            TransactionCategory.Travel,
            CategoryResolver.resolve("RS 2,000 SPENT AT IOCL PETROL PUMP", false)
        )
    }

    @Test
    fun `atm withdrawal cash`() {
        assertEquals(
            TransactionCategory.Cash,
            CategoryResolver.resolve("RS 2,000 WITHDRAWN ATM WDL SBI", false)
        )
    }

    @Test
    fun `imps transfer without merchant`() {
        assertEquals(
            TransactionCategory.Transfers,
            CategoryResolver.resolve("RS 1,000 DEBITED BY IMPS P2A TO RAVI", false)
        )
    }

    @Test
    fun `unknown merchant falls back to other`() {
        assertEquals(
            TransactionCategory.Other,
            CategoryResolver.resolve("RS 250 DEBITED TO MERCHANT XYZABC", false)
        )
    }
}
