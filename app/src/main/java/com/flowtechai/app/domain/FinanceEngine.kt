package com.flowtechai.app.domain

import com.flowtechai.app.data.db.AccountStatus
import com.flowtechai.app.data.db.CustomSaleEntity
import com.flowtechai.app.data.db.ExpenseEntity
import com.flowtechai.app.data.db.FamilyMemberEntity
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.data.db.QuickProfitEntity
import com.flowtechai.app.data.db.ReplacementLogEntity
import com.flowtechai.app.data.db.RevenueModel
import com.flowtechai.app.data.db.VpnSaleEntity
import com.flowtechai.app.util.JalaliCalendar
import kotlin.math.roundToLong

enum class TimeRangeFilter(val label: String) {
    TODAY("امروز"),
    LAST_7_DAYS("۷ روز اخیر"),
    THIS_MONTH("این ماه"),
    ALL_TIME("کل")
}

enum class LedgerItemCategory {
    GEMINI,
    VPN,
    CUSTOM,
    QUICK_PROFIT,
    EXPENSE,
    REFUND
}

data class DailyLedgerEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Long,
    val category: LedgerItemCategory,
    val isPositive: Boolean = true
)

data class DailyLedgerSummary(
    val epochDay: Long,
    val geminiIncome: Long,
    val vpnIncome: Long,
    val customIncome: Long,
    val quickProfitIncome: Long = 0L,
    val totalIncome: Long,
    val totalExpensesAndRefunds: Long,
    val netDayIncome: Long,
    val entries: List<DailyLedgerEntry>
)

data class DailyTrendPoint(
    val epochDay: Long,
    val shortLabel: String,
    val totalIncome: Long,
    val netIncome: Long
)

data class PeriodFinancialSummary(
    val range: TimeRangeFilter,
    val realizedTotal: Long,
    val potentialTotal: Long,
    val remainingUnrealized: Long,
    val netProfit: Long,
    val totalCostsAndExpenses: Long,
    val geminiRealized: Long,
    val geminiPotential: Long,
    val geminiDailyRunRateToday: Long,
    val activeGeminiMembersCount: Int,
    val expiringSoonMembersCount: Int,
    val vpnRealized: Long,
    val vpnSalesCount: Int,
    val customRealized: Long,
    val customPotential: Long,
    val customSalesCount: Int,
    val quickProfitTotal: Long = 0L,
    val quickProfitCount: Int = 0,
    val cumulativeRealizedTotal: Long = realizedTotal,
    val cumulativePotentialTotal: Long = potentialTotal,
    val realizationPercent: Float = 0f,
    val geminiRealizationPercent: Float = 0f
)

object FinanceEngine {

    fun memberEffectiveEndDay(member: FamilyMemberEntity): Long {
        return if (member.status == AccountStatus.ACTIVE) {
            member.endEpochDay
        } else {
            val stopDay = member.stoppedEpochDay ?: member.startEpochDay
            minOf(member.endEpochDay, stopDay - 1L)
        }
    }

    fun memberAccruedUpTo(member: FamilyMemberEntity, asOfDay: Long): Long {
        val effEnd = memberEffectiveEndDay(member)
        if (effEnd < member.startEpochDay || asOfDay < member.startEpochDay) return 0L
        val elapsedDays = (minOf(asOfDay, effEnd) - member.startEpochDay + 1L).coerceAtLeast(0L)
        val totalDays = member.durationDays.coerceAtLeast(1).toLong()
        if (elapsedDays >= totalDays && member.status == AccountStatus.ACTIVE) {
            return member.salePrice
        }
        return ((member.salePrice.toDouble() * elapsedDays) / totalDays.toDouble()).roundToLong()
    }

    fun memberEarningOnDay(member: FamilyMemberEntity, epochDay: Long): Long {
        val upToToday = memberAccruedUpTo(member, epochDay)
        val upToYesterday = memberAccruedUpTo(member, epochDay - 1L)
        return (upToToday - upToYesterday).coerceAtLeast(0L)
    }

    fun memberEarningInRange(member: FamilyMemberEntity, rangeStart: Long, rangeEnd: Long): Long {
        val accruedEnd = memberAccruedUpTo(member, rangeEnd)
        val accruedBeforeStart = if (rangeStart == Long.MIN_VALUE) 0L else memberAccruedUpTo(member, rangeStart - 1L)
        return (accruedEnd - accruedBeforeStart).coerceAtLeast(0L)
    }

