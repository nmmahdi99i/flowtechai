package com.flowtechai.app.ui.gemini

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.flowtechai.app.data.db.AccountStatus
import com.flowtechai.app.data.db.AppDatabase
import com.flowtechai.app.data.db.FamilyMemberEntity
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.data.db.ReplacementLogEntity
import com.flowtechai.app.domain.FinanceEngine
import com.flowtechai.app.domain.GmailHealthAction
import com.flowtechai.app.domain.GmailHealthEngine
import com.flowtechai.app.domain.GmailHealthSnapshot
import com.flowtechai.app.domain.InvoicePayload
import com.flowtechai.app.domain.MemberRemovalReason
import com.flowtechai.app.domain.OwnerFilterTab
import com.flowtechai.app.domain.OwnerScoreEvent
import com.flowtechai.app.domain.formatWarrantyNote
import com.flowtechai.app.util.DateClock
import com.flowtechai.app.util.JalaliCalendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MemberUiModel(
    val member: FamilyMemberEntity,
    val ownerEmail: String,
    val ownerLabel: String,
    val remainingDays: Long,
    val isActiveToday: Boolean,
    val isExpired: Boolean,
    val isExpiringSoon: Boolean,
    val accruedSoFar: Long,
    val dailyRateToday: Long,
    val replacementCount: Int
) {
    fun toInvoicePayload(): InvoicePayload {
        return InvoicePayload(
            invoiceCode = member.invoiceCode,
            productTitle = "اشتراک جمنای فمیلی (${JalaliCalendar.toPersianDigits(member.durationDays.toString())} روزه)",
            productCategory = "جمنای فمیلی",
            accountIdentifier = member.memberEmail,
            customerName = member.customerName,
            customerTelegramId = member.customerTelegramId,
            salePrice = member.salePrice,
            startEpochDay = member.startEpochDay,
            endEpochDay = member.endEpochDay,
            durationDays = member.durationDays,
            warrantyNote = formatWarrantyNote(
                isWithoutWarranty = member.isWithoutWarranty,
                warrantyDays = member.warrantyDays,
                durationDays = member.durationDays,
                startEpochDay = member.startEpochDay
            ),
            notes = member.notes
        )
    }
}

data class OwnerWithSlots(
    val owner: FamilyOwnerEntity,
    val activeMembers: List<MemberUiModel>,
    val inactiveOrExpiredMembers: List<MemberUiModel>,
    val limitRemainingDays: Long? = null,
    val health: GmailHealthSnapshot = GmailHealthEngine.evaluate(owner, JalaliCalendar.todayEpochDay())
) {
    val usedSlots: Int get() = activeMembers.size
    val freeSlots: Int get() = (owner.maxSlots - activeMembers.size).coerceAtLeast(0)
    val isFull: Boolean get() = freeSlots == 0
    val isLimitedActive: Boolean get() = owner.isLimited && (limitRemainingDays ?: 0L) > 0L
    val isLimitReadyToRetest: Boolean get() = owner.isLimited && (limitRemainingDays ?: 0L) <= 0L
    val hasAddWarnings: Boolean get() = owner.isLimited || health.isResting || health.hasAddCooldown
}

data class GeminiSlotSummary(
    val activeMembersCount: Int,
    val availableFreeSlots: Int,
    val suspendedFreeSlots: Int
)

data class GeminiUiState(
    val todayEpochDay: Long = JalaliCalendar.todayEpochDay(),
    val searchQuery: String = "",
    val ownersWithSlots: List<OwnerWithSlots> = emptyList(),
    val activeOwners: List<FamilyOwnerEntity> = emptyList(),
    val allMembers: List<MemberUiModel> = emptyList(),
    val expiringSoonMembers: List<MemberUiModel> = emptyList(),
    val searchResults: List<MemberUiModel> = emptyList(),
    val replacementLogs: List<ReplacementLogEntity> = emptyList(),
    val totalActiveMembers: Int = 0,
    val totalFreeSlots: Int = 0,
    val totalSuspendedSlots: Int = 0,
    val allOwnersCount: Int = 0,
    val activeReadyOwnersCount: Int = 0,
    val restingOwnersCount: Int = 0,
    val flaggedOwnersCount: Int = 0,
    val todayDailyRunRate: Long = 0L
)

