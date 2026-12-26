package com.flowtechai.app.domain

import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.util.JalaliCalendar

enum class GmailHealthAction(
    val points: Int,
    val persianLabel: String
) {
    SUCCESSFUL_ADD(2, "اد کردن موفق"),
    FAILED_INVITE(3, "دعوت ناموفق / ارور"),
    ADMIN_REMOVAL(4, "ریموو توسط ما"),
    MEMBER_SELF_LEAVE(2, "لفت دادن خود ممبر")
}

enum class MemberRemovalReason {
    ADMIN_REMOVAL,
    MEMBER_SELF_LEAVE,
    NO_HEALTH_IMPACT
}

enum class OwnerFilterTab(val label: String) {
    ALL("همه"),
    ACTIVE("فعال"),
    RESTING("حالت استراحت"),
    FLAGGED("فلگ شده")
}

data class CooldownDetail(
    val remainingDays: Int,
    val shortReason: String,
    val fullLabel: String
)

data class GmailHealthSnapshot(
    val score: Int,
    val isResting: Boolean,
    val inviteGapDays: Int,
    val removeToAddGapDays: Int,
    val failedInviteGapDays: Int,
    val removeGapDays: Int,
    val effectiveAddCooldownDays: Int,
    val effectiveAddCooldownReason: String?,
    val activeAddCooldownDetails: List<CooldownDetail>
) {
    val hasAddCooldown: Boolean get() = effectiveAddCooldownDays > 0
    val hasRemoveCooldown: Boolean get() = removeGapDays > 0
    val hasAnyCooldown: Boolean get() = hasAddCooldown || hasRemoveCooldown
    val isWarningScore: Boolean
        get() = !isResting && score in GmailHealthEngine.WARN_SCORE_THRESHOLD until GmailHealthEngine.REST_MODE_THRESHOLD

    fun primaryAddCooldownBannerText(): String? {
        if (effectiveAddCooldownDays <= 0) return null
        val daysFa = JalaliCalendar.toPersianDigits(effectiveAddCooldownDays.toString())
        val reason = effectiveAddCooldownReason
        return if (!reason.isNullOrBlank()) {
            "فاصله اطمینان افزودن: $daysFa روز ($reason)"
        } else {
            "فاصله اطمینان افزودن: $daysFa روز"
        }
    }

    fun removeCooldownBannerText(): String? {
        if (removeGapDays <= 0) return null
        val daysFa = JalaliCalendar.toPersianDigits(removeGapDays.toString())
        return "فاصله بین دو حذف: $daysFa روز"
    }
}

object GmailHealthEngine {
    const val INVITE_GAP_DAYS = 3
    const val REMOVE_TO_ADD_GAP_DAYS = 7
    const val REMOVE_GAP_DAYS = 10
    const val FAILED_INVITE_GAP_DAYS = 5

    const val REST_MODE_THRESHOLD = 10
    const val WARN_SCORE_THRESHOLD = 7
    const val MAX_HEALTH_SCORE = 99
    const val MAX_MANUAL_COOLDOWN_DAYS = 30

    fun remainingCooldownDays(
        lastEventEpochDay: Long?,
        standardDurationDays: Int,
        todayEpochDay: Long
    ): Int {
        if (lastEventEpochDay == null || standardDurationDays <= 0) return 0
        val targetReadyDay = lastEventEpochDay + standardDurationDays.toLong()
        return (targetReadyDay - todayEpochDay).coerceAtLeast(0L).toInt()
    }

    /**
     * تبدیل تعداد روز باقی‌مانده دستی (کالیبراسیون اولیه) به epochDay آخرین رویداد،
     * به گونه‌ای که هر روز تقویمی دقیقاً ۱ روز کم شود و در روز پایان به ۰ برسد.
     */
    fun epochDayFromManualRemainingDays(
        todayEpochDay: Long,
        manualRemainingDays: Int,
        standardDurationDays: Int
    ): Long? {
        val safeRemaining = manualRemainingDays.coerceIn(0, MAX_MANUAL_COOLDOWN_DAYS)
        if (safeRemaining == 0) return null
        return todayEpochDay - (standardDurationDays - safeRemaining).toLong()
    }

    fun evaluate(owner: FamilyOwnerEntity, todayEpochDay: Long): GmailHealthSnapshot {
        val safeScore = owner.healthScore.coerceIn(0, MAX_HEALTH_SCORE)
        val inviteGap = remainingCooldownDays(owner.lastInviteEpochDay, INVITE_GAP_DAYS, todayEpochDay)
        val removeToAddGap = remainingCooldownDays(owner.lastRemoveEpochDay, REMOVE_TO_ADD_GAP_DAYS, todayEpochDay)
        val failedInviteGap = remainingCooldownDays(owner.lastFailedInviteEpochDay, FAILED_INVITE_GAP_DAYS, todayEpochDay)
        val removeGap = remainingCooldownDays(owner.lastRemoveEpochDay, REMOVE_GAP_DAYS, todayEpochDay)

        val effectiveAdd = maxOf(inviteGap, removeToAddGap, failedInviteGap)
        val effectiveReason = when {
            effectiveAdd <= 0 -> null
            removeToAddGap == effectiveAdd -> "بعد از حذف"
            failedInviteGap == effectiveAdd -> "بعد از دعوت ناموفق"
            else -> "بین دو دعوت"
        }

        val details = buildList {
            if (removeToAddGap > 0) {
                val d = JalaliCalendar.toPersianDigits(removeToAddGap.toString())
                add(CooldownDetail(removeToAddGap, "بعد از حذف", "فاصله اطمینان افزودن: $d روز (بعد از حذف)"))
            }
            if (failedInviteGap > 0) {
                val d = JalaliCalendar.toPersianDigits(failedInviteGap.toString())
                add(CooldownDetail(failedInviteGap, "دعوت ناموفق", "فاصله دعوت ناموفق: $d روز"))
            }
            if (inviteGap > 0) {
                val d = JalaliCalendar.toPersianDigits(inviteGap.toString())
                add(CooldownDetail(inviteGap, "بین دو دعوت", "فاصله بین دو دعوت: $d روز"))
            }
        }

        return GmailHealthSnapshot(
            score = safeScore,
            isResting = owner.isResting,
            inviteGapDays = inviteGap,
            removeToAddGapDays = removeToAddGap,
            failedInviteGapDays = failedInviteGap,
            removeGapDays = removeGap,
            effectiveAddCooldownDays = effectiveAdd,
            effectiveAddCooldownReason = effectiveReason,
            activeAddCooldownDetails = details
        )
    }