    fun memberRefundClawback(member: FamilyMemberEntity): Long {
        if (member.refundAmount <= 0L) return 0L
        val stopDay = member.stoppedEpochDay ?: member.startEpochDay
        val accruedBeforeStop = memberAccruedUpTo(member, stopDay - 1L)
        val netKept = (member.salePrice - member.refundAmount).coerceAtLeast(0L)
        return (accruedBeforeStop - netKept).coerceAtLeast(0L)
    }

    fun customSaleEffectiveEndDay(sale: CustomSaleEntity): Long {
        return if (sale.status == AccountStatus.ACTIVE) {
            sale.endEpochDay
        } else {
            val stopDay = sale.stoppedEpochDay ?: sale.saleEpochDay
            minOf(sale.endEpochDay, stopDay - 1L)
        }
    }

    fun customSaleAccruedUpTo(sale: CustomSaleEntity, asOfDay: Long): Long {
        if (sale.revenueModel == RevenueModel.INSTANT) {
            return if (sale.saleEpochDay <= asOfDay) sale.profit else 0L
        }
        val effEnd = customSaleEffectiveEndDay(sale)
        if (effEnd < sale.saleEpochDay || asOfDay < sale.saleEpochDay) return 0L
        val elapsedDays = (minOf(asOfDay, effEnd) - sale.saleEpochDay + 1L).coerceAtLeast(0L)
        val totalDays = sale.durationDays.coerceAtLeast(1).toLong()
        if (elapsedDays >= totalDays && sale.status == AccountStatus.ACTIVE) {
            return sale.profit
        }
        return ((sale.profit.toDouble() * elapsedDays) / totalDays.toDouble()).roundToLong()
    }

    fun customSaleEarningOnDay(sale: CustomSaleEntity, epochDay: Long): Long {
        if (sale.revenueModel == RevenueModel.INSTANT) {
            return if (sale.saleEpochDay == epochDay) sale.profit else 0L
        }
        val upToToday = customSaleAccruedUpTo(sale, epochDay)
        val upToYesterday = customSaleAccruedUpTo(sale, epochDay - 1L)
        return (upToToday - upToYesterday).coerceAtLeast(0L)
    }

    fun customSaleEarningInRange(sale: CustomSaleEntity, rangeStart: Long, rangeEnd: Long): Long {
        if (sale.revenueModel == RevenueModel.INSTANT) {
            return if (sale.saleEpochDay in rangeStart..rangeEnd) sale.profit else 0L
        }
        val accruedEnd = customSaleAccruedUpTo(sale, rangeEnd)
        val accruedBeforeStart = if (rangeStart == Long.MIN_VALUE) 0L else customSaleAccruedUpTo(sale, rangeStart - 1L)
        return (accruedEnd - accruedBeforeStart).coerceAtLeast(0L)
    }

    fun customSaleRefundClawback(sale: CustomSaleEntity): Long {
        if (sale.refundAmount <= 0L) return 0L
        if (sale.revenueModel == RevenueModel.INSTANT) {
            return sale.refundAmount.coerceAtLeast(0L)
        }
        val stopDay = sale.stoppedEpochDay ?: sale.saleEpochDay
        val accruedBeforeStop = customSaleAccruedUpTo(sale, stopDay - 1L)
        val netKept = (sale.profit - sale.refundAmount).coerceAtLeast(0L)
        return (accruedBeforeStop - netKept).coerceAtLeast(0L)
    }

    fun resolveRangeBounds(filter: TimeRangeFilter, todayEpochDay: Long): Pair<Long, Long> {
        return when (filter) {
            TimeRangeFilter.TODAY -> todayEpochDay to todayEpochDay
            TimeRangeFilter.LAST_7_DAYS -> (todayEpochDay - 6L) to todayEpochDay
            TimeRangeFilter.THIS_MONTH -> JalaliCalendar.startOfCurrentJalaliMonthEpochDay(todayEpochDay) to todayEpochDay
            TimeRangeFilter.ALL_TIME -> Long.MIN_VALUE to todayEpochDay
        }
    }

    private fun computePercent(realized: Long, potential: Long): Float {
        if (potential <= 0L) return 0f
        return ((realized.toDouble() / potential.toDouble()) * 100.0)
            .coerceIn(0.0, 100.0)
            .toFloat()
    }