class GeminiViewModel(private val db: AppDatabase) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")

    val uiState: StateFlow<GeminiUiState> = combine(
        db.familyDao().observeAllOwners(),
        db.familyDao().observeAllMembers(),
        db.familyDao().observeAllReplacementLogs(),
        searchQueryFlow,
        DateClock.todayEpochDay
    ) { owners, members, logs, query, today ->
        val ownerMap = owners.associateBy { it.id }
        val replaceCountByMember = logs.groupingBy { it.memberId }.eachCount()

        val memberUiList = members.map { m ->
            val owner = ownerMap[m.ownerId]
            val remaining = m.endEpochDay - today
            val isActive = m.status == AccountStatus.ACTIVE && today <= m.endEpochDay
            val isExpired = m.status == AccountStatus.ACTIVE && today > m.endEpochDay
            val isExpiring = isActive && remaining in 0L..3L

            MemberUiModel(
                member = m,
                ownerEmail = owner?.ownerEmail ?: "فمیلی نامشخص",
                ownerLabel = owner?.label ?: "",
                remainingDays = remaining,
                isActiveToday = isActive,
                isExpired = isExpired,
                isExpiringSoon = isExpiring,
                accruedSoFar = FinanceEngine.memberAccruedUpTo(m, today),
                dailyRateToday = FinanceEngine.memberEarningOnDay(m, today),
                replacementCount = replaceCountByMember[m.id] ?: 0
            )
        }

        val membersByOwner = memberUiList.groupBy { it.member.ownerId }
        val ownerCards = owners.map { owner ->
            val list = membersByOwner[owner.id].orEmpty()
            val active = list.filter { it.isActiveToday }.sortedBy { it.remainingDays }
            val other = list.filter { !it.isActiveToday }.sortedByDescending { it.member.startEpochDay }
            OwnerWithSlots(
                owner = owner,
                activeMembers = active,
                inactiveOrExpiredMembers = other,
                limitRemainingDays = owner.remainingLimitDays(today),
                health = GmailHealthEngine.evaluate(owner, today)
            )
        }

        val expiringList = memberUiList
            .filter { it.member.status == AccountStatus.ACTIVE && it.remainingDays in -7L..3L }
            .sortedBy { it.remainingDays }

        val trimmed = query.trim()
        val filteredSearch = if (trimmed.isBlank()) {
            emptyList()
        } else {
            memberUiList.filter { item ->
                item.member.memberEmail.contains(trimmed, ignoreCase = true) ||
                    item.member.customerTelegramId.contains(trimmed, ignoreCase = true) ||
                    item.member.customerName.contains(trimmed, ignoreCase = true) ||
                    item.ownerEmail.contains(trimmed, ignoreCase = true) ||
                    item.ownerLabel.contains(trimmed, ignoreCase = true) ||
                    item.member.invoiceCode.contains(trimmed, ignoreCase = true)
            }
        }

        val activeOwnersOnly = owners.filter { it.isActive }
        val slotSummary = computeSlotSummary(ownerCards, memberUiList)
        val runRateToday = memberUiList.sumOf { it.dailyRateToday }
        val allCount = filterOwnersByTab(ownerCards, OwnerFilterTab.ALL).size
        val activeReadyCount = filterOwnersByTab(ownerCards, OwnerFilterTab.ACTIVE).size
        val restingCount = filterOwnersByTab(ownerCards, OwnerFilterTab.RESTING).size
        val flaggedCount = filterOwnersByTab(ownerCards, OwnerFilterTab.FLAGGED).size

        GeminiUiState(
            todayEpochDay = today,
            searchQuery = query,
            ownersWithSlots = ownerCards,
            activeOwners = activeOwnersOnly,
            allMembers = memberUiList,
            expiringSoonMembers = expiringList,
            searchResults = filteredSearch,
            replacementLogs = logs,
            totalActiveMembers = slotSummary.activeMembersCount,
            totalFreeSlots = slotSummary.availableFreeSlots,
            totalSuspendedSlots = slotSummary.suspendedFreeSlots,
            allOwnersCount = allCount,
            activeReadyOwnersCount = activeReadyCount,
            restingOwnersCount = restingCount,
            flaggedOwnersCount = flaggedCount,
            todayDailyRunRate = runRateToday
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = GeminiUiState()
    )

    private fun currentEpochDay(): Long {
        DateClock.refresh()
        return DateClock.todayEpochDay.value
    }

    fun updateSearchQuery(newQuery: String) {
        searchQueryFlow.value = newQuery
    }

    fun saveOwner(
        existing: FamilyOwnerEntity?,
        ownerEmail: String,
        label: String,
        ownerCost: Long,
        maxSlots: Int,
        createdEpochDay: Long,
        isActive: Boolean,
        notes: String,
        isLimited: Boolean = existing?.isLimited ?: false,
        limitDurationDays: Int = existing?.limitDurationDays ?: 30
    ) {
        val cleanEmail = ownerEmail.trim()
        if (cleanEmail.isBlank()) return
        val safeLimitDays = limitDurationDays.coerceIn(1, FamilyOwnerEntity.MAX_LIMIT_DAYS)
        val today = currentEpochDay()
        val resolvedLimitEndTimestamp: Long? = if (!isLimited) {
            null
        } else if (existing != null &&
            existing.isLimited &&
            existing.limitEndTimestamp != null &&
            existing.limitDurationDays == safeLimitDays
        ) {
            existing.limitEndTimestamp
        } else {
            FamilyOwnerEntity.computeLimitEndTimestamp(today, safeLimitDays)
        }

        viewModelScope.launch(Dispatchers.IO) {
            val entity = if (existing == null) {
                FamilyOwnerEntity(
                    ownerEmail = cleanEmail,
                    label = label.trim(),
                    ownerCost = ownerCost.coerceAtLeast(0L),
                    maxSlots = maxSlots.coerceIn(1, 10),
                    createdEpochDay = createdEpochDay,
                    isActive = isActive,
                    notes = notes.trim(),
                    isLimited = isLimited,
                    limitDurationDays = safeLimitDays,
                    limitEndTimestamp = resolvedLimitEndTimestamp
                )
            } else {
                existing.copy(
                    ownerEmail = cleanEmail,
                    label = label.trim(),
                    ownerCost = ownerCost.coerceAtLeast(0L),
                    maxSlots = maxSlots.coerceIn(1, 10),
                    createdEpochDay = createdEpochDay,
                    isActive = isActive,
                    notes = notes.trim(),
                    isLimited = isLimited,
                    limitDurationDays = safeLimitDays,
                    limitEndTimestamp = resolvedLimitEndTimestamp
                )
            }
            if (existing == null) {
                db.familyDao().insertOwner(entity)
            } else {
                db.familyDao().updateOwner(entity)
            }
        }
    }

    fun setOwnerLimited(owner: FamilyOwnerEntity, durationDays: Int) {
        val safeDays = durationDays.coerceIn(1, FamilyOwnerEntity.MAX_LIMIT_DAYS)
        val today = currentEpochDay()
        val endTimestamp = FamilyOwnerEntity.computeLimitEndTimestamp(today, safeDays)
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = db.familyDao().getOwnerById(owner.id) ?: owner
            db.familyDao().updateOwner(
                fresh.copy(
                    isLimited = true,
                    limitDurationDays = safeDays,
                    limitEndTimestamp = endTimestamp
                )
            )
        }
    }

    fun clearOwnerLimited(owner: FamilyOwnerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = db.familyDao().getOwnerById(owner.id) ?: owner
            db.familyDao().updateOwner(
                fresh.copy(
                    isLimited = false,
                    limitEndTimestamp = null
                )
            )
        }
    }

    fun recordOwnerHealthAction(
        owner: FamilyOwnerEntity,
        action: GmailHealthAction
    ) {
        val today = currentEpochDay()
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = db.familyDao().getOwnerById(owner.id) ?: owner
            val updated = GmailHealthEngine.recordAction(fresh, action, today)
            db.familyDao().updateOwner(updated)
        }
    }

    fun saveOwnerHealthCalibration(
        owner: FamilyOwnerEntity,
        scoreEvents: List<OwnerScoreEvent>,
        isManualRest: Boolean,
        inviteRemainingDays: Int,
        removeToAddRemainingDays: Int,
        removeRemainingDays: Int,
        failedInviteRemainingDays: Int
    ) {
        val today = currentEpochDay()
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = db.familyDao().getOwnerById(owner.id) ?: owner
            val updated = GmailHealthEngine.applyEventsCalibration(
                owner = fresh,
                todayEpochDay = today,
                scoreEvents = scoreEvents,
                isManualRest = isManualRest,
                inviteRemainingDays = inviteRemainingDays,
                removeToAddRemainingDays = removeToAddRemainingDays,
                removeRemainingDays = removeRemainingDays,
                failedInviteRemainingDays = failedInviteRemainingDays
            )
            db.familyDao().updateOwner(updated)
        }
    }

    fun clearOwnerRestMode(
        owner: FamilyOwnerEntity,
        resetScore: Boolean = true
    ) {
        val today = currentEpochDay()
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = db.familyDao().getOwnerById(owner.id) ?: owner
            val updated = GmailHealthEngine.clearRestMode(
                owner = fresh,
                resetScore = resetScore,
                todayEpochDay = today
            )
            db.familyDao().updateOwner(updated)
        }
    }

    fun toggleOwnerActive(owner: FamilyOwnerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.familyDao().updateOwner(owner.copy(isActive = !owner.isActive))
        }
    }

    fun deleteOwner(owner: FamilyOwnerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.familyDao().deleteOwner(owner)
        }
    }

    fun saveMember(
        existing: FamilyMemberEntity?,
        ownerId: Long,
        memberEmail: String,
        customerTelegramId: String,
        customerName: String,
        salePrice: Long,
        costPrice: Long,
        durationDays: Int,
        startEpochDay: Long,
        notes: String,
        hasWarranty: Boolean = true,
        warrantyDays: Int = durationDays,
        recordHealthInvite: Boolean = false
    ) {
        val cleanEmail = memberEmail.trim()
        if (cleanEmail.isBlank() || ownerId <= 0L) return
        val safeDuration = durationDays.coerceAtLeast(1)
        val safeWarrantyDays = if (hasWarranty) warrantyDays.coerceAtLeast(1) else 0
        val today = currentEpochDay()

        viewModelScope.launch(Dispatchers.IO) {
            if (existing == null) {
                val invoice = JalaliCalendar.generateInvoiceCode("GM", startEpochDay)
                db.withTransaction {
                    db.familyDao().insertMember(
                        FamilyMemberEntity(
                            ownerId = ownerId,
                            memberEmail = cleanEmail,
                            customerTelegramId = customerTelegramId.trim(),
                            customerName = customerName.trim(),
                            salePrice = salePrice.coerceAtLeast(0L),
                            costPrice = costPrice.coerceAtLeast(0L),
                            durationDays = safeDuration,
                            startEpochDay = startEpochDay,
                            status = AccountStatus.ACTIVE,
                            invoiceCode = invoice,
                            isWithoutWarranty = !hasWarranty,
                            warrantyDays = safeWarrantyDays,
                            notes = notes.trim()
                        )
                    )
                    if (recordHealthInvite) {
                        val owner = db.familyDao().getOwnerById(ownerId)
                        if (owner != null) {
                            val updatedOwner = GmailHealthEngine.recordAction(
                                owner = owner,
                                action = GmailHealthAction.SUCCESSFUL_ADD,
                                todayEpochDay = today
                            )
                            db.familyDao().updateOwner(updatedOwner)
                        }
                    }
                }
            } else {
                db.familyDao().updateMember(
                    existing.copy(
                        ownerId = ownerId,
                        memberEmail = cleanEmail,
                        customerTelegramId = customerTelegramId.trim(),
                        customerName = customerName.trim(),
                        salePrice = salePrice.coerceAtLeast(0L),
                        costPrice = costPrice.coerceAtLeast(0L),
                        durationDays = safeDuration,
                        startEpochDay = startEpochDay,
                        isWithoutWarranty = !hasWarranty,
                        warrantyDays = safeWarrantyDays,
                        notes = notes.trim()
                    )
                )
            }
        }
    }

    fun replaceSingleMember(
        member: FamilyMemberEntity,
        oldOwnerEmail: String,
        targetOwnerId: Long?,
        newOwnerEmail: String,
        newOwnerLabel: String,
        newOwnerCost: Long,
        replacementCost: Long,
        replacedEpochDay: Long,
        reason: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val (resolvedOwnerId, resolvedOwnerEmail) = resolveOrCreateTargetOwner(
                targetOwnerId = targetOwnerId,
                newOwnerEmail = newOwnerEmail,
                newOwnerLabel = newOwnerLabel,
                newOwnerCost = newOwnerCost,
                createdEpochDay = replacedEpochDay
            ) ?: return@launch

            db.familyDao().updateMember(member.copy(ownerId = resolvedOwnerId))
            db.familyDao().insertReplacementLog(
                ReplacementLogEntity(
                    memberId = member.id,
                    memberEmail = member.memberEmail,
                    oldOwnerId = member.ownerId,
                    oldOwnerEmail = oldOwnerEmail,
                    newOwnerId = resolvedOwnerId,
                    newOwnerEmail = resolvedOwnerEmail,
                    replacedEpochDay = replacedEpochDay,
                    replacementCost = replacementCost.coerceAtLeast(0L),
                    reason = reason.trim().ifBlank { "جایگزینی گارانتی" }
                )
            )
        }
    }

    fun bulkMigrateOwner(
        oldOwner: FamilyOwnerEntity,
        targetOwnerId: Long?,
        newOwnerEmail: String,
        newOwnerLabel: String,
        newOwnerCost: Long,
        replacementCost: Long,
        replacedEpochDay: Long,
        reason: String,
        deactivateOldOwner: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val today = currentEpochDay()
            val allMembers = db.familyDao().getAllMembersOnce()
            val activeToMigrate = allMembers.filter {
                it.ownerId == oldOwner.id &&
                    it.status == AccountStatus.ACTIVE &&
                    it.endEpochDay >= today
            }
            if (activeToMigrate.isEmpty()) return@launch

            val (resolvedOwnerId, resolvedOwnerEmail) = resolveOrCreateTargetOwner(
                targetOwnerId = targetOwnerId,
                newOwnerEmail = newOwnerEmail,
                newOwnerLabel = newOwnerLabel,
                newOwnerCost = newOwnerCost,
                createdEpochDay = replacedEpochDay
            ) ?: return@launch

            val finalReason = reason.trim().ifBlank {
                "انتقال گروهی (${JalaliCalendar.toPersianDigits(activeToMigrate.size.toString())} عضو)"
            }

            activeToMigrate.forEachIndexed { index, member ->
                db.familyDao().updateMember(member.copy(ownerId = resolvedOwnerId))
                db.familyDao().insertReplacementLog(
                    ReplacementLogEntity(
                        memberId = member.id,
                        memberEmail = member.memberEmail,
                        oldOwnerId = oldOwner.id,
                        oldOwnerEmail = oldOwner.ownerEmail,
                        newOwnerId = resolvedOwnerId,
                        newOwnerEmail = resolvedOwnerEmail,
                        replacedEpochDay = replacedEpochDay,
                        replacementCost = if (index == 0) replacementCost.coerceAtLeast(0L) else 0L,
                        reason = finalReason
                    )
                )
            }

            if (deactivateOldOwner) {
                db.familyDao().updateOwner(oldOwner.copy(isActive = false))
            }
        }
    }

    fun refundMember(
        member: FamilyMemberEntity,
        refundAmount: Long,
        stoppedEpochDay: Long,
        note: String,
        removalReason: MemberRemovalReason = MemberRemovalReason.NO_HEALTH_IMPACT
    ) {
        val today = currentEpochDay()
        viewModelScope.launch(Dispatchers.IO) {
            val updatedNotes = if (note.isBlank()) {
                member.notes
            } else if (member.notes.isBlank()) {
                "عودت وجه: ${note.trim()}"
            } else {
                "${member.notes}\nعودت وجه: ${note.trim()}"
            }

            db.withTransaction {
                db.familyDao().updateMember(
                    member.copy(
                        status = AccountStatus.REFUNDED,
                        stoppedEpochDay = stoppedEpochDay,
                        refundAmount = refundAmount.coerceAtLeast(0L),
                        notes = updatedNotes
                    )
                )
                if (removalReason != MemberRemovalReason.NO_HEALTH_IMPACT) {
                    val owner = db.familyDao().getOwnerById(member.ownerId)
                    if (owner != null) {
                        val updatedOwner = GmailHealthEngine.applyMemberRemovalReason(owner, removalReason, today)
                        db.familyDao().updateOwner(updatedOwner)
                    }
                }
            }
        }
    }

    fun reactivateMember(member: FamilyMemberEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.familyDao().updateMember(
                member.copy(
                    status = AccountStatus.ACTIVE,
                    stoppedEpochDay = null,
                    refundAmount = 0L
                )
            )
        }
    }

    fun deleteMember(
        member: FamilyMemberEntity,
        removalReason: MemberRemovalReason = MemberRemovalReason.NO_HEALTH_IMPACT
    ) {
        val today = currentEpochDay()
        viewModelScope.launch(Dispatchers.IO) {
            db.withTransaction {
                db.familyDao().deleteMember(member)
                if (removalReason != MemberRemovalReason.NO_HEALTH_IMPACT) {
                    val owner = db.familyDao().getOwnerById(member.ownerId)
                    if (owner != null) {
                        val updatedOwner = GmailHealthEngine.applyMemberRemovalReason(owner, removalReason, today)
                        db.familyDao().updateOwner(updatedOwner)
                    }
                }
            }
        }
    }

    private suspend fun resolveOrCreateTargetOwner(
        targetOwnerId: Long?,
        newOwnerEmail: String,
        newOwnerLabel: String,
        newOwnerCost: Long,
        createdEpochDay: Long
    ): Pair<Long, String>? {
        if (targetOwnerId != null) {
            val existing = db.familyDao().getAllOwnersOnce().firstOrNull { it.id == targetOwnerId }
                ?: return null
            return existing.id to existing.ownerEmail
        }
        val cleanEmail = newOwnerEmail.trim()
        if (cleanEmail.isBlank()) return null
        val newId = db.familyDao().insertOwner(
            FamilyOwnerEntity(
                ownerEmail = cleanEmail,
                label = newOwnerLabel.trim(),
                ownerCost = newOwnerCost.coerceAtLeast(0L),
                maxSlots = 5,
                createdEpochDay = createdEpochDay,
                isActive = true
            )
        )
        return newId to cleanEmail
    }

    class Factory(private val db: AppDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GeminiViewModel(db) as T
        }
    }

    companion object {
        fun filterOwnersByTab(
            ownerCards: List<OwnerWithSlots>,
            tab: OwnerFilterTab
        ): List<OwnerWithSlots> = ownerCards.filter { card ->
            when (tab) {
                OwnerFilterTab.ALL -> true
                OwnerFilterTab.ACTIVE -> card.owner.isActive && !card.owner.isLimited && !card.health.isResting
                OwnerFilterTab.RESTING -> card.owner.isActive && card.health.isResting
                OwnerFilterTab.FLAGGED -> card.owner.isActive && card.owner.isLimited
            }
        }

        fun computeSlotSummary(
            ownerCards: List<OwnerWithSlots>,
            allMembers: List<MemberUiModel>
        ): GeminiSlotSummary {
            val activeMembersCount = allMembers.count { it.isActiveToday }
            var availableFreeSlots = 0
            var suspendedFreeSlots = 0
            for (card in ownerCards) {
                if (!card.owner.isActive) continue
                val emptySlots = (card.owner.maxSlots - card.activeMembers.size).coerceAtLeast(0)
                if (card.owner.isLimited) {
                    suspendedFreeSlots += emptySlots
                } else {
                    availableFreeSlots += emptySlots
                }
            }
            return GeminiSlotSummary(
                activeMembersCount = activeMembersCount,
                availableFreeSlots = availableFreeSlots,
                suspendedFreeSlots = suspendedFreeSlots
            )
        }
    }
}
