package com.flowtechai.app.domain

import androidx.annotation.Keep
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.util.JalaliCalendar
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import java.util.UUID

@Keep
object ScoreEventReason {
    const val ADD_SUCCESS = "ADD_SUCCESS"
    const val FAILED_INVITE = "FAILED_INVITE"
    const val ADMIN_REMOVE = "ADMIN_REMOVE"
    const val SELF_LEAVE = "SELF_LEAVE"
    const val MANUAL = "MANUAL"

    fun persianLabel(reason: String): String = when (reason) {
        ADD_SUCCESS -> "اد موفق"
        FAILED_INVITE -> "دعوت ناموفق"
        ADMIN_REMOVE -> "ریموو ادمین"
        SELF_LEAVE -> "لفت ممبر"
        else -> "دستی"
    }

    fun normalize(raw: String?): String = when (raw?.trim()) {
        ADD_SUCCESS -> ADD_SUCCESS
        FAILED_INVITE -> FAILED_INVITE
        ADMIN_REMOVE -> ADMIN_REMOVE
        SELF_LEAVE -> SELF_LEAVE
        else -> MANUAL
    }
}

@Keep
data class OwnerScoreEvent(
    @SerializedName("id")
    val id: String = UUID.randomUUID().toString(),
    @SerializedName("epochDay")
    val epochDay: Long,
    @SerializedName("points")
    val points: Int,
    @SerializedName("reason")
    val reason: String = ScoreEventReason.MANUAL
)

