package com.example.myapplication.data.sms

enum class TransactionCategory(val displayName: String) {
    Investments("Investments"),
    Groceries("Groceries"),
    FoodDrinks("Food & Drinks"),
    Shopping("Shopping"),
    Travel("Travel & Fuel"),
    Bills("Bills & Recharge"),
    Entertainment("Entertainment"),
    Health("Health"),
    Education("Education"),
    Rent("Rent"),
    Cash("Cash"),
    Transfers("Transfers"),
    Income("Income"),
    Other("Other")
}

object CategoryResolver {

    private val rules: List<Pair<TransactionCategory, List<String>>> = listOf(
        TransactionCategory.Investments to listOf(
            "ZERODHA", "COIN", "GROWW", "UPSTOX", "ANGELONE", "ANGEL ONE",
            "SMALLCASE", "INDMONEY", "ICCL", "MUTUALFUND", "MUTUAL FUND",
            "SIP", "CAMS", "KFINTECH", "KFIN",
            "FIXED DEPOSIT", "RECURRING DEPOSIT", " FD ", "FDS ", "FD BOOKED",
            "FD CREATED", "FD OPENED", "MATURITY",
            // FD bookers / small-finance banks & NBFCs that hold deposits
            "SURYODAY", "STABLE MONEY", "EQUITAS", "AU SMALL", "AU FINANCE",
            "UJJIVAN", "JANA SMALL", "ESAF", "UNITY SMALL", "SHRIRAM",
            "BAJAJ FINSERV", "BAJAJ FINANCE", "NORTH EAST SMALL", "FINCARE",
            "UTKARSH", "CAPITAL SMALL"
        ),
        TransactionCategory.Groceries to listOf(
            "BLINKIT", "ZEPTO", "BIGBASKET", "DMART", "GROCERY", "INSTAMART",
            "JIOMART", "JIO MART", "KIRANA", "BBNOW"
        ),
        TransactionCategory.FoodDrinks to listOf(
            "SWIGGY", "ZOMATO", "DOMINO", "PIZZA", "KFC", "MCDONALD", "MCD ",
            "RESTAURANT", "CAFE", "EATFIT", "FOOD", "DUNZO", "BURGER", "CHAI"
        ),
        TransactionCategory.Shopping to listOf(
            "AMAZON", "AMZN", "FLIPKART", "MYNTRA", "AJIO", "MEESHO", "NYKAA",
            "SHOP", "MALL", "DECATHLON", "IKEA", "TATA CLIQ", "PURPLLE"
        ),
        TransactionCategory.Travel to listOf(
            "UBER", "OLA", "RAPIDO", "IRCTC", "RAILWAY", "MAKEMYTRIP", "GOIBIBO",
            "REDBUS", "INDIGO", "SPICEJET", "VISTARA", "AIR INDIA", "METRO",
            "PETROL", "FUEL", "HPCL", "IOCL", "BPCL", "INDIAN OIL", "TOLL",
            "FASTAG", "PARKING", "YULU", "BOUNCE", "ZOOMCAR"
        ),
        TransactionCategory.Bills to listOf(
            "ELECTRICITY", "POWER BILL", "WATER BILL", "GAS BILL", "BROADBAND",
            "ACT FIBERNET", "AIRTEL", "JIO ", "VODAFONE", " VI ", "BSNL",
            "RECHARGE", "DTH", "TATAPLAY", "TATA PLAY", "BILL PAYMENT", "PREPAID"
        ),
        TransactionCategory.Entertainment to listOf(
            "NETFLIX", "PRIME VIDEO", "HOTSTAR", "JIOCINEMA", "SPOTIFY",
            "YOUTUBE", "ZEE5", "SONYLIV", "BOOKMYSHOW", "PVR", "GAANA",
            "JIOSAAVN", "DISNEY"
        ),
        TransactionCategory.Health to listOf(
            "PHARMEASY", "1MG", "APOLLO", "PRACTO", "HOSPITAL", "PHARMACY",
            "NETMEDS", "CLINIC", "DIAGNOSTIC", "LAB TEST", "INSURANCE"
        ),
        TransactionCategory.Education to listOf(
            "UDEMY", "COURSERA", "BYJU", "UNACADEMY", "SCHOOL", "COLLEGE",
            "TUITION", "EXAM FEE", "VEDANTU", "PW ", "PHYSICSWALLAH"
        ),
        TransactionCategory.Rent to listOf(
            "RENT", "NOBROKER", "STAYVISTA", "OYO "
        ),
        TransactionCategory.Cash to listOf(
            "ATM WDL", "ATM CASH", "CASH WITHDRAWAL", "WITHDRAWN AT ATM", "ATM "
        ),
        TransactionCategory.Income to listOf(
            "SALARY", "PAYROLL", "SALCR", "INTEREST CREDIT", "DIVIDEND", "CASHBACK"
        )
    )

    private val transferMarkers = listOf("IMPS", "NEFT", "RTGS", "P2A", "/UPI/")

    fun resolve(normalizedBody: String, isCredit: Boolean): TransactionCategory {
        for ((category, keywords) in rules) {
            if (keywords.any { normalizedBody.contains(it) }) return category
        }
        if (isCredit) return TransactionCategory.Income
        if (transferMarkers.any { normalizedBody.contains(it) }) {
            return TransactionCategory.Transfers
        }
        return TransactionCategory.Other
    }

    /**
     * Entity tokens present in the body (provider names like SURYODAY, product terms
     * like FIXED DEPOSIT). Two messages sharing a token very likely describe the same
     * money movement seen from two sides - e.g. the bank's debit SMS naming the FD
     * counterparty, and the broker's booking confirmation.
     */
    fun extractLinkKeys(normalizedBody: String): Set<String> = buildSet {
        for ((_, keywords) in rules) {
            for (keyword in keywords) {
                if (normalizedBody.contains(keyword)) add(keyword.trim().lowercase())
            }
        }
    }
}