    fun computePeriodSummary(
        filter: TimeRangeFilter,
        todayEpochDay: Long,
        owners: List<FamilyOwnerEntity>,
        members: List<FamilyMemberEntity>,
        replacementLogs: List<ReplacementLogEntity>,
        vpnSales: List<VpnSaleEntity>,
        customSales: List<CustomSaleEntity>,
        expenses: List<ExpenseEntity>,
        quickProfits: List<QuickProfitEntity> = emptyList()
    ): PeriodFinancialSummary {
        val (rangeStart, rangeEnd) = resolveRangeBounds(filter, todayEpochDay)

        // ۱. درآمد جمنای فمیلی (بازه انتخابی + تجمعی از روز شروع تا امروز)
        var geminiRealized = 0L
        var geminiPotential = 0L
        var cumulativeGeminiRealized = 0L
        var cumulativeGeminiPotential = 0L
        var geminiRemainingUnrealized = 0L
        var geminiDailyRunRateToday = 0L
        var activeGeminiCount = 0
        var expiringSoonCount = 0
        var geminiClawbackInRange = 0L
        var cumulativeGeminiClawback = 0L
        var memberCostsInRange = 0L

        for (m in members) {
            geminiRealized += memberEarningInRange(m, rangeStart, rangeEnd)
            val accruedToToday = memberAccruedUpTo(m, todayEpochDay)
            cumulativeGeminiRealized += accruedToToday

            val effEnd = memberEffectiveEndDay(m)
            val isActiveToday = m.status == AccountStatus.ACTIVE && todayEpochDay in m.startEpochDay..m.endEpochDay
            if (isActiveToday) {
                activeGeminiCount++
                geminiDailyRunRateToday += memberEarningOnDay(m, todayEpochDay)
                val remainingDays = m.endEpochDay - todayEpochDay
                if (remainingDays in 0L..3L) {
                    expiringSoonCount++
                }
            }

            val netContractValue = (m.salePrice - m.refundAmount).coerceAtLeast(0L)
            cumulativeGeminiPotential += netContractValue

            val overlapsRange = (filter == TimeRangeFilter.ALL_TIME) ||
                (m.startEpochDay <= rangeEnd && effEnd >= rangeStart)
            if (overlapsRange) {
                geminiPotential += netContractValue
            }

            if (m.status == AccountStatus.ACTIVE && m.endEpochDay > todayEpochDay) {
                geminiRemainingUnrealized += (m.salePrice - accruedToToday).coerceAtLeast(0L)
            }

            val clawback = memberRefundClawback(m)
            if (clawback > 0L) {
                val refundDay = m.stoppedEpochDay ?: m.startEpochDay
                if (refundDay <= todayEpochDay) {
                    cumulativeGeminiClawback += clawback
                }
                if (refundDay in rangeStart..rangeEnd) {
                    geminiClawbackInRange += clawback
                }
            }

            if (m.costPrice > 0L && m.startEpochDay in rangeStart..rangeEnd) {
                memberCostsInRange += m.costPrice
            }
        }
        val netGeminiRealized = (geminiRealized - geminiClawbackInRange).coerceAtLeast(0L)
        val netCumulativeGeminiRealized = (cumulativeGeminiRealized - cumulativeGeminiClawback).coerceAtLeast(0L)

        // ۲. درآمد فیلترشکن (سود آنی)
        var vpnRealized = 0L
        var cumulativeVpnRealized = 0L
        var vpnCount = 0
        for (sale in vpnSales) {
            if (sale.saleEpochDay <= todayEpochDay) {
                cumulativeVpnRealized += sale.profit
            }
            if (sale.saleEpochDay in rangeStart..rangeEnd) {
                vpnRealized += sale.profit
                vpnCount++
            }
        }

        // ۳. درآمد محصولات اضافه‌شده
        var customRealized = 0L
        var customPotential = 0L
        var cumulativeCustomRealized = 0L
        var cumulativeCustomPotential = 0L
        var customRemainingUnrealized = 0L
        var customCount = 0
        var customClawbackInRange = 0L
        var cumulativeCustomClawback = 0L

        for (sale in customSales) {
            customRealized += customSaleEarningInRange(sale, rangeStart, rangeEnd)
            val accruedToToday = customSaleAccruedUpTo(sale, todayEpochDay)
            cumulativeCustomRealized += accruedToToday

            if (sale.saleEpochDay in rangeStart..rangeEnd || filter == TimeRangeFilter.ALL_TIME) {
                customCount++
            }

            val effEnd = customSaleEffectiveEndDay(sale)
            val netValue = (sale.profit - sale.refundAmount).coerceAtLeast(0L)
            cumulativeCustomPotential += netValue

            val overlaps = (filter == TimeRangeFilter.ALL_TIME) ||
                (sale.revenueModel == RevenueModel.INSTANT && sale.saleEpochDay in rangeStart..rangeEnd) ||
                (sale.revenueModel == RevenueModel.DAILY_ACCRUAL && sale.saleEpochDay <= rangeEnd && effEnd >= rangeStart)

            if (overlaps) {
                customPotential += netValue
            }

            if (sale.revenueModel == RevenueModel.DAILY_ACCRUAL &&
                sale.status == AccountStatus.ACTIVE &&
                sale.endEpochDay > todayEpochDay
            ) {
                customRemainingUnrealized += (sale.profit - accruedToToday).coerceAtLeast(0L)
            }

            val clawback = customSaleRefundClawback(sale)
            if (clawback > 0L) {
                val refundDay = sale.stoppedEpochDay ?: sale.saleEpochDay
                if (refundDay <= todayEpochDay) {
                    cumulativeCustomClawback += clawback
                }
                if (refundDay in rangeStart..rangeEnd) {
                    customClawbackInRange += clawback
                }
            }
        }
        val netCustomRealized = (customRealized - customClawbackInRange).coerceAtLeast(0L)
        val netCumulativeCustomRealized = (cumulativeCustomRealized - cumulativeCustomClawback).coerceAtLeast(0L)

        // ۴. سود سریع دستی (Quick Profits)
        var quickProfitInRange = 0L
        var quickProfitCountInRange = 0
        var cumulativeQuickProfit = 0L
        for (qp in quickProfits) {
            if (qp.epochDay <= todayEpochDay) {
                cumulativeQuickProfit += qp.amount
            }
            if (qp.epochDay in rangeStart..rangeEnd) {
                quickProfitInRange += qp.amount
                quickProfitCountInRange++
            }
        }

        // ۵. هزینه‌ها
        val generalExpenses = expenses
            .filter { it.epochDay in rangeStart..rangeEnd }
            .sumOf { it.amount }
        val ownerCosts = owners
            .filter { it.ownerCost > 0L && it.createdEpochDay in rangeStart..rangeEnd }
            .sumOf { it.ownerCost }
        val replacementCosts = replacementLogs
            .filter { it.replacementCost > 0L && it.replacedEpochDay in rangeStart..rangeEnd }
            .sumOf { it.replacementCost }

        val totalCostsAndExpenses = generalExpenses + ownerCosts + replacementCosts + memberCostsInRange
        val realizedTotal = netGeminiRealized + vpnRealized + netCustomRealized + quickProfitInRange
        val potentialTotal = geminiPotential + vpnRealized + customPotential + quickProfitInRange
        val remainingUnrealized = geminiRemainingUnrealized + customRemainingUnrealized
        val netProfit = realizedTotal - totalCostsAndExpenses

        val cumulativeRealizedTotal = netCumulativeGeminiRealized + cumulativeVpnRealized + netCumulativeCustomRealized + cumulativeQuickProfit
        val cumulativePotentialTotal = cumulativeGeminiPotential + cumulativeVpnRealized + cumulativeCustomPotential + cumulativeQuickProfit

        val realizationPercent = computePercent(cumulativeRealizedTotal, cumulativePotentialTotal)
        val geminiRealizationPercent = computePercent(netCumulativeGeminiRealized, cumulativeGeminiPotential)

        return PeriodFinancialSummary(
            range = filter,
            realizedTotal = realizedTotal,
            potentialTotal = potentialTotal,
            remainingUnrealized = remainingUnrealized,
            netProfit = netProfit,
            totalCostsAndExpenses = totalCostsAndExpenses,
            geminiRealized = netGeminiRealized,
            geminiPotential = geminiPotential,
            geminiDailyRunRateToday = geminiDailyRunRateToday,
            activeGeminiMembersCount = activeGeminiCount,
            expiringSoonMembersCount = expiringSoonCount,
            vpnRealized = vpnRealized,
            vpnSalesCount = vpnCount,
            customRealized = netCustomRealized,
            customPotential = customPotential,
            customSalesCount = customCount,
            quickProfitTotal = quickProfitInRange,
            quickProfitCount = quickProfitCountInRange,
            cumulativeRealizedTotal = cumulativeRealizedTotal,
            cumulativePotentialTotal = cumulativePotentialTotal,
            realizationPercent = realizationPercent,
            geminiRealizationPercent = geminiRealizationPercent
        )
    }