    /**
     * ثبت اکشن روی سلامت جیمیل فمیلی.
     * قانون سخت: رسیدن امتیاز به ۱۰ یا بیشتر فقط حالت استراحت (isResting) را فعال می‌کند و هرگز isLimited را تغییر نمی‌دهد.
     */
    fun recordAction(
        owner: FamilyOwnerEntity,
        action: GmailHealthAction,
        todayEpochDay: Long
    ): FamilyOwnerEntity {
        val newScore = (owner.healthScore.coerceAtLeast(0) + action.points).coerceIn(0, MAX_HEALTH_SCORE)
        val newResting = owner.isResting || newScore >= REST_MODE_THRESHOLD

        return when (action) {
            GmailHealthAction.SUCCESSFUL_ADD -> owner.copy(
                healthScore = newScore,
                isResting = newResting,
                lastInviteEpochDay = maxEpoch(owner.lastInviteEpochDay, todayEpochDay)
            )

            GmailHealthAction.FAILED_INVITE -> owner.copy(
                healthScore = newScore,
                isResting = newResting,
                lastFailedInviteEpochDay = maxEpoch(owner.lastFailedInviteEpochDay, todayEpochDay)
            )

            GmailHealthAction.ADMIN_REMOVAL -> owner.copy(
                healthScore = newScore,
                isResting = newResting,
                lastRemoveEpochDay = maxEpoch(owner.lastRemoveEpochDay, todayEpochDay)
            )

            GmailHealthAction.MEMBER_SELF_LEAVE -> owner.copy(
                healthScore = newScore,
                isResting = newResting
            )
        }
    }

    fun applyMemberRemovalReason(
        owner: FamilyOwnerEntity,
        reason: MemberRemovalReason,
        todayEpochDay: Long
    ): FamilyOwnerEntity = when (reason) {
        MemberRemovalReason.ADMIN_REMOVAL -> recordAction(owner, GmailHealthAction.ADMIN_REMOVAL, todayEpochDay)
        MemberRemovalReason.MEMBER_SELF_LEAVE -> recordAction(owner, GmailHealthAction.MEMBER_SELF_LEAVE, todayEpochDay)
        MemberRemovalReason.NO_HEALTH_IMPACT -> owner
    }

    fun applyManualCalibration(
        owner: FamilyOwnerEntity,
        todayEpochDay: Long,
        healthScore: Int,
        isResting: Boolean,
        inviteRemainingDays: Int,
        removeToAddRemainingDays: Int,
        removeRemainingDays: Int,
        failedInviteRemainingDays: Int
    ): FamilyOwnerEntity {
        val safeScore = healthScore.coerceIn(0, MAX_HEALTH_SCORE)
        val inviteDay = epochDayFromManualRemainingDays(todayEpochDay, inviteRemainingDays, INVITE_GAP_DAYS)
        val failedDay = epochDayFromManualRemainingDays(todayEpochDay, failedInviteRemainingDays, FAILED_INVITE_GAP_DAYS)

        val removeDayFromAdd = epochDayFromManualRemainingDays(
            todayEpochDay = todayEpochDay,
            manualRemainingDays = removeToAddRemainingDays,
            standardDurationDays = REMOVE_TO_ADD_GAP_DAYS
        )
        val removeDayFromRemove = epochDayFromManualRemainingDays(
            todayEpochDay = todayEpochDay,
            manualRemainingDays = removeRemainingDays,
            standardDurationDays = REMOVE_GAP_DAYS
        )
        val resolvedRemoveDay = when {
            removeDayFromAdd != null && removeDayFromRemove != null -> maxOf(removeDayFromAdd, removeDayFromRemove)
            removeDayFromRemove != null -> removeDayFromRemove
            else -> removeDayFromAdd
        }

        return owner.copy(
            healthScore = safeScore,
            isResting = isResting,
            lastInviteEpochDay = inviteDay,
            lastRemoveEpochDay = resolvedRemoveDay,
            lastFailedInviteEpochDay = failedDay
        )
    }

    fun clearRestMode(
        owner: FamilyOwnerEntity,
        resetScore: Boolean = false
    ): FamilyOwnerEntity = owner.copy(
        isResting = false,
        healthScore = if (resetScore) 0 else owner.healthScore.coerceIn(0, MAX_HEALTH_SCORE)
    )

    fun matchesFilterTab(owner: FamilyOwnerEntity, tab: OwnerFilterTab): Boolean = when (tab) {
        OwnerFilterTab.ALL -> true
        OwnerFilterTab.ACTIVE -> owner.isActive && !owner.isLimited && !owner.isResting
        OwnerFilterTab.RESTING -> owner.isActive && owner.isResting
        OwnerFilterTab.FLAGGED -> owner.isActive && owner.isLimited
    }

    private fun maxEpoch(existing: Long?, candidate: Long): Long =
        if (existing == null) candidate else maxOf(existing, candidate)
}
