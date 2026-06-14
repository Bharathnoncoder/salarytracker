package com.salarytracker.pro.domain.service

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ExpenseCategorizationServiceTest {

    private lateinit var service: ExpenseCategorizationService

    @Before
    fun setup() {
        service = ExpenseCategorizationService()
    }

    @Test
    fun `Swiggy maps to FOOD`() = assertEquals("FOOD", service.categorize("SWIGGY ORDER #12345"))

    @Test
    fun `Zomato maps to FOOD`() = assertEquals("FOOD", service.categorize("Payment to ZOMATO"))

    @Test
    fun `Uber maps to TRAVEL`() = assertEquals("TRAVEL", service.categorize("UBER TRIP 4KM"))

    @Test
    fun `Petrol maps to TRAVEL`() = assertEquals("TRAVEL", service.categorize("PETROL BUNK PAYMENT"))

    @Test
    fun `Fuel maps to TRAVEL`() = assertEquals("TRAVEL", service.categorize("FUEL STATION INDIA OIL"))

    @Test
    fun `Amazon maps to SHOPPING`() = assertEquals("SHOPPING", service.categorize("AMAZON MARKETPLACE PURCHASE"))

    @Test
    fun `Flipkart maps to SHOPPING`() = assertEquals("SHOPPING", service.categorize("FLIPKART INTERNET PVT"))

    @Test
    fun `Netflix maps to ENTERTAINMENT`() = assertEquals("ENTERTAINMENT", service.categorize("NETFLIX SUBSCRIPTION"))

    @Test
    fun `Apollo maps to HEALTH`() = assertEquals("HEALTH", service.categorize("APOLLO PHARMACY BANGALORE"))

    @Test
    fun `Airtel maps to UTILITIES`() = assertEquals("UTILITIES", service.categorize("AIRTEL BROADBAND BILL"))

    @Test
    fun `Rent maps to RENT`() = assertEquals("RENT", service.categorize("RENT PAYMENT LANDLORD"))

    @Test
    fun `Groww maps to INVESTMENTS`() = assertEquals("INVESTMENTS", service.categorize("GROWW MUTUAL FUND SIP"))

    @Test
    fun `Unrecognized maps to CUSTOM`() = assertEquals("CUSTOM", service.categorize("NEFT TRF FROM AXIS BANK"))

    @Test
    fun `categorize is case insensitive`() {
        assertEquals("FOOD", service.categorize("swiggy order"))
        assertEquals("FOOD", service.categorize("SWIGGY ORDER"))
        assertEquals("FOOD", service.categorize("Swiggy Order"))
    }

    @Test
    fun `LIC maps to INSURANCE`() = assertEquals("INSURANCE", service.categorize("LIC PREMIUM PAYMENT"))

    @Test
    fun `categorize empty string maps to CUSTOM`() = assertEquals("CUSTOM", service.categorize(""))
}