    fun computeDailyLedger(
        targetEpochDay: Long,
        owners: List<FamilyOwnerEntity>,
        members: List<FamilyMemberEntity>,
        replacementLogs: List<ReplacementLogEntity>,
        vpnSales: List<VpnSaleEntity>,
        customSales: List<CustomSaleEntity>,
        expenses: List<ExpenseEntity>,
        quickProfits: List<QuickProfitEntity> = emptyList()
    ): DailyLedgerSummary {
        val entries = mutableListOf<DailyLedgerEntry>()
        var geminiSum = 0L
        var vpnSum = 0L
        var customSum = 0L
        var quickProfitSum = 0L
        var expenseAndRefundSum = 0L

        for (m in members) {
            val daily = memberEarningOnDay(m, targetEpochDay)
            if (daily > 0L) {
                geminiSum += daily
                val dayIndex = (targetEpochDay - m.startEpochDay + 1L).coerceAtLeast(1L)
                val dayIndexFa = JalaliCalendar.toPersianDigits(dayIndex.toString())
                val durFa = JalaliCalendar.toPersianDigits(m.durationDays.toString())
                entries.add(
                    DailyLedgerEntry(
                        id = "gm_${m.id}_$targetEpochDay",
                        title = "جمنای فمیلی • ${m.memberEmail}",
                        subtitle = "سهم روز $dayIndexFa از $durFa (کل قرارداد ${JalaliCalendar.formatToman(m.salePrice)})",
                        amount = daily,
                        category = LedgerItemCategory.GEMINI,
                        isPositive = true
                    )
                )
            }
            val clawback = memberRefundClawback(m)
            if (m.refundAmount > 0L && (m.stoppedEpochDay ?: m.startEpochDay) == targetEpochDay) {
                if (clawback > 0L) {
                    expenseAndRefundSum += clawback
                    entries.add(
                        DailyLedgerEntry(
                            id = "gm_ref_${m.id}_$targetEpochDay",
                            title = "کسر عودت وجه جمنای • ${m.memberEmail}",
                            subtitle = "کل عودت: ${JalaliCalendar.formatToman(m.refundAmount)} (کسر از محقق‌شده قبلی)",
                            amount = clawback,
                            category = LedgerItemCategory.REFUND,
                            isPositive = false
                        )
                    )
                } else {
                    entries.add(
                        DailyLedgerEntry(
                            id = "gm_stop_${m.id}_$targetEpochDay",
                            title = "توقف روزشمار • ${m.memberEmail}",
                            subtitle = "عودت ${JalaliCalendar.formatToman(m.refundAmount)} از سهم روزهای آینده (بدون کسر از گذشته)",
                            amount = 0L,
                            category = LedgerItemCategory.REFUND,
                            isPositive = false
                        )
                    )
                }
            }
        }

        for (v in vpnSales) {
            if (v.saleEpochDay == targetEpochDay) {
                vpnSum += v.profit
                val customerInfo = v.customerTelegramId.ifBlank { v.accountIdentifier.ifBlank { "فروش مستقیم" } }
                entries.add(
                    DailyLedgerEntry(
                        id = "vpn_${v.id}",
                        title = "${v.planName} (سود آنی)",
                        subtitle = "فروش ${JalaliCalendar.formatToman(v.salePrice)} • $customerInfo",
                        amount = v.profit,
                        category = LedgerItemCategory.VPN,
                        isPositive = true
                    )
                )
            }
        }

        for (c in customSales) {
            val earned = customSaleEarningOnDay(c, targetEpochDay)
            if (earned > 0L) {
                customSum += earned
                val subtitle = if (c.revenueModel == RevenueModel.INSTANT) {
                    "سود آنی • مبلغ فروش ${JalaliCalendar.formatToman(c.salePrice)}"
                } else {
                    val dayIndex = (targetEpochDay - c.saleEpochDay + 1L).coerceAtLeast(1L)
                    "سهم روز ${JalaliCalendar.toPersianDigits(dayIndex.toString())} از ${JalaliCalendar.toPersianDigits(c.durationDays.toString())}"
                }
                entries.add(
                    DailyLedgerEntry(
                        id = "cus_${c.id}_$targetEpochDay",
                        title = c.productName,
                        subtitle = subtitle,
                        amount = earned,
                        category = LedgerItemCategory.CUSTOM,
                        isPositive = true
                    )
                )
            }
            val clawback = customSaleRefundClawback(c)
            if (clawback > 0L && (c.stoppedEpochDay ?: c.saleEpochDay) == targetEpochDay) {
                expenseAndRefundSum += clawback
                entries.add(
                    DailyLedgerEntry(
                        id = "cus_ref_${c.id}",
                        title = "عودت وجه • ${c.productName}",
                        subtitle = "کسر از سود محقق‌شده",
                        amount = clawback,
                        category = LedgerItemCategory.REFUND,
                        isPositive = false
                    )
                )
            }
        }

        for (e in expenses) {
            if (e.epochDay == targetEpochDay) {
                expenseAndRefundSum += e.amount
                entries.add(
                    DailyLedgerEntry(
                        id = "exp_${e.id}",
                        title = "هزینه • ${e.title}",
                        subtitle = e.category.ifBlank { "هزینه جانبی" },
                        amount = e.amount,
                        category = LedgerItemCategory.EXPENSE,
                        isPositive = false
                    )
                )
            }
        }

        for (o in owners) {
            if (o.ownerCost > 0L && o.createdEpochDay == targetEpochDay) {
                expenseAndRefundSum += o.ownerCost
                entries.add(
                    DailyLedgerEntry(
                        id = "own_cost_${o.id}",
                        title = "هزینه اکانت Owner • ${o.ownerEmail}",
                        subtitle = "بهای تمام‌شده اکانت مادر فمیلی",
                        amount = o.ownerCost,
                        category = LedgerItemCategory.EXPENSE,
                        isPositive = false
                    )
                )
            }
        }

        for (r in replacementLogs) {
            if (r.replacementCost > 0L && r.replacedEpochDay == targetEpochDay) {
                expenseAndRefundSum += r.replacementCost
                entries.add(
                    DailyLedgerEntry(
                        id = "rep_cost_${r.id}",
                        title = "هزینه گارانتی • ${r.memberEmail}",
                        subtitle = "جایگزینی به ${r.newOwnerEmail}",
                        amount = r.replacementCost,
                        category = LedgerItemCategory.EXPENSE,
                        isPositive = false
                    )
                )
            }
        }

        for (qp in quickProfits) {
            if (qp.epochDay == targetEpochDay) {
                quickProfitSum += qp.amount
                entries.add(
                    DailyLedgerEntry(
                        id = "qp_${qp.id}",
                        title = "سود سریع (دستی)",
                        subtitle = "ثبت‌شده با دکمه افزودن سود",
                        amount = qp.amount,
                        category = LedgerItemCategory.QUICK_PROFIT,
                        isPositive = true
                    )
                )
            }
        }

        val totalIncome = geminiSum + vpnSum + customSum + quickProfitSum
        val netDay = totalIncome - expenseAndRefundSum

        return DailyLedgerSummary(
            epochDay = targetEpochDay,
            geminiIncome = geminiSum,
            vpnIncome = vpnSum,
            customIncome = customSum,
            quickProfitIncome = quickProfitSum,
            totalIncome = totalIncome,
            totalExpensesAndRefunds = expenseAndRefundSum,
            netDayIncome = netDay,
            entries = entries
        )
    }