enum class GmailHealthAction(
    val points: Int,
    val persianLabel: String,
    val eventReason: String
) {
    SUCCESSFUL_ADD(2, "اد کردن موفق", ScoreEventReason.ADD_SUCCESS),
    FAILED_INVITE(3, "دعوت ناموفق / ارور", ScoreEventReason.FAILED_INVITE),
    ADMIN_REMOVAL(4, "ریموو توسط ما", ScoreEventReason.ADMIN_REMOVE),
    MEMBER_SELF_LEAVE(2, "لفت دادن خود ممبر", ScoreEventReason.SELF_LEAVE)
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

data class ActiveScoreEventView(
    val event: OwnerScoreEvent,
    val daysUntilExpiry: Int
)

data class NextScoreDrop(
    val pointsToDrop: Int,
    val inDays: Int
) {
    fun shortHintText(): String {
        val ptsFa = JalaliCalendar.toPersianDigits(pointsToDrop.toString())
        val daysFa = JalaliCalendar.toPersianDigits(inDays.toString())
        return "کاهش بعدی: $ptsFa- در $daysFa روز"
    }

    fun fullHintText(): String {
        val ptsFa = JalaliCalendar.toPersianDigits(pointsToDrop.toString())
        val daysFa = JalaliCalendar.toPersianDigits(inDays.toString())
        return "کاهش بعدی: $ptsFa- امتیاز ($daysFa روز دیگر)"
    }
}

data class GmailHealthSnapshot(
    val score: Int,
    val isResting: Boolean,
    val isManualRest: Boolean,
    val isAutoResting: Boolean,
    val activeEvents: List<ActiveScoreEventView>,
    val nextScoreDrop: NextScoreDrop?,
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
    const val SCORE_EXPIRY_DAYS = 30L
    const val MAX_PAST_EVENT_DAYS_AGO = 29

    const val INVITE_GAP_DAYS = 3
    const val REMOVE_TO_ADD_GAP_DAYS = 7
    const val REMOVE_GAP_DAYS = 10
    const val FAILED_INVITE_GAP_DAYS = 5

    const val REST_MODE_THRESHOLD = 10
    const val WARN_SCORE_THRESHOLD = 7
    const val MAX_HEALTH_SCORE = 99
    const val MAX_MANUAL_COOLDOWN_DAYS = 30

    private val gson = Gson()
    private val scoreEventListType = object : TypeToken<List<OwnerScoreEvent?>>() {}.type

    fun parseScoreEvents(rawJson: String?): List<OwnerScoreEvent> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return runCatching {
            val parsed: List<OwnerScoreEvent?>? = gson.fromJson(rawJson, scoreEventListType)
            parsed.orEmpty().mapNotNull { item ->
                if (item == null || item.points <= 0 || item.epochDay <= 0L) return@mapNotNull null
                @Suppress("USELESS_CAST")
                val safeId = (item.id as String?)?.trim()?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
                @Suppress("USELESS_CAST")
                val safeReason = ScoreEventReason.normalize(item.reason as String?)
                OwnerScoreEvent(
                    id = safeId,
                    epochDay = item.epochDay,
                    points = item.points.coerceIn(1, MAX_HEALTH_SCORE),
                    reason = safeReason
                )
            }
        }.getOrDefault(emptyList())
    }

    fun serializeScoreEvents(events: List<OwnerScoreEvent>): String {
        if (events.isEmpty()) return "[]"
        return gson.toJson(events)
    }

    fun daysUntilExpiry(eventEpochDay: Long, todayEpochDay: Long): Long =
        (eventEpochDay + SCORE_EXPIRY_DAYS) - todayEpochDay

    fun isEventActive(event: OwnerScoreEvent, todayEpochDay: Long): Boolean =
        event.points > 0 && daysUntilExpiry(event.epochDay, todayEpochDay) > 0L

    /**
     * استخراج لیست رویدادهای فعال در پنجره متحرک ۳۰ روزه.
     * پشتیبانی از رکوردهای قدیمی (v5 بدون scoreEventsJson): اگر لیست خام خالی ولی healthScore > 0 بود،
     * به عنوان یک رویداد دستی به تاریخ امروز در نظر گرفته می‌شود تا امتیاز قبلی از بین نرود.
     */
    fun activeScoreEventViews(
        owner: FamilyOwnerEntity,
        todayEpochDay: Long
    ): List<ActiveScoreEventView> {
        val rawEvents = parseScoreEvents(owner.scoreEventsJson)
        val effectiveSource = if (rawEvents.isEmpty() && owner.healthScore > 0) {
            listOf(
                OwnerScoreEvent(
                    id = "legacy_${owner.id}",
                    epochDay = todayEpochDay,
                    points = owner.healthScore.coerceIn(1, MAX_HEALTH_SCORE),
                    reason = ScoreEventReason.MANUAL
                )
            )
        } else {
            rawEvents
        }

        return effectiveSource
            .mapNotNull { event ->
                val remaining = daysUntilExpiry(event.epochDay, todayEpochDay)
                if (remaining > 0L && event.points > 0) {
                    ActiveScoreEventView(
                        event = event,
                        daysUntilExpiry = remaining.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                    )
                } else {
                    null
                }
            }
            .sortedWith(compareBy<ActiveScoreEventView> { it.daysUntilExpiry }.thenByDescending { it.event.points })
    }

    fun activeHealthScore(owner: FamilyOwnerEntity, todayEpochDay: Long): Int =
        activeScoreEventViews(owner, todayEpochDay)
            .sumOf { it.event.points }
            .coerceIn(0, MAX_HEALTH_SCORE)

    fun nextScoreDrop(owner: FamilyOwnerEntity, todayEpochDay: Long): NextScoreDrop? =
        nextScoreDropFromViews(activeScoreEventViews(owner, todayEpochDay))

    fun nextScoreDropFromViews(views: List<ActiveScoreEventView>): NextScoreDrop? {
        if (views.isEmpty()) return null
        val earliestDays = views.minOf { it.daysUntilExpiry }
        val pointsAtEarliest = views
            .filter { it.daysUntilExpiry == earliestDays }
            .sumOf { it.event.points }
        return if (pointsAtEarliest > 0) {
            NextScoreDrop(pointsToDrop = pointsAtEarliest, inDays = earliestDays)
        } else {
            null
        }
    }

    fun isEffectivelyResting(owner: FamilyOwnerEntity, todayEpochDay: Long): Boolean {
        val activeScore = activeHealthScore(owner, todayEpochDay)
        return activeScore >= REST_MODE_THRESHOLD || owner.isManualRest
    }

    fun remainingCooldownDays(
        lastEventEpochDay: Long?,
        standardDurationDays: Int,
        todayEpochDay: Long
    ): Int {
        if (lastEventEpochDay == null || standardDurationDays <= 0) return 0
        val targetReadyDay = lastEventEpochDay + standardDurationDays.toLong()
        return (targetReadyDay - todayEpochDay).coerceAtLeast(0L).toInt()
    }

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
        val activeViews = activeScoreEventViews(owner, todayEpochDay)
        val activeScore = activeViews.sumOf { it.event.points }.coerceIn(0, MAX_HEALTH_SCORE)
        val autoRest = activeScore >= REST_MODE_THRESHOLD
        val effectiveRest = autoRest || owner.isManualRest
        val nextDrop = nextScoreDropFromViews(activeViews)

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
            score = activeScore,
            isResting = effectiveRest,
            isManualRest = owner.isManualRest,
            isAutoResting = autoRest,
            activeEvents = activeViews,
            nextScoreDrop = nextDrop,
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
     * ثبت اکشن جدید با برچسب تاریخ امروز در پنجره ۳۰ روزه.
     * رویدادهای منقضی‌شده (>۳۰ روز) همزمان پاک‌سازی و امتیاز/حالت استراحت همگام‌سازی می‌شوند.
     * هرگز isLimited یا معلق را تغییر نمی‌دهد.
     */
    fun recordAction(
        owner: FamilyOwnerEntity,
        action: GmailHealthAction,
        todayEpochDay: Long
    ): FamilyOwnerEntity {
        val activeExisting = activeScoreEventViews(owner, todayEpochDay).map { it.event }
        val newEvent = OwnerScoreEvent(
            id = UUID.randomUUID().toString(),
            epochDay = todayEpochDay,
            points = action.points,
            reason = action.eventReason
        )
        val combinedEvents = activeExisting + newEvent
        val syncedScore = combinedEvents.sumOf { it.points }.coerceIn(0, MAX_HEALTH_SCORE)
        val effectiveRest = syncedScore >= REST_MODE_THRESHOLD || owner.isManualRest

        val baseUpdated = owner.copy(
            healthScore = syncedScore,
            isResting = effectiveRest,
            scoreEventsJson = serializeScoreEvents(combinedEvents)
        )

        return when (action) {
            GmailHealthAction.SUCCESSFUL_ADD -> baseUpdated.copy(
                lastInviteEpochDay = maxEpoch(owner.lastInviteEpochDay, todayEpochDay)
            )

            GmailHealthAction.FAILED_INVITE -> baseUpdated.copy(
                lastFailedInviteEpochDay = maxEpoch(owner.lastFailedInviteEpochDay, todayEpochDay)
            )

            GmailHealthAction.ADMIN_REMOVAL -> baseUpdated.copy(
                lastRemoveEpochDay = maxEpoch(owner.lastRemoveEpochDay, todayEpochDay)
            )

            GmailHealthAction.MEMBER_SELF_LEAVE -> baseUpdated
        }
    }

    /**
     * افزودن رویداد امتیاز دستی (حتی برای روزهای گذشته: daysAgo در بازه ۰ تا ۲۹)
     */
    fun addManualScoreEvent(
        owner: FamilyOwnerEntity,
        points: Int,
        daysAgo: Int,
        todayEpochDay: Long,
        reason: String = ScoreEventReason.MANUAL
    ): FamilyOwnerEntity {
        val safePoints = points.coerceIn(1, MAX_HEALTH_SCORE)
        val safeDaysAgo = daysAgo.coerceIn(0, MAX_PAST_EVENT_DAYS_AGO)
        val eventDay = todayEpochDay - safeDaysAgo.toLong()
        val activeExisting = activeScoreEventViews(owner, todayEpochDay).map { it.event }
        val newEvent = OwnerScoreEvent(
            id = UUID.randomUUID().toString(),
            epochDay = eventDay,
            points = safePoints,
            reason = ScoreEventReason.normalize(reason)
        )
        val updatedEvents = (activeExisting + newEvent).filter { isEventActive(it, todayEpochDay) }
        val syncedScore = updatedEvents.sumOf { it.points }.coerceIn(0, MAX_HEALTH_SCORE)
        val effectiveRest = syncedScore >= REST_MODE_THRESHOLD || owner.isManualRest
        return owner.copy(
            healthScore = syncedScore,
            isResting = effectiveRest,
            scoreEventsJson = serializeScoreEvents(updatedEvents)
        )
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

    /**
     * ذخیره کامل کالیبراسیون دستی (لیست رویدادهای فعال ۳۰ روزه + حالت استراحت دستی + فاصله‌های اطمینان)
     */
    fun applyEventsCalibration(
        owner: FamilyOwnerEntity,
        todayEpochDay: Long,
        scoreEvents: List<OwnerScoreEvent>,
        isManualRest: Boolean,
        inviteRemainingDays: Int,
        removeToAddRemainingDays: Int,
        removeRemainingDays: Int,
        failedInviteRemainingDays: Int
    ): FamilyOwnerEntity {
        val prunedEvents = scoreEvents
            .filter { it.points > 0 && it.epochDay > 0L && isEventActive(it, todayEpochDay) }
            .map { ev ->
                ev.copy(
                    id = ev.id.ifBlank { UUID.randomUUID().toString() },
                    points = ev.points.coerceIn(1, MAX_HEALTH_SCORE),
                    reason = ScoreEventReason.normalize(ev.reason)
                )
            }
        val syncedScore = prunedEvents.sumOf { it.points }.coerceIn(0, MAX_HEALTH_SCORE)
        val effectiveRest = syncedScore >= REST_MODE_THRESHOLD || isManualRest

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
            healthScore = syncedScore,
            isResting = effectiveRest,
            isManualRest = isManualRest,
            scoreEventsJson = serializeScoreEvents(prunedEvents),
            lastInviteEpochDay = inviteDay,
            lastRemoveEpochDay = resolvedRemoveDay,
            lastFailedInviteEpochDay = failedDay
        )
    }

    /**
     * حفظ سازگاری با متد کالیبراسیون عددی ساده (ثبت امتیاز کل به صورت یک رویداد دستی امروز)
     */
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
        val events = if (safeScore > 0) {
            listOf(
                OwnerScoreEvent(
                    id = UUID.randomUUID().toString(),
                    epochDay = todayEpochDay,
                    points = safeScore,
                    reason = ScoreEventReason.MANUAL
                )
            )
        } else {
            emptyList()
        }
        val manualRestFlag = isResting && safeScore < REST_MODE_THRESHOLD
        return applyEventsCalibration(
            owner = owner,
            todayEpochDay = todayEpochDay,
            scoreEvents = events,
            isManualRest = manualRestFlag,
            inviteRemainingDays = inviteRemainingDays,
            removeToAddRemainingDays = removeToAddRemainingDays,
            removeRemainingDays = removeRemainingDays,
            failedInviteRemainingDays = failedInviteRemainingDays
        )
    }

    /**
     * رفع استراحت / ریست امتیاز:
     * اگر resetScore = true باشد یا امتیاز فعال به سقف استراحت (>=10) رسیده باشد،
     * تمامی رویدادهای فعال پاک و حالت استراحت دستی خاموش می‌شود تا فمیلی فوراً به تب «فعال» برگردد.
     */
    fun clearRestMode(
        owner: FamilyOwnerEntity,
        resetScore: Boolean = true,
        todayEpochDay: Long = JalaliCalendar.todayEpochDay()
    ): FamilyOwnerEntity {
        val activeScore = activeHealthScore(owner, todayEpochDay)
        val shouldClearEvents = resetScore || activeScore >= REST_MODE_THRESHOLD
        return if (shouldClearEvents) {
            owner.copy(
                healthScore = 0,
                isResting = false,
                isManualRest = false,
                scoreEventsJson = "[]"
            )
        } else {
            val activeEvents = activeScoreEventViews(owner, todayEpochDay).map { it.event }
            owner.copy(
                healthScore = activeScore,
                isResting = false,
                isManualRest = false,
                scoreEventsJson = serializeScoreEvents(activeEvents)
            )
        }
    }

    fun matchesFilterTab(
        owner: FamilyOwnerEntity,
        tab: OwnerFilterTab,
        todayEpochDay: Long = JalaliCalendar.todayEpochDay()
    ): Boolean {
        val restingNow = isEffectivelyResting(owner, todayEpochDay)
        return when (tab) {
            OwnerFilterTab.ALL -> true
            OwnerFilterTab.ACTIVE -> owner.isActive && !owner.isLimited && !restingNow
            OwnerFilterTab.RESTING -> owner.isActive && restingNow
            OwnerFilterTab.FLAGGED -> owner.isActive && owner.isLimited
        }
    }

    private fun maxEpoch(existing: Long?, candidate: Long): Long =
        if (existing == null) candidate else maxOf(existing, candidate)
}
