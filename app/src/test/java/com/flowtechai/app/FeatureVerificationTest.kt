package com.flowtechai.app

import com.flowtechai.app.data.backup.BackupManager
import com.flowtechai.app.data.backup.FlowtechBackupPayload
import com.flowtechai.app.data.db.AccountStatus
import com.flowtechai.app.data.db.FamilyMemberEntity
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.data.db.QuickProfitEntity
import com.flowtechai.app.data.db.VpnSaleEntity
import com.flowtechai.app.domain.DailyLedgerEntry
import com.flowtechai.app.domain.FinanceEngine
import com.flowtechai.app.domain.LedgerItemCategory
import com.flowtechai.app.domain.TimeRangeFilter
import com.flowtechai.app.ui.dashboard.DashboardViewModel
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureVerificationTest {

    @Test
    fun limitedOwnerDoesNotAlterRevenueOrProfitCalculations() {
        val today = 20_000L
        val normalOwner = FamilyOwnerEntity(
            id = 1L,
            ownerEmail = "owner@gmail.com",
            label = "Family 1",
            ownerCost = 100_000L,
            maxSlots = 5,
            createdEpochDay = today,
            isActive = true,
            isLimited = false,
            limitDurationDays = 30,
            limitEndTimestamp = null
        )
        val limitedOwner = normalOwner.copy(
            isLimited = true,
            limitDurationDays = 30,
            limitEndTimestamp = FamilyOwnerEntity.computeLimitEndTimestamp(today, 30)
        )
        val member = FamilyMemberEntity(
            id = 10L,
            ownerId = 1L,
            memberEmail = "member@gmail.com",
            salePrice = 300_000L,
            durationDays = 30,
            startEpochDay = today - 9L,
            status = AccountStatus.ACTIVE,
            invoiceCode = "GM-01"
        )

        val summaryNormal = FinanceEngine.computePeriodSummary(
            filter = TimeRangeFilter.ALL_TIME,
            todayEpochDay = today,
            owners = listOf(normalOwner),
            members = listOf(member),
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )
        val summaryLimited = FinanceEngine.computePeriodSummary(
            filter = TimeRangeFilter.ALL_TIME,
            todayEpochDay = today,
            owners = listOf(limitedOwner),
            members = listOf(member),
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )

        assertEquals(summaryNormal, summaryLimited)

        val ledgerNormal = FinanceEngine.computeDailyLedger(
            targetEpochDay = today,
            owners = listOf(normalOwner),
            members = listOf(member),
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )
        val ledgerLimited = FinanceEngine.computeDailyLedger(
            targetEpochDay = today,
            owners = listOf(limitedOwner),
            members = listOf(member),
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )

        assertEquals(ledgerNormal, ledgerLimited)
    }

    @Test
    fun limitCountdownTransitionsAndOverflowSafety() {
        val startDay = 20_000L
        val endTs = FamilyOwnerEntity.computeLimitEndTimestamp(startDay, 30)
        val owner = FamilyOwnerEntity(
            id = 2L,
            ownerEmail = "limited@gmail.com",
            createdEpochDay = startDay,
            isLimited = true,
            limitDurationDays = 30,
            limitEndTimestamp = endTs
        )

        assertEquals(30L, owner.remainingLimitDays(startDay))
        assertEquals(24L, owner.remainingLimitDays(startDay + 6L))
        assertEquals(1L, owner.remainingLimitDays(startDay + 29L))
        assertEquals(0L, owner.remainingLimitDays(startDay + 30L))
        assertEquals(-3L, owner.remainingLimitDays(startDay + 33L))

        val cleared = owner.copy(isLimited = false, limitEndTimestamp = null)
        assertNull(cleared.remainingLimitDays(startDay))

        // Extreme values must never crash with DateTimeException or ArithmeticException
        val extremeTs = FamilyOwnerEntity.computeLimitEndTimestamp(startDay, Int.MAX_VALUE)
        assertTrue(extremeTs > 0L)
        val zeroDaysTs = FamilyOwnerEntity.computeLimitEndTimestamp(startDay, -10)
        assertTrue(zeroDaysTs > 0L)

        val corruptTimestampOwner = owner.copy(limitEndTimestamp = Long.MAX_VALUE)
        assertNotNull(corruptTimestampOwner.remainingLimitDays(startDay))
    }

    @Test
    fun paginationSlicingHandlesZeroSevenEightAndDeleteLastItem() {
        fun makeEntries(count: Int): List<DailyLedgerEntry> = (1..count).map { idx ->
            DailyLedgerEntry(
                id = "e_$idx",
                title = "Order $idx",
                subtitle = "Sub $idx",
                amount = 10_000L,
                category = LedgerItemCategory.VPN,
                isPositive = true
            )
        }

        // 0 items
        val emptySlice = DashboardViewModel.paginateLedgerEntries(emptyList(), requestedPage = 1)
        assertEquals(1, emptySlice.currentPage)
        assertEquals(1, emptySlice.totalPages)
        assertEquals(0, emptySlice.totalEntries)
        assertTrue(emptySlice.items.isEmpty())

        // Out-of-bounds requested pages on empty list
        val negativeSlice = DashboardViewModel.paginateLedgerEntries(emptyList(), requestedPage = -3)
        assertEquals(1, negativeSlice.currentPage)
        assertTrue(negativeSlice.items.isEmpty())

        // Exactly 7 items -> 1 page
        val sevenItems = makeEntries(7)
        val sevenSlice = DashboardViewModel.paginateLedgerEntries(sevenItems, requestedPage = 1)
        assertEquals(1, sevenSlice.currentPage)
        assertEquals(1, sevenSlice.totalPages)
        assertEquals(7, sevenSlice.items.size)

        // 8 items -> 2 pages (7 on page 1, 1 on page 2)
        val eightItems = makeEntries(8)
        val page1Of2 = DashboardViewModel.paginateLedgerEntries(eightItems, requestedPage = 1)
        val page2Of2 = DashboardViewModel.paginateLedgerEntries(eightItems, requestedPage = 2)
        assertEquals(2, page1Of2.totalPages)
        assertEquals(7, page1Of2.items.size)
        assertEquals("e_1", page1Of2.items.first().id)
        assertEquals("e_7", page1Of2.items.last().id)
        assertEquals(2, page2Of2.currentPage)
        assertEquals(1, page2Of2.items.size)
        assertEquals("e_8", page2Of2.items.first().id)

        // Deleting the last item on page 2 (8 -> 7) while requestedPage is still 2 clamps back to page 1
        val afterDeleteSlice = DashboardViewModel.paginateLedgerEntries(sevenItems, requestedPage = 2)
        assertEquals(1, afterDeleteSlice.currentPage)
        assertEquals(1, afterDeleteSlice.totalPages)
        assertEquals(7, afterDeleteSlice.items.size)
        assertEquals("e_7", afterDeleteSlice.items.last().id)
    }

    @Test
    fun dailyLedgerTotalsIncludeAllEntriesAcrossMultiplePages() {
        val today = 20_100L
        val vpnSales = (1..16).map { i ->
            VpnSaleEntity(
                id = i.toLong(),
                planName = "VPN $i",
                volumeGb = 50,
                salePrice = 100_000L,
                profit = 50_000L,
                saleEpochDay = today,
                invoiceCode = "VPN-$i"
            )
        }
        val quickProfits = listOf(
            QuickProfitEntity(id = 1L, amount = 25_000L, epochDay = today)
        )

        val ledger = FinanceEngine.computeDailyLedger(
            targetEpochDay = today,
            owners = emptyList(),
            members = emptyList(),
            replacementLogs = emptyList(),
            vpnSales = vpnSales,
            customSales = emptyList(),
            expenses = emptyList(),
            quickProfits = quickProfits
        )

        assertEquals(7, DashboardViewModel.LEDGER_PAGE_SIZE)
        assertEquals(17, ledger.entries.size)

        val slice1 = DashboardViewModel.paginateLedgerEntries(ledger.entries, 1)
        val slice2 = DashboardViewModel.paginateLedgerEntries(ledger.entries, 2)
        val slice3 = DashboardViewModel.paginateLedgerEntries(ledger.entries, 3)

        assertEquals(3, slice1.totalPages)
        assertEquals(7, slice1.items.size)
        assertEquals(7, slice2.items.size)
        assertEquals(3, slice3.items.size)

        // Totals must reflect ALL 17 entries, NOT just the 7 visible on page 1
        assertEquals(16L * 50_000L + 25_000L, ledger.totalIncome)
        assertEquals(16L * 50_000L + 25_000L, ledger.netDayIncome)
    }

    @Test
    fun legacyJsonBackupRestoresSafelyWithNullAndMissingFields() {
        val legacyBackupJson = """
            {
              "version": 1,
              "appName": "Flowtechai",
              "exportedJalaliDate": "1404/01/01",
              "familyOwners": [
                null,
                {
                  "id": 5,
                  "ownerEmail": "old@gmail.com",
                  "ownerCost": -50,
                  "maxSlots": 0,
                  "createdEpochDay": 19900,
                  "isActive": true
                },
                {
                  "id": 6,
                  "ownerEmail": "   ",
                  "createdEpochDay": 19900,
                  "isActive": true
                },
                {
                  "id": 7,
                  "ownerEmail": "limited@gmail.com",
                  "label": null,
                  "notes": null,
                  "maxSlots": 5,
                  "createdEpochDay": 19900,
                  "isActive": true,
                  "isLimited": true,
                  "limitDurationDays": 0,
                  "limitEndTimestamp": 1767225600000
                }
              ]
            }
        """.trimIndent()

        val payload = Gson().fromJson(legacyBackupJson, FlowtechBackupPayload::class.java)
        val sanitized = BackupManager.sanitizeRestoredOwners(payload.familyOwners)

        assertEquals(2, sanitized.size)

        val legacyOwner = sanitized[0]
        assertEquals("old@gmail.com", legacyOwner.ownerEmail)
        assertEquals("", legacyOwner.label)
        assertEquals("", legacyOwner.notes)
        assertEquals(0L, legacyOwner.ownerCost)
        assertEquals(5, legacyOwner.maxSlots)
        assertFalse(legacyOwner.isLimited)
        assertEquals(30, legacyOwner.limitDurationDays)
        assertNull(legacyOwner.limitEndTimestamp)
        assertTrue(legacyOwner.isActive)

        val limitedOwner = sanitized[1]
        assertEquals("limited@gmail.com", limitedOwner.ownerEmail)
        assertEquals("", limitedOwner.label)
        assertEquals("", limitedOwner.notes)
        assertTrue(limitedOwner.isLimited)
        assertEquals(30, limitedOwner.limitDurationDays)
        assertEquals(1767225600000L, limitedOwner.limitEndTimestamp)
    }

    @Test
    fun legacyBackupSanitizesAllTablesAgainstGsonNulls() {
        val sparseLegacyJson = """
            {
              "version": 1,
              "appName": "Flowtechai",
              "exportedJalaliDate": null,
              "familyMembers": [
                null,
                {
                  "id": 10,
                  "ownerId": 1,
                  "memberEmail": "member@gmail.com",
                  "salePrice": 290000,
                  "startEpochDay": 20000,
                  "status": null,
                  "invoiceCode": null,
                  "notes": null,
                  "customerName": null,
                  "customerTelegramId": null
                }
              ],
              "vpnSales": [
                null,
                {
                  "id": 20,
                  "planName": null,
                  "volumeGb": 0,
                  "salePrice": 140000,
                  "profit": 70000,
                  "saleEpochDay": 20000,
                  "invoiceCode": null,
                  "notes": null
                }
              ],
              "customSales": [
                null,
                {
                  "id": 30,
                  "productId": 2,
                  "productName": "ChatGPT",
                  "revenueModel": null,
                  "status": null,
                  "salePrice": 500000,
                  "profit": 150000,
                  "saleEpochDay": 20000,
                  "invoiceCode": null
                }
              ],
              "expenses": [
                null,
                {
                  "id": 40,
                  "title": "Server",
                  "category": null,
                  "amount": 100000,
                  "epochDay": 20000,
                  "notes": null
                },
                {
                  "id": 41,
                  "title": "Invalid zero",
                  "amount": 0,
                  "epochDay": 20000
                }
              ],
              "quickProfits": [
                null,
                {
                  "id": 50,
                  "amount": 50000,
                  "epochDay": 20000
                },
                {
                  "id": 51,
                  "amount": -10,
                  "epochDay": 20000
                }
              ]
            }
        """.trimIndent()

        val payload = Gson().fromJson(sparseLegacyJson, FlowtechBackupPayload::class.java)
        val members = BackupManager.sanitizeRestoredMembers(payload.familyMembers, 20_000L)
        val vpnSales = BackupManager.sanitizeRestoredVpnSales(payload.vpnSales, 20_000L)
        val customSales = BackupManager.sanitizeRestoredCustomSales(payload.customSales, 20_000L)
        val expenses = BackupManager.sanitizeRestoredExpenses(payload.expenses, 20_000L)
        val quickProfits = BackupManager.sanitizeRestoredQuickProfits(payload.quickProfits, 20_000L)

        assertEquals(1, members.size)
        assertEquals(AccountStatus.ACTIVE, members[0].status)
        assertEquals("", members[0].notes)
        assertTrue(members[0].invoiceCode.isNotBlank())

        assertEquals(1, vpnSales.size)
        assertTrue(vpnSales[0].planName.isNotBlank())
        assertEquals(30, vpnSales[0].volumeGb)
        assertTrue(vpnSales[0].invoiceCode.isNotBlank())

        assertEquals(1, customSales.size)
        assertEquals(AccountStatus.ACTIVE, customSales[0].status)
        assertTrue(customSales[0].invoiceCode.isNotBlank())

        assertEquals(1, expenses.size)
        assertEquals("سایر", expenses[0].category)

        assertEquals(1, quickProfits.size)
        assertEquals(50_000L, quickProfits[0].amount)
    }
}
