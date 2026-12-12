package com.flowtechai.app

import com.flowtechai.app.data.db.AccountStatus
import com.flowtechai.app.data.db.CustomSaleEntity
import com.flowtechai.app.data.db.ExpenseEntity
import com.flowtechai.app.data.db.FamilyMemberEntity
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.data.db.ReplacementLogEntity
import com.flowtechai.app.data.db.RevenueModel
import com.flowtechai.app.data.db.VpnSaleEntity
import com.flowtechai.app.domain.FinanceEngine
import com.flowtechai.app.domain.TimeRangeFilter
import com.flowtechai.app.util.JalaliCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceAndJalaliTest {

    @Test
    fun jalaliRoundTripAndLeapYearsAreExact() {
        // ۲۱ آذر ۱۴۰۴ = ۱۲ دسامبر ۲۰۲۵
        val epoch = JalaliCalendar.jalaliToEpochDay(1404, 9, 21)
        val back = JalaliCalendar.epochDayToJalali(epoch)
        assertEquals(1404, back.year)
        assertEquals(9, back.month)
        assertEquals(21, back.day)

        // بررسی کبیسه بودن ۱۴۰۳ (اسفند ۳۰ روزه) و عادی بودن ۱۴۰۴ (اسفند ۲۹ روزه)
        assertTrue(JalaliCalendar.isJalaliLeapYear(1403))
        assertEquals(30, JalaliCalendar.daysInJalaliMonth(1403, 12))
        assertFalse(JalaliCalendar.isJalaliLeapYear(1404))
        assertEquals(29, JalaliCalendar.daysInJalaliMonth(1404, 12))
    }

    @Test
    fun geminiDailyAccrualStopsAfterExpiryAndSumsExactly() {
        val start = JalaliCalendar.jalaliToEpochDay(1404, 9, 1)
        val member = FamilyMemberEntity(
            id = 1L,
            ownerId = 1L,
            memberEmail = "ali@gmail.com",
            salePrice = 300_000L,
            durationDays = 30,
            startEpochDay = start,
            invoiceCode = "GM-040901-0001"
        )

        // روز اول تا سی‌ام: دقیقاً روزی ۱۰,۰۰۰ تومان
        assertEquals(10_000L, FinanceEngine.memberEarningOnDay(member, start))
        assertEquals(10_000L, FinanceEngine.memberEarningOnDay(member, start + 29))
        // روز سی‌ویکم (بعد از انقضا): دقیقاً ۰ تومان
        assertEquals(0L, FinanceEngine.memberEarningOnDay(member, start + 30))
        // مجموع تجمعی پس از پایان دوره: دقیقاً ۳۰۰,۰۰۰ تومان
        assertEquals(300_000L, FinanceEngine.memberAccruedUpTo(member, start + 40))

        // بررسی اعداد بخش‌ناپذیر (مثلاً ۱۰۰,۰۰۰ تومان در ۳۰ روز) بدون خطای گرد کردن
        val oddMember = member.copy(salePrice = 100_000L, durationDays = 30)
        val sumOfDays = (0L until 30L).sumOf { FinanceEngine.memberEarningOnDay(oddMember, start + it) }
        assertEquals(100_000L, sumOfDays)
    }

    @Test
    fun partialAndFullRefundsComputeAccurateRealizedRevenue() {
        val start = JalaliCalendar.jalaliToEpochDay(1404, 9, 1)
        val today = start + 15

        // سناریو ۱: مشتری ۱۰ روز استفاده کرده (۱۰۰ هزار محقق‌شده) و روز ۱۱ام ۲۰۰ هزار تومانِ باقی‌مانده عودت داده شده
        val partialRefundMember = FamilyMemberEntity(
            id = 1L,
            ownerId = 1L,
            memberEmail = "partial@gmail.com",
            salePrice = 300_000L,
            durationDays = 30,
            startEpochDay = start,
            status = AccountStatus.REFUNDED,
            stoppedEpochDay = start + 10,
            refundAmount = 200_000L,
            invoiceCode = "GM-1"
        )

        val summaryPartial = FinanceEngine.computePeriodSummary(
            filter = TimeRangeFilter.ALL_TIME,
            todayEpochDay = today,
            owners = emptyList(),
            members = listOf(partialRefundMember),
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )
        assertEquals(100_000L, summaryPartial.geminiRealized)
        assertEquals(100_000L, summaryPartial.geminiPotential)
        assertEquals(0L, FinanceEngine.memberEarningOnDay(partialRefundMember, start + 10))

        // سناریو ۲: عودت کامل ۳۰۰,۰۰۰ تومان در روز ۱۱ام -> درآمد محقق‌شده باید دقیقاً ۰ شود
        val fullRefundMember = partialRefundMember.copy(refundAmount = 300_000L)
        val summaryFull = FinanceEngine.computePeriodSummary(
            filter = TimeRangeFilter.ALL_TIME,
            todayEpochDay = today,
            owners = emptyList(),
            members = listOf(fullRefundMember),
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )
        assertEquals(0L, summaryFull.geminiRealized)
        assertEquals(0L, summaryFull.geminiPotential)
    }

    @Test
    fun vpnInstantProfitAndExpensesReflectInNetProfit() {
        val today = JalaliCalendar.jalaliToEpochDay(1404, 9, 21)
        val owner = FamilyOwnerEntity(
            id = 1L,
            ownerEmail = "owner@gmail.com",
            ownerCost = 50_000L,
            createdEpochDay = today
        )
        val vpnSale = VpnSaleEntity(
            id = 1L,
            planName = "فیلترشکن ۵۰ گیگ",
            volumeGb = 50,
            salePrice = 210_000L,
            profit = 105_000L,
            saleEpochDay = today,
            invoiceCode = "VP-1"
        )
        val customInstant = CustomSaleEntity(
            id = 1L,
            productId = 1L,
            productName = "تلگرام پرمیوم",
            revenueModel = RevenueModel.INSTANT,
            salePrice = 400_000L,
            profit = 95_000L,
            saleEpochDay = today,
            invoiceCode = "PR-1"
        )
        val expense = ExpenseEntity(
            id = 1L,
            title = "سرور",
            category = "سرور و پنل",
            amount = 30_000L,
            epochDay = today
        )
        val repLog = ReplacementLogEntity(
            id = 1L,
            memberId = 1L,
            memberEmail = "m@gmail.com",
            oldOwnerId = 1L,
            oldOwnerEmail = "o1@gmail.com",
            newOwnerId = 2L,
            newOwnerEmail = "o2@gmail.com",
            replacedEpochDay = today,
            replacementCost = 20_000L
        )

        val summaryToday = FinanceEngine.computePeriodSummary(
            filter = TimeRangeFilter.TODAY,
            todayEpochDay = today,
            owners = listOf(owner),
            members = emptyList(),
            replacementLogs = listOf(repLog),
            vpnSales = listOf(vpnSale),
            customSales = listOf(customInstant),
            expenses = listOf(expense)
        )

        // درآمد امروز = ۱۰۵,۰۰۰ (VPN) + ۹۵,۰۰۰ (محصول) = ۲۰۰,۰۰۰
        assertEquals(200_000L, summaryToday.realizedTotal)
        // هزینه‌های امروز = ۵۰,۰۰۰ (Owner) + ۳۰,۰۰۰ (هزینه) + ۲۰,۰۰۰ (گارانتی) = ۱۰۰,۰۰۰
        assertEquals(100_000L, summaryToday.totalCostsAndExpenses)
        // سود خالص واقعی = ۱۰۰,۰۰۰
        assertEquals(100_000L, summaryToday.netProfit)

        // فردا: فیلترشکن سود آنی است پس نباید در درآمد فردا بیاید
        val ledgerTomorrow = FinanceEngine.computeDailyLedger(
            targetEpochDay = today + 1,
            owners = listOf(owner),
            members = emptyList(),
            replacementLogs = listOf(repLog),
            vpnSales = listOf(vpnSale),
            customSales = listOf(customInstant),
            expenses = listOf(expense)
        )
        assertEquals(0L, ledgerTomorrow.vpnIncome)
        assertEquals(0L, ledgerTomorrow.totalIncome)
    }
}