    fun computeDailyTrend(
        endEpochDay: Long,
        daysCount: Int = 14,
        owners: List<FamilyOwnerEntity>,
        members: List<FamilyMemberEntity>,
        replacementLogs: List<ReplacementLogEntity>,
        vpnSales: List<VpnSaleEntity>,
        customSales: List<CustomSaleEntity>,
        expenses: List<ExpenseEntity>,
        quickProfits: List<QuickProfitEntity> = emptyList()
    ): List<DailyTrendPoint> {
        val safeDays = daysCount.coerceAtLeast(2)
        val startDay = endEpochDay - (safeDays - 1)
        return (0 until safeDays).map { offset ->
            val day = startDay + offset
            val ledger = computeDailyLedger(
                targetEpochDay = day,
                owners = owners,
                members = members,
                replacementLogs = replacementLogs,
                vpnSales = vpnSales,
                customSales = customSales,
                expenses = expenses,
                quickProfits = quickProfits
            )
            val jalali = JalaliCalendar.epochDayToJalali(day)
            DailyTrendPoint(
                epochDay = day,
                shortLabel = JalaliCalendar.toPersianDigits("${jalali.day}/${jalali.month}"),
                totalIncome = ledger.totalIncome,
                netIncome = ledger.netDayIncome
            )
        }
    }
}
