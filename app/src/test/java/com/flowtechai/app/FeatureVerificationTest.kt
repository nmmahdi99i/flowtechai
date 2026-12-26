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
import com.flowtechai.app.domain.GmailHealthAction
import com.flowtechai.app.domain.GmailHealthEngine
import com.flowtechai.app.domain.LedgerItemCategory
import com.flowtechai.app.domain.MemberRemovalReason
import com.flowtechai.app.domain.NextScoreDrop
import com.flowtechai.app.domain.OwnerFilterTab
import com.flowtechai.app.domain.OwnerScoreEvent
import com.flowtechai.app.domain.ScoreEventReason
import com.flowtechai.app.domain.TimeRangeFilter
import com.flowtechai.app.ui.dashboard.DashboardViewModel
import com.flowtechai.app.ui.gemini.GeminiViewModel
import com.flowtechai.app.ui.gemini.MemberUiModel
import com.flowtechai.app.ui.gemini.OwnerWithSlots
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

    @Test
    fun suspendedEmptySlotsSeparateLimitedOwnersWithoutAlteringFinances() {
        val today = 20_200L

        fun makeMemberUi(id: Long, ownerId: Long, ownerEmail: String): MemberUiModel {
            val entity = FamilyMemberEntity(
                id = id,
                ownerId = ownerId,
                memberEmail = "m$id@gmail.com",
                salePrice = 300_000L,
                durationDays = 30,
                startEpochDay = today - 5L,
                status = AccountStatus.ACTIVE,
                invoiceCode = "GM-$id"
            )
            return MemberUiModel(
                member = entity,
                ownerEmail = ownerEmail,
                ownerLabel = "",
                remainingDays = entity.endEpochDay - today,
                isActiveToday = true,
                isExpired = false,
                isExpiringSoon = false,
                accruedSoFar = FinanceEngine.memberAccruedUpTo(entity, today),
                dailyRateToday = FinanceEngine.memberEarningOnDay(entity, today),
                replacementCount = 0
            )
        }

        // Owner 1 (non-limited, active): 5 slots, 2 active -> 3 available empty
        val ownerNormal = FamilyOwnerEntity(
            id = 1L,
            ownerEmail = "normal@gmail.com",
            maxSlots = 5,
            createdEpochDay = today - 10L,
            isActive = true,
            isLimited = false
        )
        // Owner 2 (limited, active, countdown expired <= 0 -> still suspended until cleared): 5 slots, 1 active -> 4 suspended empty
        val ownerLimited = FamilyOwnerEntity(
            id = 2L,
            ownerEmail = "limited@gmail.com",
            maxSlots = 5,
            createdEpochDay = today - 40L,
            isActive = true,
            isLimited = true,
            limitDurationDays = 30,
            limitEndTimestamp = FamilyOwnerEntity.computeLimitEndTimestamp(today - 35L, 30)
        )
        // Owner 3 (limited, over-capacity): 2 slots, 3 active -> 0 suspended empty (never negative)
        val ownerOverCap = FamilyOwnerEntity(
            id = 3L,
            ownerEmail = "overcap@gmail.com",
            maxSlots = 2,
            createdEpochDay = today - 10L,
            isActive = true,
            isLimited = true,
            limitDurationDays = 30,
            limitEndTimestamp = FamilyOwnerEntity.computeLimitEndTimestamp(today, 30)
        )
        // Owner 4 (inactive archived limited owner): 5 slots, 0 active -> 0 available, 0 suspended
        val ownerArchived = FamilyOwnerEntity(
            id = 4L,
            ownerEmail = "archived@gmail.com",
            maxSlots = 5,
            createdEpochDay = today - 50L,
            isActive = false,
            isLimited = true
        )

        val normalMembers = listOf(makeMemberUi(1, 1, ownerNormal.ownerEmail), makeMemberUi(2, 1, ownerNormal.ownerEmail))
        val limitedMembers = listOf(makeMemberUi(3, 2, ownerLimited.ownerEmail))
        val overCapMembers = listOf(
            makeMemberUi(4, 3, ownerOverCap.ownerEmail),
            makeMemberUi(5, 3, ownerOverCap.ownerEmail),
            makeMemberUi(6, 3, ownerOverCap.ownerEmail)
        )
        val allMembersUi = normalMembers + limitedMembers + overCapMembers

        val cardsWhenLimited = listOf(
            OwnerWithSlots(ownerNormal, normalMembers, emptyList(), ownerNormal.remainingLimitDays(today)),
            OwnerWithSlots(ownerLimited, limitedMembers, emptyList(), ownerLimited.remainingLimitDays(today)),
            OwnerWithSlots(ownerOverCap, overCapMembers, emptyList(), ownerOverCap.remainingLimitDays(today)),
            OwnerWithSlots(ownerArchived, emptyList(), emptyList(), ownerArchived.remainingLimitDays(today))
        )

        val summaryLimited = GeminiViewModel.computeSlotSummary(cardsWhenLimited, allMembersUi)
        assertEquals(6, summaryLimited.activeMembersCount)
        assertEquals(3, summaryLimited.availableFreeSlots)
        assertEquals(4, summaryLimited.suspendedFreeSlots) // 4 from ownerLimited + 0 from overCap + 0 from archived

        // Clearing limit on ownerLimited immediately moves its 4 empty slots from معلق -> اسلات خالی
        val ownerLimitedCleared = ownerLimited.copy(isLimited = false, limitEndTimestamp = null)
        val cardsAfterClear = listOf(
            OwnerWithSlots(ownerNormal, normalMembers, emptyList(), null),
            OwnerWithSlots(ownerLimitedCleared, limitedMembers, emptyList(), null),
            OwnerWithSlots(ownerOverCap, overCapMembers, emptyList(), ownerOverCap.remainingLimitDays(today)),
            OwnerWithSlots(ownerArchived, emptyList(), emptyList(), ownerArchived.remainingLimitDays(today))
        )

        val summaryCleared = GeminiViewModel.computeSlotSummary(cardsAfterClear, allMembersUi)
        assertEquals(6, summaryCleared.activeMembersCount)
        assertEquals(7, summaryCleared.availableFreeSlots)
        assertEquals(0, summaryCleared.suspendedFreeSlots)

        // Financial totals must be 100% identical before & after toggling limit
        val memberEntities = allMembersUi.map { it.member }
        val financeBefore = FinanceEngine.computePeriodSummary(
            filter = TimeRangeFilter.ALL_TIME,
            todayEpochDay = today,
            owners = listOf(ownerNormal, ownerLimited, ownerOverCap, ownerArchived),
            members = memberEntities,
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )
        val financeAfter = FinanceEngine.computePeriodSummary(
            filter = TimeRangeFilter.ALL_TIME,
            todayEpochDay = today,
            owners = listOf(ownerNormal, ownerLimitedCleared, ownerOverCap, ownerArchived),
            members = memberEntities,
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )
        assertEquals(financeBefore, financeAfter)
    }

    @Test
    fun allFourCooldownDurationsDecrementDailyAndEffectiveMaxPicksDominantReason() {
        val day0 = 20_300L
        val base = FamilyOwnerEntity(
            id = 100L,
            ownerEmail = "cooldown@gmail.com",
            createdEpochDay = day0 - 30L
        )

        // 1. Invite cooldown: 3 -> 2 -> 1 -> 0
        val afterInvite = GmailHealthEngine.recordAction(base, GmailHealthAction.SUCCESSFUL_ADD, day0)
        assertEquals(3, GmailHealthEngine.evaluate(afterInvite, day0).inviteGapDays)
        assertEquals(2, GmailHealthEngine.evaluate(afterInvite, day0 + 1L).inviteGapDays)
        assertEquals(1, GmailHealthEngine.evaluate(afterInvite, day0 + 2L).inviteGapDays)
        assertEquals(0, GmailHealthEngine.evaluate(afterInvite, day0 + 3L).inviteGapDays)
        assertEquals(0, GmailHealthEngine.evaluate(afterInvite, day0 + 10L).inviteGapDays)

        // 2. Admin removal cooldown: 10-day remove gap AND 7-day remove-to-add gap
        val afterRemove = GmailHealthEngine.recordAction(base, GmailHealthAction.ADMIN_REMOVAL, day0)
        val remDay0 = GmailHealthEngine.evaluate(afterRemove, day0)
        assertEquals(10, remDay0.removeGapDays)
        assertEquals(7, remDay0.removeToAddGapDays)
        assertEquals(7, remDay0.effectiveAddCooldownDays)
        assertEquals("بعد از حذف", remDay0.effectiveAddCooldownReason)

        val remDay1 = GmailHealthEngine.evaluate(afterRemove, day0 + 1L)
        assertEquals(9, remDay1.removeGapDays)
        assertEquals(6, remDay1.removeToAddGapDays)

        val remDay7 = GmailHealthEngine.evaluate(afterRemove, day0 + 7L)
        assertEquals(3, remDay7.removeGapDays)
        assertEquals(0, remDay7.removeToAddGapDays)
        assertEquals(0, remDay7.effectiveAddCooldownDays)
        assertTrue(remDay7.hasRemoveCooldown)
        assertFalse(remDay7.hasAddCooldown)

        val remDay10 = GmailHealthEngine.evaluate(afterRemove, day0 + 10L)
        assertEquals(0, remDay10.removeGapDays)
        assertEquals(0, remDay10.removeToAddGapDays)

        // 3. Failed invite cooldown: 5 -> 4 -> ... -> 0
        val afterFailed = GmailHealthEngine.recordAction(base, GmailHealthAction.FAILED_INVITE, day0)
        assertEquals(5, GmailHealthEngine.evaluate(afterFailed, day0).failedInviteGapDays)
        assertEquals(4, GmailHealthEngine.evaluate(afterFailed, day0 + 1L).failedInviteGapDays)
        assertEquals(1, GmailHealthEngine.evaluate(afterFailed, day0 + 4L).failedInviteGapDays)
        assertEquals(0, GmailHealthEngine.evaluate(afterFailed, day0 + 5L).failedInviteGapDays)

        // 4. Overlapping cooldowns: effectiveAddCooldownDays picks max and dominant reason
        val overlap = base.copy(
            lastInviteEpochDay = day0,        // 3 days left on day0
            lastFailedInviteEpochDay = day0,  // 5 days left on day0
            lastRemoveEpochDay = day0 - 1L    // 6 days add-gap left on day0, 9 days remove-gap
        )
        val snapOverlap = GmailHealthEngine.evaluate(overlap, day0)
        assertEquals(3, snapOverlap.inviteGapDays)
        assertEquals(5, snapOverlap.failedInviteGapDays)
        assertEquals(6, snapOverlap.removeToAddGapDays)
        assertEquals(9, snapOverlap.removeGapDays)
        assertEquals(6, snapOverlap.effectiveAddCooldownDays)
        assertEquals("بعد از حذف", snapOverlap.effectiveAddCooldownReason)
        assertEquals(3, snapOverlap.activeAddCooldownDetails.size)

        // When failed invite is the longest (5d vs 3d invite vs 2d remove-to-add)
        val failedDominant = base.copy(
            lastInviteEpochDay = day0,        // 3d
            lastFailedInviteEpochDay = day0,  // 5d
            lastRemoveEpochDay = day0 - 5L    // 2d add, 5d remove
        )
        val snapFailedDom = GmailHealthEngine.evaluate(failedDominant, day0)
        assertEquals(5, snapFailedDom.effectiveAddCooldownDays)
        assertEquals("بعد از دعوت ناموفق", snapFailedDom.effectiveAddCooldownReason)
    }

    @Test
    fun scoringActionsTriggerAutoRestAtTenWithoutFlaggingOrAlteringFinancesOrSuspendedSlots() {
        val today = 20_400L
        val owner0 = FamilyOwnerEntity(
            id = 11L,
            ownerEmail = "health@gmail.com",
            ownerCost = 120_000L,
            maxSlots = 5,
            createdEpochDay = today - 20L,
            isActive = true,
            isLimited = false
        )
        val member = FamilyMemberEntity(
            id = 201L,
            ownerId = 11L,
            memberEmail = "cust@gmail.com",
            salePrice = 300_000L,
            durationDays = 30,
            startEpochDay = today - 5L,
            status = AccountStatus.ACTIVE,
            invoiceCode = "GM-201"
        )

        // +2 successful add -> score 2, not resting
        val s1 = GmailHealthEngine.recordAction(owner0, GmailHealthAction.SUCCESSFUL_ADD, today)
        assertEquals(2, s1.healthScore)
        assertFalse(s1.isResting)
        assertFalse(s1.isLimited)
        assertEquals(today, s1.lastInviteEpochDay)

        // +2 self-leave -> score 4, NOT setting lastRemoveEpochDay
        val s2 = GmailHealthEngine.applyMemberRemovalReason(s1, MemberRemovalReason.MEMBER_SELF_LEAVE, today)
        assertEquals(4, s2.healthScore)
        assertFalse(s2.isResting)
        assertNull(s2.lastRemoveEpochDay)

        // +3 failed invite -> score 7 (warning zone, still not resting)
        val s3 = GmailHealthEngine.recordAction(s2, GmailHealthAction.FAILED_INVITE, today)
        assertEquals(7, s3.healthScore)
        assertFalse(s3.isResting)
        assertTrue(GmailHealthEngine.evaluate(s3, today).isWarningScore)
        assertEquals(today, s3.lastFailedInviteEpochDay)

        // +4 admin removal -> score 11 >= 10 -> auto isResting = true, isLimited MUST stay false!
        val s4 = GmailHealthEngine.applyMemberRemovalReason(s3, MemberRemovalReason.ADMIN_REMOVAL, today)
        assertEquals(11, s4.healthScore)
        assertTrue(s4.isResting)
        assertFalse(s4.isLimited)
        assertEquals(today, s4.lastRemoveEpochDay)

        // NO_HEALTH_IMPACT must leave score & cooldowns untouched
        val sNoImpact = GmailHealthEngine.applyMemberRemovalReason(s4, MemberRemovalReason.NO_HEALTH_IMPACT, today + 1L)
        assertEquals(s4, sNoImpact)

        // Financial calculations MUST be 100% identical before & after entering Rest Mode
        val finBefore = FinanceEngine.computePeriodSummary(
            filter = TimeRangeFilter.ALL_TIME,
            todayEpochDay = today,
            owners = listOf(owner0),
            members = listOf(member),
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )
        val finAfterRest = FinanceEngine.computePeriodSummary(
            filter = TimeRangeFilter.ALL_TIME,
            todayEpochDay = today,
            owners = listOf(s4),
            members = listOf(member),
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )
        assertEquals(finBefore, finAfterRest)

        // Resting owner's empty slots MUST stay in اسلات خالی (availableFreeSlots), NOT معلق (suspendedFreeSlots)
        val memberUi = MemberUiModel(
            member = member,
            ownerEmail = s4.ownerEmail,
            ownerLabel = "",
            remainingDays = member.endEpochDay - today,
            isActiveToday = true,
            isExpired = false,
            isExpiringSoon = false,
            accruedSoFar = FinanceEngine.memberAccruedUpTo(member, today),
            dailyRateToday = FinanceEngine.memberEarningOnDay(member, today),
            replacementCount = 0
        )
        val restingCard = OwnerWithSlots(
            owner = s4,
            activeMembers = listOf(memberUi),
            inactiveOrExpiredMembers = emptyList(),
            limitRemainingDays = s4.remainingLimitDays(today),
            health = GmailHealthEngine.evaluate(s4, today)
        )
        val slotSummary = GeminiViewModel.computeSlotSummary(listOf(restingCard), listOf(memberUi))
        assertEquals(1, slotSummary.activeMembersCount)
        assertEquals(4, slotSummary.availableFreeSlots)
        assertEquals(0, slotSummary.suspendedFreeSlots)
    }

    @Test
    fun manualCalibrationConvertsToEpochDaysAndCountsDownNaturallyNextDay() {
        val today = 20_500L
        val owner = FamilyOwnerEntity(
            id = 12L,
            ownerEmail = "calibrated@gmail.com",
            createdEpochDay = today - 50L
        )

        // Calibrate: score=6, resting=false, invite=2d, removeToAdd=5d, removeGap=8d, failed=4d
        val calibrated = GmailHealthEngine.applyManualCalibration(
            owner = owner,
            todayEpochDay = today,
            healthScore = 6,
            isResting = false,
            inviteRemainingDays = 2,
            removeToAddRemainingDays = 5,
            removeRemainingDays = 8,
            failedInviteRemainingDays = 4
        )

        val snapToday = GmailHealthEngine.evaluate(calibrated, today)
        assertEquals(6, snapToday.score)
        assertFalse(snapToday.isResting)
        assertEquals(2, snapToday.inviteGapDays)
        assertEquals(5, snapToday.removeToAddGapDays)
        assertEquals(8, snapToday.removeGapDays)
        assertEquals(4, snapToday.failedInviteGapDays)
        assertEquals(5, snapToday.effectiveAddCooldownDays)

        // Next calendar day: EVERY cooldown decrements by exactly 1
        val snapTomorrow = GmailHealthEngine.evaluate(calibrated, today + 1L)
        assertEquals(1, snapTomorrow.inviteGapDays)
        assertEquals(4, snapTomorrow.removeToAddGapDays)
        assertEquals(7, snapTomorrow.removeGapDays)
        assertEquals(3, snapTomorrow.failedInviteGapDays)
        assertEquals(4, snapTomorrow.effectiveAddCooldownDays)

        // Calibrate residual removal-only gap (0 add gap, 2 remove gap)
        val remOnly = GmailHealthEngine.applyManualCalibration(
            owner = owner,
            todayEpochDay = today,
            healthScore = 0,
            isResting = false,
            inviteRemainingDays = 0,
            removeToAddRemainingDays = 0,
            removeRemainingDays = 2,
            failedInviteRemainingDays = 0
        )
        assertNull(remOnly.lastInviteEpochDay)
        assertNull(remOnly.lastFailedInviteEpochDay)
        val snapRemOnlyDay0 = GmailHealthEngine.evaluate(remOnly, today)
        assertEquals(0, snapRemOnlyDay0.removeToAddGapDays)
        assertEquals(2, snapRemOnlyDay0.removeGapDays)
        val snapRemOnlyDay1 = GmailHealthEngine.evaluate(remOnly, today + 1L)
        assertEquals(0, snapRemOnlyDay1.removeToAddGapDays)
        assertEquals(1, snapRemOnlyDay1.removeGapDays)
    }

    @Test
    fun limitedOwnerAndSuspendedSlotsPersistAcrossCalendarDayRollover() {
        val day1 = 20_600L
        // 1-day limit set on day1
        val flaggedOwner = FamilyOwnerEntity(
            id = 21L,
            ownerEmail = "flagged@gmail.com",
            maxSlots = 5,
            createdEpochDay = day1 - 10L,
            isActive = true,
            isLimited = true,
            limitDurationDays = 1,
            limitEndTimestamp = FamilyOwnerEntity.computeLimitEndTimestamp(day1, 1)
        )

        // Day 1: remaining = 1
        val day1Rem = flaggedOwner.remainingLimitDays(day1)
        assertEquals(1L, day1Rem)
        val cardDay1 = OwnerWithSlots(flaggedOwner, emptyList(), emptyList(), day1Rem, GmailHealthEngine.evaluate(flaggedOwner, day1))
        assertTrue(cardDay1.isLimitedActive)
        assertEquals(5, GeminiViewModel.computeSlotSummary(listOf(cardDay1), emptyList()).suspendedFreeSlots)
        assertEquals(0, GeminiViewModel.computeSlotSummary(listOf(cardDay1), emptyList()).availableFreeSlots)

        // Day 2 (next calendar day: remaining == 0): MUST STILL BE LIMITED & SUSPENDED!
        val day2 = day1 + 1L
        val day2Rem = flaggedOwner.remainingLimitDays(day2)
        assertEquals(0L, day2Rem)
        assertTrue(flaggedOwner.isLimited)
        val cardDay2 = OwnerWithSlots(flaggedOwner, emptyList(), emptyList(), day2Rem, GmailHealthEngine.evaluate(flaggedOwner, day2))
        assertTrue(cardDay2.isLimitReadyToRetest)
        assertEquals(5, GeminiViewModel.computeSlotSummary(listOf(cardDay2), emptyList()).suspendedFreeSlots)
        assertEquals(0, GeminiViewModel.computeSlotSummary(listOf(cardDay2), emptyList()).availableFreeSlots)

        // Day 5 (well past expiry: remaining == -3): MUST STILL BE LIMITED & SUSPENDED!
        val day5 = day1 + 4L
        val day5Rem = flaggedOwner.remainingLimitDays(day5)
        assertEquals(-3L, day5Rem)
        val cardDay5 = OwnerWithSlots(flaggedOwner, emptyList(), emptyList(), day5Rem, GmailHealthEngine.evaluate(flaggedOwner, day5))
        assertTrue(cardDay5.isLimitReadyToRetest)
        assertEquals(5, GeminiViewModel.computeSlotSummary(listOf(cardDay5), emptyList()).suspendedFreeSlots)
        assertEquals(0, GeminiViewModel.computeSlotSummary(listOf(cardDay5), emptyList()).availableFreeSlots)
    }

    @Test
    fun legacyV4BackupAndV5BackupWithHealthFieldsRestoreCleanly() {
        val today = 20_700L
        val mixedBackupJson = """
            {
              "version": 1,
              "appName": "Flowtechai",
              "exportedJalaliDate": "1405/09/01",
              "familyOwners": [
                {
                  "id": 1,
                  "ownerEmail": "v4legacy@gmail.com",
                  "maxSlots": 5,
                  "createdEpochDay": 20600,
                  "isActive": true,
                  "isLimited": true,
                  "limitDurationDays": 15,
                  "limitEndTimestamp": 1798761600000
                },
                {
                  "id": 2,
                  "ownerEmail": "v5health@gmail.com",
                  "maxSlots": 5,
                  "createdEpochDay": 20650,
                  "isActive": true,
                  "isLimited": false,
                  "healthScore": 11,
                  "isResting": true,
                  "lastInviteEpochDay": 20699,
                  "lastRemoveEpochDay": 20698,
                  "lastFailedInviteEpochDay": 20697
                }
              ]
            }
        """.trimIndent()

        val payload = Gson().fromJson(mixedBackupJson, FlowtechBackupPayload::class.java)
        val owners = BackupManager.sanitizeRestoredOwners(payload.familyOwners, today)
        assertEquals(2, owners.size)

        // Legacy v4 record gets safe zero/null defaults for v5 health columns
        val v4Owner = owners[0]
        assertEquals("v4legacy@gmail.com", v4Owner.ownerEmail)
        assertTrue(v4Owner.isLimited)
        assertEquals(0, v4Owner.healthScore)
        assertFalse(v4Owner.isResting)
        assertNull(v4Owner.lastInviteEpochDay)
        assertNull(v4Owner.lastRemoveEpochDay)
        assertNull(v4Owner.lastFailedInviteEpochDay)

        // New v5 record preserves all health fields intact
        val v5Owner = owners[1]
        assertEquals("v5health@gmail.com", v5Owner.ownerEmail)
        assertFalse(v5Owner.isLimited)
        assertEquals(11, v5Owner.healthScore)
        assertTrue(v5Owner.isResting)
        assertEquals(20699L, v5Owner.lastInviteEpochDay)
        assertEquals(20698L, v5Owner.lastRemoveEpochDay)
        assertEquals(20697L, v5Owner.lastFailedInviteEpochDay)
    }

    @Test
    fun ownerFilterTabsPartitionAllActiveRestingAndFlaggedAccurately() {
        val today = 20_800L
        fun makeCard(id: Long, active: Boolean = true, limited: Boolean = false, resting: Boolean = false): OwnerWithSlots {
            val owner = FamilyOwnerEntity(
                id = id,
                ownerEmail = "o$id@gmail.com",
                createdEpochDay = today - 5L,
                isActive = active,
                isLimited = limited,
                isResting = resting,
                healthScore = if (resting) 10 else 2
            )
            return OwnerWithSlots(owner, emptyList(), emptyList(), owner.remainingLimitDays(today), GmailHealthEngine.evaluate(owner, today))
        }

        val ready1 = makeCard(1L, active = true, limited = false, resting = false)
        val ready2 = makeCard(2L, active = true, limited = false, resting = false)
        val restingOnly = makeCard(3L, active = true, limited = false, resting = true)
        val flaggedOnly = makeCard(4L, active = true, limited = true, resting = false)
        val bothFlaggedAndResting = makeCard(5L, active = true, limited = true, resting = true)
        val archivedOwner = makeCard(6L, active = false, limited = true, resting = true)

        val allCards = listOf(ready1, ready2, restingOnly, flaggedOnly, bothFlaggedAndResting, archivedOwner)

        val allTab = GeminiViewModel.filterOwnersByTab(allCards, OwnerFilterTab.ALL)
        val activeTab = GeminiViewModel.filterOwnersByTab(allCards, OwnerFilterTab.ACTIVE)
        val restingTab = GeminiViewModel.filterOwnersByTab(allCards, OwnerFilterTab.RESTING)
        val flaggedTab = GeminiViewModel.filterOwnersByTab(allCards, OwnerFilterTab.FLAGGED)

        assertEquals(6, allTab.size)
        assertEquals(listOf(1L, 2L), activeTab.map { it.owner.id })
        assertEquals(listOf(3L, 5L), restingTab.map { it.owner.id })
        assertEquals(listOf(4L, 5L), flaggedTab.map { it.owner.id })
    }

    @Test
    fun rollingThirtyDayScoreExpirationMatchesExactUserScenario() {
        val day = 21_000L
        val base = FamilyOwnerEntity(
            id = 301L,
            ownerEmail = "rolling@gmail.com",
            createdEpochDay = day - 40L
        )

        // +1 yesterday (day - 1) and +2 today (day)
        val afterYesterday = GmailHealthEngine.addManualScoreEvent(
            owner = base,
            points = 1,
            daysAgo = 1,
            todayEpochDay = day,
            reason = ScoreEventReason.MANUAL
        )
        val afterToday = GmailHealthEngine.recordAction(
            owner = afterYesterday,
            action = GmailHealthAction.SUCCESSFUL_ADD,
            todayEpochDay = day
        )

        // On day: active score = 3, next drop = -1 in 29 days
        val snapDay0 = GmailHealthEngine.evaluate(afterToday, day)
        assertEquals(3, snapDay0.score)
        assertEquals(2, snapDay0.activeEvents.size)
        assertEquals(NextScoreDrop(pointsToDrop = 1, inDays = 29), snapDay0.nextScoreDrop)

        // On day + 28: both still active (1 day left on +1, 2 days left on +2)
        val snapDay28 = GmailHealthEngine.evaluate(afterToday, day + 28L)
        assertEquals(3, snapDay28.score)
        assertEquals(NextScoreDrop(pointsToDrop = 1, inDays = 1), snapDay28.nextScoreDrop)

        // On day + 29: +1 expires, score drops to 2 (1 day left on +2)
        val snapDay29 = GmailHealthEngine.evaluate(afterToday, day + 29L)
        assertEquals(2, snapDay29.score)
        assertEquals(1, snapDay29.activeEvents.size)
        assertEquals(NextScoreDrop(pointsToDrop = 2, inDays = 1), snapDay29.nextScoreDrop)

        // On day + 30: +2 expires, score drops to 0
        val snapDay30 = GmailHealthEngine.evaluate(afterToday, day + 30L)
        assertEquals(0, snapDay30.score)
        assertTrue(snapDay30.activeEvents.isEmpty())
        assertNull(snapDay30.nextScoreDrop)
    }

    @Test
    fun autoRestModeTurnsOnAtTenAndAutoExitsWhenOldEventsExpireWithoutAffectingLimitedOrRevenue() {
        val d0 = 21_100L
        val base = FamilyOwnerEntity(
            id = 302L,
            ownerEmail = "autorest@gmail.com",
            ownerCost = 100_000L,
            maxSlots = 5,
            createdEpochDay = d0 - 20L,
            isActive = true,
            isLimited = false
        )
        val member = FamilyMemberEntity(
            id = 401L,
            ownerId = 302L,
            memberEmail = "sub@gmail.com",
            salePrice = 300_000L,
            durationDays = 30,
            startEpochDay = d0,
            status = AccountStatus.ACTIVE,
            invoiceCode = "GM-401"
        )

        // Day d0: +4 remove + +3 failed invite = 7 (not resting yet)
        val step1 = GmailHealthEngine.recordAction(base, GmailHealthAction.ADMIN_REMOVAL, d0)
        val step2 = GmailHealthEngine.recordAction(step1, GmailHealthAction.FAILED_INVITE, d0)
        assertEquals(7, GmailHealthEngine.activeHealthScore(step2, d0))
        assertFalse(GmailHealthEngine.isEffectivelyResting(step2, d0))

        // Day d0 + 5: +3 failed invite => rolling score hits 10 => auto Rest Mode ON!
        val day5 = d0 + 5L
        val restingOwner = GmailHealthEngine.recordAction(step2, GmailHealthAction.FAILED_INVITE, day5)
        assertEquals(10, GmailHealthEngine.activeHealthScore(restingOwner, day5))
        assertTrue(GmailHealthEngine.isEffectivelyResting(restingOwner, day5))
        assertFalse(restingOwner.isLimited)
        assertFalse(restingOwner.isManualRest)

        // Next drop is -7 points in 25 days (on d0 + 30)
        assertEquals(NextScoreDrop(pointsToDrop = 7, inDays = 25), GmailHealthEngine.nextScoreDrop(restingOwner, day5))

        // On d0 + 29: still resting (score = 10), appears in RESTING tab and NOT in ACTIVE or FLAGGED
        val day29 = d0 + 29L
        val cardDay29 = OwnerWithSlots(
            owner = restingOwner,
            activeMembers = emptyList(),
            inactiveOrExpiredMembers = emptyList(),
            limitRemainingDays = restingOwner.remainingLimitDays(day29),
            health = GmailHealthEngine.evaluate(restingOwner, day29)
        )
        assertTrue(cardDay29.health.isResting)
        assertEquals(1, GeminiViewModel.filterOwnersByTab(listOf(cardDay29), OwnerFilterTab.RESTING).size)
        assertEquals(0, GeminiViewModel.filterOwnersByTab(listOf(cardDay29), OwnerFilterTab.ACTIVE).size)
        assertEquals(0, GeminiViewModel.filterOwnersByTab(listOf(cardDay29), OwnerFilterTab.FLAGGED).size)
        assertEquals(0, GeminiViewModel.computeSlotSummary(listOf(cardDay29), emptyList()).suspendedFreeSlots)
        assertEquals(5, GeminiViewModel.computeSlotSummary(listOf(cardDay29), emptyList()).availableFreeSlots)

        // On d0 + 30: old +4 and +3 expire => active score drops to 3 (< 10) => auto Rest Mode turns OFF!
        val day30 = d0 + 30L
        val snapDay30 = GmailHealthEngine.evaluate(restingOwner, day30)
        assertEquals(3, snapDay30.score)
        assertFalse(snapDay30.isResting)
        assertFalse(snapDay30.isAutoResting)
        val cardDay30 = OwnerWithSlots(
            owner = restingOwner,
            activeMembers = emptyList(),
            inactiveOrExpiredMembers = emptyList(),
            limitRemainingDays = restingOwner.remainingLimitDays(day30),
            health = snapDay30
        )
        assertEquals(0, GeminiViewModel.filterOwnersByTab(listOf(cardDay30), OwnerFilterTab.RESTING).size)
        assertEquals(1, GeminiViewModel.filterOwnersByTab(listOf(cardDay30), OwnerFilterTab.ACTIVE).size)

        // Revenue/profit completely unaffected before, during, and after auto Rest Mode
        val finBase = FinanceEngine.computePeriodSummary(
            filter = TimeRangeFilter.ALL_TIME,
            todayEpochDay = day5,
            owners = listOf(base),
            members = listOf(member),
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )
        val finResting = FinanceEngine.computePeriodSummary(
            filter = TimeRangeFilter.ALL_TIME,
            todayEpochDay = day5,
            owners = listOf(restingOwner),
            members = listOf(member),
            replacementLogs = emptyList(),
            vpnSales = emptyList(),
            customSales = emptyList(),
            expenses = emptyList()
        )
        assertEquals(finBase, finResting)

        // Manual clearRestMode immediately clears score events & exits Rest Mode
        val cleared = GmailHealthEngine.clearRestMode(restingOwner, resetScore = true, todayEpochDay = day5)
        assertEquals(0, GmailHealthEngine.activeHealthScore(cleared, day5))
        assertFalse(GmailHealthEngine.isEffectivelyResting(cleared, day5))
        assertEquals("[]", cleared.scoreEventsJson)
    }

    @Test
    fun manualPastEventCalibrationExpiresCleanlyAfterRemainingDays() {
        val today = 21_200L
        val base = FamilyOwnerEntity(
            id = 303L,
            ownerEmail = "past@gmail.com",
            createdEpochDay = today - 60L
        )

        // Event happened 10 days ago => 20 days remaining until 30-day expiration
        val calibrated = GmailHealthEngine.addManualScoreEvent(
            owner = base,
            points = 4,
            daysAgo = 10,
            todayEpochDay = today,
            reason = ScoreEventReason.MANUAL
        )

        val snapToday = GmailHealthEngine.evaluate(calibrated, today)
        assertEquals(4, snapToday.score)
        assertEquals(NextScoreDrop(pointsToDrop = 4, inDays = 20), snapToday.nextScoreDrop)

        // After 19 more days: still active (1 day remaining)
        val snapDay19 = GmailHealthEngine.evaluate(calibrated, today + 19L)
        assertEquals(4, snapDay19.score)
        assertEquals(NextScoreDrop(pointsToDrop = 4, inDays = 1), snapDay19.nextScoreDrop)

        // After 20 more days: expired cleanly (score = 0)
        val snapDay20 = GmailHealthEngine.evaluate(calibrated, today + 20L)
        assertEquals(0, snapDay20.score)
        assertNull(snapDay20.nextScoreDrop)
    }

    @Test
    fun legacyBackupWithoutScoreEventsJsonMigratesAndV6BackupPreservesHistory() {
        val today = 21_300L
        val v6Events = GmailHealthEngine.serializeScoreEvents(
            listOf(
                OwnerScoreEvent(id = "ev-1", epochDay = today - 2L, points = 3, reason = ScoreEventReason.FAILED_INVITE),
                OwnerScoreEvent(id = "ev-2", epochDay = today, points = 2, reason = ScoreEventReason.ADD_SUCCESS)
            )
        )
        val escapedEvents = Gson().toJson(v6Events)

        val backupJson = """
            {
              "version": 1,
              "appName": "Flowtechai",
              "exportedJalaliDate": "1405/10/05",
              "familyOwners": [
                {
                  "id": 1,
                  "ownerEmail": "legacyv5@gmail.com",
                  "maxSlots": 5,
                  "createdEpochDay": 21200,
                  "isActive": true,
                  "healthScore": 6,
                  "isResting": false
                },
                {
                  "id": 2,
                  "ownerEmail": "legacymanualrest@gmail.com",
                  "maxSlots": 5,
                  "createdEpochDay": 21200,
                  "isActive": true,
                  "healthScore": 3,
                  "isResting": true
                },
                {
                  "id": 3,
                  "ownerEmail": "modernv6@gmail.com",
                  "maxSlots": 5,
                  "createdEpochDay": 21250,
                  "isActive": true,
                  "healthScore": 5,
                  "isResting": false,
                  "isManualRest": false,
                  "scoreEventsJson": $escapedEvents
                }
              ]
            }
        """.trimIndent()

        val payload = Gson().fromJson(backupJson, FlowtechBackupPayload::class.java)
        val restored = BackupManager.sanitizeRestoredOwners(payload.familyOwners, fallbackDay = today)
        assertEquals(3, restored.size)

        // Legacy v5 owner with healthScore=6 and missing scoreEventsJson gets migrated as 1 MANUAL event dated today
        val legacyV5 = restored[0]
        assertEquals(6, GmailHealthEngine.activeHealthScore(legacyV5, today))
        assertEquals(1, GmailHealthEngine.activeScoreEventViews(legacyV5, today).size)
        assertEquals(0, GmailHealthEngine.activeHealthScore(legacyV5, today + 30L))
        assertFalse(legacyV5.isManualRest)

        // Legacy owner with score < 10 and isResting = true preserves manual rest
        val legacyManualRest = restored[1]
        assertEquals(3, GmailHealthEngine.activeHealthScore(legacyManualRest, today))
        assertTrue(legacyManualRest.isManualRest)
        assertTrue(GmailHealthEngine.isEffectivelyResting(legacyManualRest, today))

        // Modern v6 owner preserves exact event history & individual expiration dates
        val modernV6 = restored[2]
        assertEquals(5, GmailHealthEngine.activeHealthScore(modernV6, today))
        assertEquals(NextScoreDrop(pointsToDrop = 3, inDays = 28), GmailHealthEngine.nextScoreDrop(modernV6, today))
        assertEquals(2, GmailHealthEngine.activeHealthScore(modernV6, today + 28L))
        assertEquals(0, GmailHealthEngine.activeHealthScore(modernV6, today + 30L))
    }
}
