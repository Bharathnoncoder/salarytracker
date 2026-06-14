package com.salarytracker.pro.domain.service

import com.salarytracker.pro.domain.model.ExpenseCategory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseCategorizationService @Inject constructor() {

    fun categorize(description: String): String {
        val lower = description.lowercase()
        return KEYWORD_MAP.entries
            .firstOrNull { (keywords, _) -> keywords.any { lower.contains(it) } }
            ?.value?.name
            ?: ExpenseCategory.CUSTOM.name
    }

    companion object {
        val KEYWORD_MAP: Map<List<String>, ExpenseCategory> = mapOf(
            listOf(
                "swiggy", "zomato", "uber eats", "domino", "pizza", "kfc", "mcdonalds",
                "blinkit", "dunzo", "bigbasket", "zepto", "grofer", "restaurant",
                "cafe", "dining", "food"
            ) to ExpenseCategory.FOOD,

            listOf(
                "uber", "ola", "rapido", "petrol", "fuel", "diesel",
                "nayara", "bpcl", "hpcl", "indian oil", "irctc", "railway",
                "metro", "makemytrip", "goibibo", "indigo", "vistara",
                "airport", "toll", "fastag", "redbus"
            ) to ExpenseCategory.TRAVEL,

            listOf(
                "amazon", "flipkart", "myntra", "ajio", "snapdeal",
                "meesho", "nykaa", "tatacliq", "reliance retail", "dmart",
                "big bazaar", "croma", "vijay sales"
            ) to ExpenseCategory.SHOPPING,

            listOf(
                "netflix", "spotify", "hotstar", "prime video", "zee5",
                "sony liv", "bookmyshow", "pvr", "inox", "youtube premium",
                "gaming", "steam", "playstation"
            ) to ExpenseCategory.ENTERTAINMENT,

            listOf(
                "apollo", "medplus", "pharmeasy", "1mg", "netmeds",
                "hospital", "clinic", "doctor", "health", "pharmacy",
                "diagnostic", "path lab", "medic", "aster", "fortis", "max hospital"
            ) to ExpenseCategory.HEALTH,

            listOf(
                "lic", "life insurance", "term plan", "hdfc life",
                "icici pru", "bajaj allianz", "tata aia", "star health",
                "max bupa", "mediclaim", "insurance premium", "general insurance"
            ) to ExpenseCategory.INSURANCE,

            listOf(
                "school fee", "college fee", "byju", "vedantu",
                "unacademy", "coursera", "udemy", "tuition", "education fee",
                "university", "institute fee"
            ) to ExpenseCategory.EDUCATION,

            listOf(
                "electricity", "bescom", "tata power", "adani electricity",
                "water bill", "gas", "indane", "hp gas", "broadband",
                "airtel", "jio", "vi ", " vi/", "bsnl", "recharge",
                "mobile bill", "wifi", "internet"
            ) to ExpenseCategory.UTILITIES,

            listOf(
                "rent", "maintenance", "society", "housing loan emi",
                "flat rent", "house rent"
            ) to ExpenseCategory.RENT,

            listOf(
                "mutual fund", "mf sip", "sip", "groww", "zerodha",
                "upstox", "coin", "kuvera", "nps", "ppf", "ipo",
                "nse", "bse", "demat", "smallcase", "wealthdesk"
            ) to ExpenseCategory.INVESTMENTS
        )
    }
}
