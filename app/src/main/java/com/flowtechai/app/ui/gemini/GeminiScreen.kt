package com.flowtechai.app.ui.gemini

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowtechai.app.data.db.AccountStatus
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.data.db.ReplacementLogEntity
import com.flowtechai.app.domain.GmailHealthAction
import com.flowtechai.app.domain.GmailHealthEngine
import com.flowtechai.app.domain.InvoicePayload
import com.flowtechai.app.domain.MemberRemovalReason
import com.flowtechai.app.domain.OwnerFilterTab
import com.flowtechai.app.ui.components.ConfirmDeleteDialog
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentCyan
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgCard
import com.flowtechai.app.ui.theme.BgDeep
import com.flowtechai.app.ui.theme.CooldownChipBg
import com.flowtechai.app.ui.theme.CooldownChipBorder
import com.flowtechai.app.ui.theme.CooldownChipText
import com.flowtechai.app.ui.theme.DangerRose
import com.flowtechai.app.ui.theme.FlowAccentBrush
import com.flowtechai.app.ui.theme.FlowDivider
import com.flowtechai.app.ui.theme.FlowGlassCard
import com.flowtechai.app.ui.theme.GlassBorder
import com.flowtechai.app.ui.theme.IsDarkTheme
import com.flowtechai.app.ui.theme.LimitBadgeBg
import com.flowtechai.app.ui.theme.LimitBadgeBorder
import com.flowtechai.app.ui.theme.LimitBadgeText
import com.flowtechai.app.ui.theme.OnAccent
import com.flowtechai.app.ui.theme.OnGradient
import com.flowtechai.app.ui.theme.ProfitGreen
import com.flowtechai.app.ui.theme.RestBadgeBg
import com.flowtechai.app.ui.theme.RestBadgeBorder
import com.flowtechai.app.ui.theme.RestBadgeText
import com.flowtechai.app.ui.theme.RetestBadgeBg
import com.flowtechai.app.ui.theme.RetestBadgeBorder
import com.flowtechai.app.ui.theme.RetestBadgeText
import com.flowtechai.app.ui.theme.ScoreSafeBg
import com.flowtechai.app.ui.theme.ScoreSafeBorder
import com.flowtechai.app.ui.theme.ScoreSafeText
import com.flowtechai.app.ui.theme.ScoreWarnBg
import com.flowtechai.app.ui.theme.ScoreWarnBorder
import com.flowtechai.app.ui.theme.ScoreWarnText
import com.flowtechai.app.ui.theme.SuccessChipBg
import com.flowtechai.app.ui.theme.SuccessChipBorder
import com.flowtechai.app.ui.theme.SuccessChipText
import com.flowtechai.app.ui.theme.SurfaceInset
import com.flowtechai.app.ui.theme.TextMuted
import com.flowtechai.app.ui.theme.TextPrimary
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.ui.theme.WarningAmber
import com.flowtechai.app.util.JalaliCalendar

@Composable
fun GeminiScreen(
    viewModel: GeminiViewModel,
    onIssueInvoice: (InvoicePayload) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var subTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedFilterOrdinal by rememberSaveable { mutableIntStateOf(OwnerFilterTab.ALL.ordinal) }
    val selectedFilterTab = OwnerFilterTab.entries.getOrElse(selectedFilterOrdinal) { OwnerFilterTab.ALL }
    var isCompactGridView by rememberSaveable { mutableStateOf(false) }

    var showAddOwnerDialog by remember { mutableStateOf(false) }
    var editingOwner by remember { mutableStateOf<FamilyOwnerEntity?>(null) }
    var deletingOwner by remember { mutableStateOf<OwnerWithSlots?>(null) }
    var bulkMigratingOwner by remember { mutableStateOf<OwnerWithSlots?>(null) }
    var managingLimitOwnerId by remember { mutableStateOf<Long?>(null) }
    var managingHealthOwnerId by remember { mutableStateOf<Long?>(null) }
    var pendingAddWarningOwnerId by remember { mutableStateOf<Long?>(null) }
    var selectedOwnerIdForSheet by remember { mutableStateOf<Long?>(null) }

    // تفکیک افزودن عضو از یک Owner مشخص (Fix 1) در برابر دکمه فروش کلی بالا (Fix 2)
    var preselectedOwnerIdForAdd by remember { mutableStateOf<Long?>(null) }
    var addMemberInitialOwnerId by remember { mutableStateOf<Long?>(null) }
    var confirmedWarningOwnerId by remember { mutableStateOf<Long?>(null) }
    var showAddMemberDialog by remember { mutableStateOf(false) }

    var selectedMemberForActions by remember { mutableStateOf<MemberUiModel?>(null) }
    var editingMember by remember { mutableStateOf<MemberUiModel?>(null) }
    var renewingMember by remember { mutableStateOf<MemberUiModel?>(null) }
    var replacingSingleMember by remember { mutableStateOf<MemberUiModel?>(null) }
    var refundingMember by remember { mutableStateOf<MemberUiModel?>(null) }
    var deletingMember by remember { mutableStateOf<MemberUiModel?>(null) }

    val filteredOwners = remember(state.ownersWithSlots, selectedFilterTab) {
        GeminiViewModel.filterOwnersByTab(state.ownersWithSlots, selectedFilterTab)
    }

    val requestAddMemberForSpecificOwner: (OwnerWithSlots) -> Unit = { ownerSlot ->
        if (ownerSlot.hasAddWarnings) {
            pendingAddWarningOwnerId = ownerSlot.owner.id
        } else {
            confirmedWarningOwnerId = null
            preselectedOwnerIdForAdd = ownerSlot.owner.id
            addMemberInitialOwnerId = ownerSlot.owner.id
            showAddMemberDialog = true
        }
    }

    val handleQuickFailedInvite: (OwnerWithSlots) -> Unit = { ownerSlot ->
        val projectedScore = (ownerSlot.health.score + GmailHealthAction.FAILED_INVITE.points)
            .coerceAtMost(GmailHealthEngine.MAX_HEALTH_SCORE)
        val enteredRest = !ownerSlot.health.isResting && projectedScore >= GmailHealthEngine.REST_MODE_THRESHOLD
        viewModel.recordOwnerHealthAction(ownerSlot.owner, GmailHealthAction.FAILED_INVITE)
        val scoreFa = JalaliCalendar.toPersianDigits(projectedScore.toString())
        val msg = if (enteredRest) {
            "دعوت ناموفق ثبت شد (+۳ • فاصله ۵ روز) • فمیلی وارد حالت استراحت شد (امتیاز $scoreFa/۱۰)"
        } else {
            "دعوت ناموفق ثبت شد (+۳ امتیاز • فاصله ۵ روزه فعال شد)"
        }
        onShowMessage(msg)
    }

    if (showAddOwnerDialog || editingOwner != null) {
        val currentEditing = editingOwner
        AddOrEditOwnerDialog(
            existing = currentEditing,
            onDismiss = {
                showAddOwnerDialog = false
                editingOwner = null
            },
            onOpenHealthSetup = if (currentEditing != null) {
                {
                    val targetId = currentEditing.id
                    showAddOwnerDialog = false
                    editingOwner = null
                    managingHealthOwnerId = targetId
                }
            } else null,
            onSave = { email, label, cost, slots, createdDay, isActive, notes, isLimited, limitDurationDays ->
                viewModel.saveOwner(
                    existing = currentEditing,
                    ownerEmail = email,
                    label = label,
                    ownerCost = cost,
                    maxSlots = slots,
                    createdEpochDay = createdDay,
                    isActive = isActive,
                    notes = notes,
                    isLimited = isLimited,
                    limitDurationDays = limitDurationDays
                )
                onShowMessage(if (currentEditing == null) "Family Owner جدید اضافه شد" else "اطلاعات فمیلی ذخیره شد")
                showAddOwnerDialog = false
                editingOwner = null
            }
        )
    }

    LaunchedEffect(selectedOwnerIdForSheet, state.ownersWithSlots) {
        val targetId = selectedOwnerIdForSheet
        if (targetId != null && state.ownersWithSlots.none { it.owner.id == targetId }) {
            selectedOwnerIdForSheet = null
        }
    }

    LaunchedEffect(managingLimitOwnerId, state.ownersWithSlots) {
        val targetId = managingLimitOwnerId
        if (targetId != null && state.ownersWithSlots.none { it.owner.id == targetId }) {
            managingLimitOwnerId = null
        }
    }

    LaunchedEffect(managingHealthOwnerId, state.ownersWithSlots) {
        val targetId = managingHealthOwnerId
        if (targetId != null && state.ownersWithSlots.none { it.owner.id == targetId }) {
            managingHealthOwnerId = null
        }
    }

    LaunchedEffect(pendingAddWarningOwnerId, state.ownersWithSlots) {
        val targetId = pendingAddWarningOwnerId
        if (targetId != null && state.ownersWithSlots.none { it.owner.id == targetId }) {
            pendingAddWarningOwnerId = null
        }
    }

    val managingLimitOwner = managingLimitOwnerId?.let { targetId ->
        state.ownersWithSlots.firstOrNull { it.owner.id == targetId }
    }
    managingLimitOwner?.let { target ->
        OwnerLimitDialog(
            ownerSlot = target,
            todayEpochDay = state.todayEpochDay,
            onDismiss = { managingLimitOwnerId = null },
            onSetOrResetLimit = { days ->
                viewModel.setOwnerLimited(target.owner, days)
                managingLimitOwnerId = null
                val daysFa = JalaliCalendar.toPersianDigits(days.toString())
                onShowMessage("وضعیت لیمیت برای $daysFa روز تنظیم شد")
            },
            onClearLimit = {
                viewModel.clearOwnerLimited(target.owner)
                managingLimitOwnerId = null
                onShowMessage("حالت لیمیت فمیلی رفع شد")
            }
        )
    }

    val managingHealthOwner = managingHealthOwnerId?.let { targetId ->
        state.ownersWithSlots.firstOrNull { it.owner.id == targetId }
    }
    managingHealthOwner?.let { target ->
        OwnerHealthDialog(
            ownerSlot = target,
            todayEpochDay = state.todayEpochDay,
            onDismiss = { managingHealthOwnerId = null },
            onSaveCalibration = { scoreEvents, isManualRest, inviteDays, remToAddDays, remDays, failedDays ->
                viewModel.saveOwnerHealthCalibration(
                    owner = target.owner,
                    scoreEvents = scoreEvents,
                    isManualRest = isManualRest,
                    inviteRemainingDays = inviteDays,
                    removeToAddRemainingDays = remToAddDays,
                    removeRemainingDays = remDays,
                    failedInviteRemainingDays = failedDays
                )
                managingHealthOwnerId = null
                onShowMessage("تنظیمات سلامت و پنجره ۳۰ روزه ذخیره شد")
            }
        )
    }

    val pendingWarningOwner = pendingAddWarningOwnerId?.let { targetId ->
        state.ownersWithSlots.firstOrNull { it.owner.id == targetId }
    }
    pendingWarningOwner?.let { target ->
        OwnerAddWarningDialog(
            ownerSlot = target,
            onDismiss = { pendingAddWarningOwnerId = null },
            onProceed = {
                confirmedWarningOwnerId = target.owner.id
                preselectedOwnerIdForAdd = target.owner.id
                addMemberInitialOwnerId = target.owner.id
                pendingAddWarningOwnerId = null
                showAddMemberDialog = true
            }
        )
    }

    val sheetOwner = selectedOwnerIdForSheet?.let { targetId ->
        state.ownersWithSlots.firstOrNull { it.owner.id == targetId }
    }
    if (sheetOwner != null) {
        OwnerDetailsBottomSheet(
            ownerSlot = sheetOwner,
            onDismiss = { selectedOwnerIdForSheet = null },
            onAddMember = {
                selectedOwnerIdForSheet = null
                requestAddMemberForSpecificOwner(sheetOwner)
            },
            onBulkMigrate = {
                selectedOwnerIdForSheet = null
                bulkMigratingOwner = sheetOwner
            },
            onManageHealth = {
                selectedOwnerIdForSheet = null
                managingHealthOwnerId = sheetOwner.owner.id
            },
            onQuickFailedInvite = {
                handleQuickFailedInvite(sheetOwner)
            },
            onClearRestMode = { resetScore ->
                viewModel.clearOwnerRestMode(sheetOwner.owner, resetScore = resetScore)
                onShowMessage(if (resetScore) "امتیاز به ۰ ریست و حالت استراحت رفع شد" else "حالت استراحت فمیلی رفع شد")
            },
            onManageLimit = {
                selectedOwnerIdForSheet = null
                managingLimitOwnerId = sheetOwner.owner.id
            },
            onClearLimit = {
                viewModel.clearOwnerLimited(sheetOwner.owner)
                onShowMessage("حالت لیمیت فمیلی رفع شد")
            },
            onEditOwner = {
                selectedOwnerIdForSheet = null
                editingOwner = sheetOwner.owner
            },
            onDeleteOwner = {
                selectedOwnerIdForSheet = null
                deletingOwner = sheetOwner
            },
            onMemberClick = { member ->
                selectedOwnerIdForSheet = null
                selectedMemberForActions = member
            },
            onIssueInvoice = { member ->
                selectedOwnerIdForSheet = null
                onIssueInvoice(member.toInvoicePayload())
            }
        )
    }

    deletingOwner?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف Family Owner",
            message = "آیا از حذف ${target.owner.ownerEmail} مطمئن هستید؟" +
                if (target.activeMembers.isNotEmpty()) "\nهشدار: این فمیلی ${JalaliCalendar.toPersianDigits(target.activeMembers.size.toString())} عضو فعال دارد! بهتر است ابتدا انتقال گروهی انجام دهید." else "",
            onDismiss = { deletingOwner = null },
            onConfirm = {
                viewModel.deleteOwner(target.owner)
                deletingOwner = null
                onShowMessage("فمیلی حذف شد")
            }
        )
    }

    bulkMigratingOwner?.let { target ->
        WarrantyMigrationDialog(
            title = "انتقال گروهی (گارانتی)",
            subtitle = "انتقال ${JalaliCalendar.toPersianDigits(target.activeMembers.size.toString())} عضو فعال از ${target.owner.ownerEmail} بدون تغییر تاریخ شروع",
            currentOwnerId = target.owner.id,
            availableOwnerSlots = state.ownersWithSlots,
            showDeactivateOldOption = true,
            onDismiss = { bulkMigratingOwner = null },
            onConfirm = { targetId, newEmail, newLabel, newCost, repCost, repDay, reason, deactivateOld ->
                viewModel.bulkMigrateOwner(
                    oldOwner = target.owner,
                    targetOwnerId = targetId,
                    newOwnerEmail = newEmail,
                    newOwnerLabel = newLabel,
                    newOwnerCost = newCost,
                    replacementCost = repCost,
                    replacedEpochDay = repDay,
                    reason = reason,
                    deactivateOldOwner = deactivateOld
                )
                bulkMigratingOwner = null
                onShowMessage("انتقال گروهی اعضا با حفظ درآمد روزشمار انجام شد")
            }
        )
    }

    LaunchedEffect(showAddMemberDialog, state.ownersWithSlots) {
        if (showAddMemberDialog && state.ownersWithSlots.isEmpty()) {
            showAddMemberDialog = false
            onShowMessage("ابتدا یک Family Owner اضافه کنید")
        }
    }

    if (showAddMemberDialog || editingMember != null || renewingMember != null) {
        val dialogTitle = when {
            editingMember != null -> "ویرایش اکانت ممبر"
            renewingMember != null -> "تمدید سریع اشتراک جمنای"
            else -> "ثبت فروش جمنای فمیلی"
        }
        val lockedPreselectedOwner = if (editingMember == null && renewingMember == null) {
            preselectedOwnerIdForAdd?.let { targetId ->
                state.ownersWithSlots.firstOrNull { it.owner.id == targetId }
            }
        } else null

        if (state.ownersWithSlots.isNotEmpty()) {
            AddOrEditMemberDialog(
                title = dialogTitle,
                ownerSlots = state.ownersWithSlots,
                preselectedOwner = lockedPreselectedOwner,
                initialOwnerId = addMemberInitialOwnerId ?: editingMember?.member?.ownerId ?: renewingMember?.member?.ownerId,
                confirmedWarningOwnerId = confirmedWarningOwnerId,
                existingForEdit = editingMember?.member,
                prefillForRenew = renewingMember?.member,
                todayEpochDay = state.todayEpochDay,
                onDismiss = {
                    showAddMemberDialog = false
                    preselectedOwnerIdForAdd = null
                    addMemberInitialOwnerId = null
                    confirmedWarningOwnerId = null
                    editingMember = null
                    renewingMember = null
                },
                onSave = { ownerId, email, tg, name, price, cost, duration, startDay, notes, hasWarranty, warrantyDays, recordHealthInvite ->
                    val targetSlotBefore = state.ownersWithSlots.firstOrNull { it.owner.id == ownerId }
                    viewModel.saveMember(
                        existing = editingMember?.member,
                        ownerId = ownerId,
                        memberEmail = email,
                        customerTelegramId = tg,
                        customerName = name,
                        salePrice = price,
                        costPrice = cost,
                        durationDays = duration,
                        startEpochDay = startDay,
                        notes = notes,
                        hasWarranty = hasWarranty,
                        warrantyDays = warrantyDays,
                        recordHealthInvite = recordHealthInvite
                    )
                    val enteredRest = editingMember == null &&
                        recordHealthInvite &&
                        targetSlotBefore != null &&
                        !targetSlotBefore.health.isResting &&
                        (targetSlotBefore.health.score + GmailHealthAction.SUCCESSFUL_ADD.points) >= GmailHealthEngine.REST_MODE_THRESHOLD

                    val msg = when {
                        editingMember != null -> "اکانت ممبر ویرایش شد"
                        renewingMember != null -> "اشتراک برای دوره جدید تمدید شد"
                        enteredRest -> "اکانت ثبت شد • فمیلی به امتیاز ۱۰ رسید و وارد حالت استراحت شد"
                        else -> "اکانت جمنای فمیلی با موفقیت ثبت شد"
                    }
                    onShowMessage(msg)
                    showAddMemberDialog = false
                    preselectedOwnerIdForAdd = null
                    addMemberInitialOwnerId = null
                    confirmedWarningOwnerId = null
                    editingMember = null
                    renewingMember = null
                }
            )
        }
    }

    selectedMemberForActions?.let { item ->
        MemberActionsDialog(
            item = item,
            onDismiss = { selectedMemberForActions = null },
            onIssueInvoice = {
                selectedMemberForActions = null
                onIssueInvoice(item.toInvoicePayload())
            },
            onReplaceSingle = {
                selectedMemberForActions = null
                replacingSingleMember = item
            },
            onRenew = {
                selectedMemberForActions = null
                renewingMember = item
            },
            onRefund = {
                selectedMemberForActions = null
                refundingMember = item
            },
            onReactivate = {
                viewModel.reactivateMember(item.member)
                selectedMemberForActions = null
                onShowMessage("اکانت مجدداً فعال شد")
            },
            onEdit = {
                selectedMemberForActions = null
                editingMember = item
            },
            onDelete = {
                selectedMemberForActions = null
                deletingMember = item
            }
        )
    }

    replacingSingleMember?.let { item ->
        WarrantyMigrationDialog(
            title = "جایگزینی تکی گارانتی",
            subtitle = "انتقال ${item.member.memberEmail} به فمیلی جدید بدون ریست شدن تاریخ شروع",
            currentOwnerId = item.member.ownerId,
            availableOwnerSlots = state.ownersWithSlots,
            showDeactivateOldOption = false,
            onDismiss = { replacingSingleMember = null },
            onConfirm = { targetId, newEmail, newLabel, newCost, repCost, repDay, reason, _ ->
                viewModel.replaceSingleMember(
                    member = item.member,
                    oldOwnerEmail = item.ownerEmail,
                    targetOwnerId = targetId,
                    newOwnerEmail = newEmail,
                    newOwnerLabel = newLabel,
                    newOwnerCost = newCost,
                    replacementCost = repCost,
                    replacedEpochDay = repDay,
                    reason = reason
                )
                replacingSingleMember = null
                onShowMessage("جایگزینی گارانتی با موفقیت ثبت شد")
            }
        )
    }

    refundingMember?.let { item ->
        val ownerSlot = state.ownersWithSlots.firstOrNull { it.owner.id == item.member.ownerId }
        RefundMemberDialog(
            item = item,
            ownerSlot = ownerSlot,
            onDismiss = { refundingMember = null },
            onConfirm = { refundAmt, stopDay, note, removalReason ->
                viewModel.refundMember(item.member, refundAmt, stopDay, note, removalReason)
                refundingMember = null
                val suffix = when (removalReason) {
                    MemberRemovalReason.ADMIN_REMOVAL -> " (+۴ امتیاز • فاصله ۷/۱۰ روزه)"
                    MemberRemovalReason.MEMBER_SELF_LEAVE -> " (+۲ امتیاز لفت ممبر)"
                    MemberRemovalReason.NO_HEALTH_IMPACT -> ""
                }
                onShowMessage("عودت وجه ثبت و شمارش روزانه متوقف شد$suffix")
            }
        )
    }

    deletingMember?.let { item ->
        val ownerSlot = state.ownersWithSlots.firstOrNull { it.owner.id == item.member.ownerId }
        RemoveMemberDialog(
            item = item,
            ownerSlot = ownerSlot,
            onDismiss = { deletingMember = null },
            onConfirm = { reason ->
                viewModel.deleteMember(item.member, reason)
                deletingMember = null
                val msg = when (reason) {
                    MemberRemovalReason.ADMIN_REMOVAL -> "ممبر حذف شد (+۴ امتیاز • فاصله ۷/۱۰ روزه ثبت شد)"
                    MemberRemovalReason.MEMBER_SELF_LEAVE -> "ممبر حذف شد (+۲ امتیاز لفت ممبر ثبت شد)"
                    MemberRemovalReason.NO_HEALTH_IMPACT -> "اکانت ممبر بدون اثر روی امتیاز حذف شد"
                }
                onShowMessage(msg)
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ۱. سربرگ صفحه جمنای
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "جمنای فمیلی",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "مدیریت اسلات‌ها، سلامت جیمیل و درآمد روزشمار",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isCompactGridView) AccentBlue.copy(alpha = if (IsDarkTheme) 0.18f else 0.12f)
                                else MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                            )
                            .border(
                                1.dp,
                                if (isCompactGridView) AccentBlue.copy(alpha = 0.5f) else GlassBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                if (subTab != 0) subTab = 0
                                if (state.searchQuery.isNotBlank()) viewModel.updateSearchQuery("")
                                isCompactGridView = !isCompactGridView
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCompactGridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                            contentDescription = if (isCompactGridView) "نمای لیست استاندارد" else "نمای شبکه‌ای ۲ ستونه",
                            tint = AccentBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Button(
                        onClick = { showAddOwnerDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentPurple,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Owner", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (state.ownersWithSlots.isNotEmpty()) {
                        Button(
                            onClick = {
                                confirmedWarningOwnerId = null
                                // دکمه کلی فروش: بدون قفل کردن یک Owner خاص -> نمایش پیکر تک‌ردیفه جستجوپذیر
                                preselectedOwnerIdForAdd = null
                                val preferredId = state.ownersWithSlots
                                    .firstOrNull { it.owner.isActive && !it.isFull && !it.hasAddWarnings }?.owner?.id
                                    ?: state.ownersWithSlots.firstOrNull {
                                        it.owner.isActive && !it.isFull && !it.owner.isLimited && !it.health.isResting
                                    }?.owner?.id
                                    ?: state.ownersWithSlots.firstOrNull {
                                        it.owner.isActive && !it.isFull && !it.owner.isLimited
                                    }?.owner?.id
                                    ?: state.ownersWithSlots.firstOrNull { it.owner.isActive && !it.isFull }?.owner?.id
                                    ?: state.ownersWithSlots.firstOrNull()?.owner?.id
                                if (preferredId != null) {
                                    addMemberInitialOwnerId = preferredId
                                    showAddMemberDialog = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentBlue,
                                contentColor = OnAccent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("فروش", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ۲. نوار آمار بالا (همیشه در هر دو نمای لیست استاندارد و شبکه‌ای ۲ ستونه قابل مشاهده)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GeminiTopStatPill(
                        modifier = Modifier.weight(1f),
                        label = "اعضای فعال",
                        value = "${JalaliCalendar.toPersianDigits(state.totalActiveMembers.toString())} اکانت",
                        color = AccentBlue
                    )
                    GeminiTopStatPill(
                        modifier = Modifier.weight(1f),
                        label = "اسلات خالی",
                        value = "${JalaliCalendar.toPersianDigits(state.totalFreeSlots.toString())} جا",
                        color = ProfitGreen,
                        onClick = {
                            selectedFilterOrdinal = OwnerFilterTab.ACTIVE.ordinal
                            subTab = 0
                            if (state.searchQuery.isNotBlank()) viewModel.updateSearchQuery("")
                        }
                    )
                    GeminiTopStatPill(
                        modifier = Modifier.weight(1f),
                        label = "معلق",
                        value = "${JalaliCalendar.toPersianDigits(state.totalSuspendedSlots.toString())} جا",
                        color = LimitBadgeText,
                        containerColor = if (state.totalSuspendedSlots > 0) LimitBadgeBg else SurfaceInset,
                        borderColor = if (state.totalSuspendedSlots > 0) LimitBadgeBorder else LimitBadgeBorder.copy(alpha = 0.45f),
                        onClick = {
                            selectedFilterOrdinal = OwnerFilterTab.FLAGGED.ordinal
                            subTab = 0
                            if (state.searchQuery.isNotBlank()) viewModel.updateSearchQuery("")
                        }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceInset)
                        .border(1.dp, AccentPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "روزشمار امروز جمنای",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = JalaliCalendar.formatToman(state.todayDailyRunRate),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentPurple,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // ۳. تب‌های فیلتر وضعیت فمیلی‌ها (همه / فعال / حالت استراحت / فلگ شده) با شمارنده زنده
        item {
            OwnerFilterTabsRow(
                selected = selectedFilterTab,
                allCount = state.allOwnersCount,
                activeCount = state.activeReadyOwnersCount,
                restingCount = state.restingOwnersCount,
                flaggedCount = state.flaggedOwnersCount,
                onSelect = { tab ->
                    selectedFilterOrdinal = tab.ordinal
                    if (subTab != 0) subTab = 0
                    if (state.searchQuery.isNotBlank()) viewModel.updateSearchQuery("")
                }
            )
        }

        // ۴. جستجوی سریع پشتیبانی
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "جستجوی فوری پشتیبانی: جیمیل، آیدی تلگرام یا نام مشتری...",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = AccentBlue)
                },
                trailingIcon = if (state.searchQuery.isNotBlank()) {
                    {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن", tint = TextSecondary)
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = AccentBlue,
                    focusedContainerColor = SurfaceInset,
                    unfocusedContainerColor = SurfaceInset
                )
            )
        }

        if (state.searchQuery.isNotBlank()) {
            item {
                Text(
                    text = "نتایج جستجو (${JalaliCalendar.toPersianDigits(state.searchResults.size.toString())} مورد)",
                    style = MaterialTheme.typography.titleMedium,
                    color = AccentCyan
                )
            }
            if (state.searchResults.isEmpty()) {
                item {
                    EmptyGeminiCard(
                        title = "موردی یافت نشد",
                        subtitle = "هیچ اکانتی با این جیمیل، آیدی تلگرام یا کد فاکتور پیدا نشد."
                    )
                }
            } else {
                items(state.searchResults, key = { "search_${it.member.id}" }) { memberUi ->
                    SupportSearchResultCard(
                        item = memberUi,
                        onOpenActions = { selectedMemberForActions = memberUi },
                        onQuickReplace = { replacingSingleMember = memberUi },
                        onIssueInvoice = { onIssueInvoice(memberUi.toInvoicePayload()) }
                    )
                }
            }
        } else {
            item {
                GeminiSubTabs(
                    selected = subTab,
                    expiringCount = state.expiringSoonMembers.size,
                    logsCount = state.replacementLogs.size,
                    onSelect = { subTab = it }
                )
            }

            when (subTab) {
                0 -> {
                    if (state.ownersWithSlots.isEmpty()) {
                        item {
                            EmptyGeminiCard(
                                title = "هنوز Family Owner ثبت نشده",
                                subtitle = "برای شروع، از دکمه «+ Owner» بالا اولین جیمیل Family Owner را با ۵ اسلات اضافه کنید."
                            )
                        }
                    } else if (filteredOwners.isEmpty()) {
                        item {
                            val (emptyTitle, emptySub) = when (selectedFilterTab) {
                                OwnerFilterTab.ACTIVE ->
                                    "هیچ فمیلی فعالِ آماده‌ای نیست" to "در حال حاضر همه فمیلی‌ها در حالت استراحت یا فلگ قرار دارند."
                                OwnerFilterTab.RESTING ->
                                    "هیچ فمیلی در حالت استراحت نیست" to "فمیلی‌هایی که امتیازشان به ۱۰ برسد یا دستی روی استراحت گذاشته شوند اینجا نمایش داده می‌شوند."
                                OwnerFilterTab.FLAGGED ->
                                    "هیچ فمیلی فلگ / لیمیت نشده است" to "فمیلی‌های لیمیت‌شده تا زمان «رفع لیمیت» در این تب و آمار معلق باقی می‌مانند."
                                OwnerFilterTab.ALL ->
                                    "لیست فمیلی‌ها خالی است" to "برای شروع یک Family Owner جدید اضافه کنید."
                            }
                            EmptyGeminiCard(title = emptyTitle, subtitle = emptySub)
                        }
                    } else if (isCompactGridView) {
                        val rows = filteredOwners.chunked(2)
                        items(
                            items = rows,
                            key = { pair ->
                                "grid_${selectedFilterTab.name}_${pair.firstOrNull()?.owner?.id ?: -1L}_${pair.getOrNull(1)?.owner?.id ?: -1L}"
                            }
                        ) { pair ->
                            val firstItem = pair.firstOrNull()
                            if (firstItem != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CompactOwnerGridCard(
                                        ownerSlot = firstItem,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 128.dp),
                                        onClick = { selectedOwnerIdForSheet = firstItem.owner.id }
                                    )
                                    val secondItem = pair.getOrNull(1)
                                    if (secondItem != null) {
                                        CompactOwnerGridCard(
                                            ownerSlot = secondItem,
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 128.dp),
                                            onClick = { selectedOwnerIdForSheet = secondItem.owner.id }
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    } else {
                        items(filteredOwners, key = { "owner_${it.owner.id}" }) { ownerSlot ->
                            OwnerSlotCard(
                                ownerSlot = ownerSlot,
                                onAddMember = { requestAddMemberForSpecificOwner(ownerSlot) },
                                onBulkMigrate = { bulkMigratingOwner = ownerSlot },
                                onManageHealth = { managingHealthOwnerId = ownerSlot.owner.id },
                                onQuickFailedInvite = { handleQuickFailedInvite(ownerSlot) },
                                onClearRestMode = { resetScore ->
                                    viewModel.clearOwnerRestMode(ownerSlot.owner, resetScore = resetScore)
                                    onShowMessage(
                                        if (resetScore) "امتیاز به ۰ ریست و حالت استراحت رفع شد"
                                        else "حالت استراحت فمیلی رفع شد"
                                    )
                                },
                                onManageLimit = { managingLimitOwnerId = ownerSlot.owner.id },
                                onClearLimit = {
                                    viewModel.clearOwnerLimited(ownerSlot.owner)
                                    onShowMessage("حالت لیمیت فمیلی رفع شد")
                                },
                                onEditOwner = { editingOwner = ownerSlot.owner },
                                onDeleteOwner = { deletingOwner = ownerSlot },
                                onMemberClick = { selectedMemberForActions = it },
                                onIssueInvoice = { onIssueInvoice(it.toInvoicePayload()) }
                            )
                        }
                    }
                }

                1 -> {
                    if (state.expiringSoonMembers.isEmpty()) {
                        item {
                            EmptyGeminiCard(
                                title = "همه اکانت‌ها زمان کافی دارند",
                                subtitle = "در حال حاضر هیچ اکانتی با ۳ روز یا کمتر باقی‌مانده وجود ندارد."
                            )
                        }
                    } else {
                        items(state.expiringSoonMembers, key = { "exp_${it.member.id}" }) { memberUi ->
                            ExpiringMemberCard(
                                item = memberUi,
                                onQuickRenew = { renewingMember = memberUi },
                                onOpenDetails = { selectedMemberForActions = memberUi }
                            )
                        }
                    }
                }

                else -> {
                    if (state.replacementLogs.isEmpty()) {
                        item {
                            EmptyGeminiCard(
                                title = "تاریخچه گارانتی خالی است",
                                subtitle = "هر زمان اکانتی را تکی یا گروهی به Family Owner جدید منتقل کنید، لاگ دقیق آن اینجا ثبت می‌شود."
                            )
                        }
                    } else {
                        items(state.replacementLogs, key = { "log_${it.id}" }) { log ->
                            ReplacementLogCard(log = log)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun GeminiTopStatPill(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color,
    containerColor: Color = SurfaceInset,
    borderColor: Color = color.copy(alpha = 0.32f),
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = TextSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun OwnerFilterTabsRow(
    selected: OwnerFilterTab,
    allCount: Int,
    activeCount: Int,
    restingCount: Int,
    flaggedCount: Int,
    onSelect: (OwnerFilterTab) -> Unit
) {
    val items = listOf(
        Triple(OwnerFilterTab.ALL, allCount, AccentBlue),
        Triple(OwnerFilterTab.ACTIVE, activeCount, ProfitGreen),
        Triple(OwnerFilterTab.RESTING, restingCount, RestBadgeText),
        Triple(OwnerFilterTab.FLAGGED, flaggedCount, LimitBadgeText)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        items.forEach { (tab, count, accent) ->
            val isSelected = selected == tab
            val countFa = JalaliCalendar.toPersianDigits(count.toString())
            val bgColor = when {
                isSelected && tab == OwnerFilterTab.RESTING -> RestBadgeBg
                isSelected && tab == OwnerFilterTab.FLAGGED -> LimitBadgeBg
                isSelected && tab == OwnerFilterTab.ACTIVE -> SuccessChipBg
                isSelected -> AccentBlue.copy(alpha = if (IsDarkTheme) 0.22f else 0.14f)
                else -> SurfaceInset
            }
            val borderColor = when {
                isSelected && tab == OwnerFilterTab.RESTING -> RestBadgeBorder
                isSelected && tab == OwnerFilterTab.FLAGGED -> LimitBadgeBorder
                isSelected && tab == OwnerFilterTab.ACTIVE -> SuccessChipBorder
                isSelected -> AccentBlue
                else -> GlassBorder
            }
            val contentColor = when {
                isSelected && tab == OwnerFilterTab.RESTING -> RestBadgeText
                isSelected && tab == OwnerFilterTab.FLAGGED -> LimitBadgeText
                isSelected && tab == OwnerFilterTab.ACTIVE -> SuccessChipText
                isSelected -> AccentBlue
                else -> TextSecondary
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                    .clickable { onSelect(tab) }
                    .padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = tab.label,
                    fontSize = 11.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            if (isSelected) contentColor.copy(alpha = if (IsDarkTheme) 0.22f else 0.14f)
                            else BgDeep.copy(alpha = 0.65f)
                        )
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = countFa,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) contentColor else accent,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun GeminiSubTabs(
    selected: Int,
    expiringCount: Int,
    logsCount: Int,
    onSelect: (Int) -> Unit
) {
    val titles = listOf(
        "فمیلی‌ها (اسلات)",
        "نزدیک تمدید" + if (expiringCount > 0) " (${JalaliCalendar.toPersianDigits(expiringCount.toString())})" else "",
        "تاریخچه گارانتی" + if (logsCount > 0) " (${JalaliCalendar.toPersianDigits(logsCount.toString())})" else ""
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BgDeep.copy(alpha = 0.72f))
            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        titles.forEachIndexed { idx, label ->
            val isSel = selected == idx
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .then(if (isSel) Modifier.background(FlowAccentBrush) else Modifier)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSel) OnGradient else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OwnerSlotCard(
    ownerSlot: OwnerWithSlots,
    onAddMember: () -> Unit,
    onBulkMigrate: () -> Unit,
    onManageHealth: () -> Unit,
    onQuickFailedInvite: () -> Unit,
    onClearRestMode: (resetScore: Boolean) -> Unit,
    onManageLimit: () -> Unit,
    onClearLimit: () -> Unit,
    onEditOwner: () -> Unit,
    onDeleteOwner: () -> Unit,
    onMemberClick: (MemberUiModel) -> Unit,
    onIssueInvoice: (MemberUiModel) -> Unit
) {
    val owner = ownerSlot.owner
    val health = ownerSlot.health
    var isExpanded by rememberSaveable(owner.id) { mutableStateOf(false) }
    var showArchived by remember { mutableStateOf(false) }

    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "ownerChevronRotation"
    )

    val usedFa = JalaliCalendar.toPersianDigits(ownerSlot.usedSlots.toString())
    val maxFa = JalaliCalendar.toPersianDigits(owner.maxSlots.toString())
    val freeFa = JalaliCalendar.toPersianDigits(ownerSlot.freeSlots.toString())
    val scoreFa = JalaliCalendar.toPersianDigits(health.score.toString())
    val totalMembersCount = ownerSlot.activeMembers.size + ownerSlot.inactiveOrExpiredMembers.size

    val statusDotColor = when {
        !owner.isActive -> DangerRose
        owner.isLimited -> LimitBadgeText
        health.isResting -> RestBadgeText
        else -> ProfitGreen
    }
    val capacityColor = when {
        !owner.isActive -> DangerRose
        owner.isLimited && ownerSlot.freeSlots > 0 -> LimitBadgeText
        ownerSlot.isFull -> WarningAmber
        else -> ProfitGreen
    }
    val capacityLabel = when {
        !owner.isActive -> "غیرفعال"
        owner.isLimited && ownerSlot.freeSlots > 0 -> "$freeFa معلق"
        ownerSlot.freeSlots > 0 -> "$freeFa جا خالی"
        else -> "تکمیل"
    }

    val scoreBg = when {
        health.isResting -> RestBadgeBg
        health.isWarningScore -> ScoreWarnBg
        else -> ScoreSafeBg
    }
    val scoreBorder = when {
        health.isResting -> RestBadgeBorder
        health.isWarningScore -> ScoreWarnBorder
        else -> ScoreSafeBorder
    }
    val scoreTextColor = when {
        health.isResting -> RestBadgeText
        health.isWarningScore -> ScoreWarnText
        else -> ScoreSafeText
    }

    FlowGlassCard(
        modifier = Modifier.fillMaxWidth(),
        highlight = owner.isActive && !ownerSlot.isFull && !owner.isLimited && !health.isResting,
        cornerRadius = 20.dp,
        contentPadding = 15.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // ردیف اصلی کارت Owner: ایمیل، بج ظرفیت (پر/کل)، دکمه‌های ویرایش/حذف
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusDotColor)
                        )
                        Text(
                            text = owner.ownerEmail,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    val subParts = buildList {
                        if (owner.label.isNotBlank()) add(owner.label)
                        if (!owner.isActive) add("غیرفعال / پریده")
                        if (owner.ownerCost > 0L) add("هزینه: ${JalaliCalendar.formatToman(owner.ownerCost)}")
                    }
                    if (subParts.isNotEmpty()) {
                        Text(
                            text = subParts.joinToString(" • "),
                            fontSize = 11.sp,
                            color = if (owner.isActive) TextSecondary else DangerRose,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // باکس مشخص ظرفیت فمیلی (filled / max)
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(11.dp))
                        .background(capacityColor.copy(alpha = 0.14f))
                        .border(1.dp, capacityColor.copy(alpha = 0.42f), RoundedCornerShape(11.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$usedFa / $maxFa",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = capacityColor
                    )
                    Text(
                        text = capacityLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = capacityColor
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val limitIconTint = when {
                        ownerSlot.isLimitReadyToRetest -> RetestBadgeText
                        ownerSlot.isLimitedActive -> LimitBadgeText
                        else -> TextSecondary
                    }
                    IconButton(onClick = onManageLimit, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = when {
                                ownerSlot.isLimitReadyToRetest -> Icons.Rounded.Refresh
                                ownerSlot.isLimitedActive -> Icons.Rounded.HourglassTop
                                else -> Icons.Rounded.Block
                            },
                            contentDescription = "وضعیت لیمیت",
                            tint = limitIconTint,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = onEditOwner, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "ویرایش", tint = TextSecondary, modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onDeleteOwner, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = DangerRose.copy(alpha = 0.8f), modifier = Modifier.size(17.dp))
                    }
                }
            }

            // بج امتیاز سلامت + وضعیت استراحت + فاصله‌های اطمینان فعال
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(scoreBg)
                        .border(1.dp, scoreBorder, RoundedCornerShape(9.dp))
                        .clickable(onClick = onManageHealth)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (health.isResting) Icons.Rounded.Bedtime else Icons.Rounded.HealthAndSafety,
                        contentDescription = null,
                        tint = scoreTextColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (health.isResting) "استراحت • $scoreFa/۱۰" else "امتیاز $scoreFa/۱۰",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = scoreTextColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                if (health.hasAddCooldown) {
                    val dFa = JalaliCalendar.toPersianDigits(health.effectiveAddCooldownDays.toString())
                    val reasonPart = health.effectiveAddCooldownReason?.let { " ($it)" } ?: ""
                    CooldownStatusChip(
                        text = "افزودن: $dFa روز$reasonPart",
                        onClick = onManageHealth
                    )
                }

                if (health.hasRemoveCooldown) {
                    val dFa = JalaliCalendar.toPersianDigits(health.removeGapDays.toString())
                    CooldownStatusChip(
                        text = "حذف: $dFa روز",
                        onClick = onManageHealth
                    )
                }
            }

            // راهنمای فشرده کاهش بعدی امتیاز در پنجره متحرک ۳۰ روزه
            health.nextScoreDrop?.let { drop ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceInset)
                        .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                        .clickable(onClick = onManageHealth)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = drop.shortHintText(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // نشانگر وضعیت لیمیت / فلگ و شمارش معکوس روزانه (تا رفع دستی باقی می‌ماند)
            if (owner.isLimited) {
                OwnerLimitStatusBanner(
                    ownerSlot = ownerSlot,
                    onManageLimit = onManageLimit,
                    onClearLimit = onClearLimit
                )
            }

            // ردیف دسترسی سریع سلامت، دعوت ناموفق، رفع استراحت / ریست امتیاز، و ثبت لیمیت
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickOwnerActionChip(
                    icon = Icons.Rounded.HealthAndSafety,
                    label = "سلامت و امتیاز",
                    bg = SurfaceInset,
                    border = GlassBorder,
                    textColor = TextPrimary,
                    iconTint = AccentBlue,
                    onClick = onManageHealth
                )

                QuickOwnerActionChip(
                    icon = Icons.Rounded.ErrorOutline,
                    label = "دعوت ناموفق +۳",
                    bg = LimitBadgeBg.copy(alpha = if (IsDarkTheme) 0.55f else 0.72f),
                    border = LimitBadgeBorder.copy(alpha = 0.65f),
                    textColor = LimitBadgeText,
                    iconTint = LimitBadgeText,
                    onClick = onQuickFailedInvite
                )

                if (health.isResting) {
                    if (health.isAutoResting) {
                        QuickOwnerActionChip(
                            icon = Icons.Rounded.RestartAlt,
                            label = "رفع استراحت / ریست امتیاز",
                            bg = SuccessChipBg,
                            border = SuccessChipBorder,
                            textColor = SuccessChipText,
                            iconTint = SuccessChipText,
                            onClick = { onClearRestMode(true) }
                        )
                    } else {
                        QuickOwnerActionChip(
                            icon = Icons.Rounded.Refresh,
                            label = "رفع استراحت",
                            bg = SuccessChipBg,
                            border = SuccessChipBorder,
                            textColor = SuccessChipText,
                            iconTint = SuccessChipText,
                            onClick = { onClearRestMode(false) }
                        )
                        if (health.score > 0) {
                            QuickOwnerActionChip(
                                icon = Icons.Rounded.RestartAlt,
                                label = "ریست امتیاز",
                                bg = RestBadgeBg,
                                border = RestBadgeBorder,
                                textColor = RestBadgeText,
                                iconTint = RestBadgeText,
                                onClick = { onClearRestMode(true) }
                            )
                        }
                    }
                }

                if (!owner.isLimited) {
                    QuickOwnerActionChip(
                        icon = Icons.Rounded.Block,
                        label = "ثبت لیمیت",
                        bg = LimitBadgeBg.copy(alpha = if (IsDarkTheme) 0.45f else 0.65f),
                        border = LimitBadgeBorder.copy(alpha = 0.55f),
                        textColor = LimitBadgeText,
                        iconTint = LimitBadgeText,
                        onClick = onManageLimit
                    )
                }
            }

            // نوار بصری اسلات‌ها
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (slotIndex in 0 until owner.maxSlots) {
                    val isFilled = slotIndex < ownerSlot.usedSlots
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .then(
                                if (isFilled) Modifier.background(FlowAccentBrush)
                                else Modifier.background(BgCard)
                            )
                    )
                }
            }

            // دکمه آکاردئونی / دراپ‌داون نمایش اعضا
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgDeep.copy(alpha = 0.55f))
                    .border(
                        1.dp,
                        if (isExpanded) AccentBlue.copy(alpha = 0.45f) else GlassBorder,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { isExpanded = !isExpanded }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Group,
                        contentDescription = null,
                        tint = if (isExpanded) AccentBlue else TextSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = if (isExpanded) {
                            "بستن لیست اعضا (${JalaliCalendar.toPersianDigits(totalMembersCount.toString())})"
                        } else {
                            "مشاهده اعضای این Owner (${JalaliCalendar.toPersianDigits(totalMembersCount.toString())})"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isExpanded) AccentBlue else TextPrimary
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "بستن اعضا" else "باز کردن اعضا",
                    tint = if (isExpanded) AccentBlue else TextSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronRotation)
                )
            }

            // پنل کشویی اعضا و عملیات‌های مرتبط
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (owner.isActive) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(AccentBlue.copy(alpha = 0.14f))
                                    .border(1.dp, AccentBlue.copy(alpha = 0.35f), RoundedCornerShape(11.dp))
                                    .clickable(onClick = onAddMember)
                                    .padding(vertical = 8.dp, horizontal = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("افزودن ممبر", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentBlue)
                            }
                        }

                        if (ownerSlot.activeMembers.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(AccentPurple.copy(alpha = 0.15f))
                                    .border(1.dp, AccentPurple.copy(alpha = 0.35f), RoundedCornerShape(11.dp))
                                    .clickable(onClick = onBulkMigrate)
                                    .padding(vertical = 8.dp, horizontal = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("انتقال گروهی", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentPurple)
                            }
                        }
                    }

                    HorizontalDivider(color = FlowDivider)

                    if (ownerSlot.activeMembers.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            ownerSlot.activeMembers.forEach { memberUi ->
                                MemberCompactRow(
                                    item = memberUi,
                                    onClick = { onMemberClick(memberUi) },
                                    onInvoiceClick = { onIssueInvoice(memberUi) }
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "هنوز عضو فعالی در این فمیلی ثبت نشده است.",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }

                    if (ownerSlot.inactiveOrExpiredMembers.isNotEmpty()) {
                        Text(
                            text = if (showArchived) {
                                "بستن آرشیو (${JalaliCalendar.toPersianDigits(ownerSlot.inactiveOrExpiredMembers.size.toString())})"
                            } else {
                                "نمایش منقضی/عودت‌شده‌ها (${JalaliCalendar.toPersianDigits(ownerSlot.inactiveOrExpiredMembers.size.toString())})"
                            },
                            fontSize = 11.sp,
                            color = AccentCyan,
                            modifier = Modifier
                                .clickable { showArchived = !showArchived }
                                .padding(vertical = 2.dp)
                        )
                        if (showArchived) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ownerSlot.inactiveOrExpiredMembers.forEach { memberUi ->
                                    MemberCompactRow(
                                        item = memberUi,
                                        onClick = { onMemberClick(memberUi) },
                                        onInvoiceClick = { onIssueInvoice(memberUi) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CooldownStatusChip(
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(CooldownChipBg)
            .border(1.dp, CooldownChipBorder, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = CooldownChipText,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = CooldownChipText,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun QuickOwnerActionChip(
    icon: ImageVector,
    label: String,
    bg: Color,
    border: Color,
    textColor: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun OwnerLimitStatusBanner(
    ownerSlot: OwnerWithSlots,
    onManageLimit: () -> Unit,
    onClearLimit: () -> Unit
) {
    val remaining = ownerSlot.limitRemainingDays ?: 0L
    if (remaining > 0L) {
        val remFa = JalaliCalendar.toPersianDigits(remaining.toString())
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(LimitBadgeBg)
                .border(1.dp, LimitBadgeBorder, RoundedCornerShape(11.dp))
                .clickable(onClick = onManageLimit)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.HourglassTop,
                    contentDescription = null,
                    tint = LimitBadgeText,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "فلگ / لیمیت • $remFa روز مانده",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LimitBadgeText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "تغییر / رفع",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = LimitBadgeText.copy(alpha = 0.85f)
            )
        }
    } else {
        // پس از اتمام شمارش معکوس همچنان فلگ/معلق باقی می‌ماند تا کاربر «رفع لیمیت» را بزند
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(RetestBadgeBg)
                .border(1.dp, RetestBadgeBorder, RoundedCornerShape(11.dp))
                .clickable(onClick = onManageLimit)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = RetestBadgeText,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "فلگ • آماده تست مجدد",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = RetestBadgeText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(SuccessChipBg)
                        .border(1.dp, SuccessChipBorder, RoundedCornerShape(7.dp))
                        .clickable(onClick = onClearLimit)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "رفع لیمیت",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SuccessChipText
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(LimitBadgeBg)
                        .border(1.dp, LimitBadgeBorder, RoundedCornerShape(7.dp))
                        .clickable(onClick = onManageLimit)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "تمدید",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = LimitBadgeText
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactOwnerGridCard(
    ownerSlot: OwnerWithSlots,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val owner = ownerSlot.owner
    val health = ownerSlot.health
    val safeMaxSlots = owner.maxSlots.coerceIn(1, 10)
    val usedFa = JalaliCalendar.toPersianDigits(ownerSlot.usedSlots.toString())
    val maxFa = JalaliCalendar.toPersianDigits(safeMaxSlots.toString())
    val freeFa = JalaliCalendar.toPersianDigits(ownerSlot.freeSlots.toString())
    val scoreFa = JalaliCalendar.toPersianDigits(health.score.toString())

    val statusDotColor = when {
        !owner.isActive -> DangerRose
        owner.isLimited -> LimitBadgeText
        health.isResting -> RestBadgeText
        else -> ProfitGreen
    }
    val capacityColor = when {
        !owner.isActive -> DangerRose
        owner.isLimited && ownerSlot.freeSlots > 0 -> LimitBadgeText
        ownerSlot.isFull -> WarningAmber
        else -> ProfitGreen
    }
    val capacityLabel = when {
        !owner.isActive -> "غیرفعال"
        owner.isLimited && ownerSlot.freeSlots > 0 -> "$freeFa معلق"
        ownerSlot.freeSlots > 0 -> "$freeFa جا خالی"
        else -> "تکمیل"
    }
    val scoreBg = when {
        health.isResting -> RestBadgeBg
        health.isWarningScore -> ScoreWarnBg
        else -> ScoreSafeBg
    }
    val scoreBorder = when {
        health.isResting -> RestBadgeBorder
        health.isWarningScore -> ScoreWarnBorder
        else -> ScoreSafeBorder
    }
    val scoreTextColor = when {
        health.isResting -> RestBadgeText
        health.isWarningScore -> ScoreWarnText
        else -> ScoreSafeText
    }
    val primaryTitle = owner.label.ifBlank { owner.ownerEmail }

    FlowGlassCard(
        modifier = modifier.clickable(onClick = onClick),
        highlight = owner.isActive && !ownerSlot.isFull && !owner.isLimited && !health.isResting,
        cornerRadius = 16.dp,
        contentPadding = 11.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // عنوان / ایمیل Owner (تک‌خطی با ellipsis)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusDotColor)
                    )
                    Text(
                        text = primaryTitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = if (owner.label.isNotBlank()) owner.ownerEmail else " ",
                    fontSize = 10.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // نوار فشرده وضعیت اسلات‌ها
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (slotIndex in 0 until safeMaxSlots) {
                    val isFilled = slotIndex < ownerSlot.usedSlots
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .then(
                                if (isFilled) Modifier.background(FlowAccentBrush)
                                else Modifier.background(BgCard)
                            )
                    )
                }
            }

            // ردیف وسط: اسلات (۴/۵) + امتیاز فشرده (۶/۱۰) بدون تداخل و بریدگی
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(capacityColor.copy(alpha = if (IsDarkTheme) 0.16f else 0.12f))
                        .border(1.dp, capacityColor.copy(alpha = 0.42f), RoundedCornerShape(7.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$usedFa/$maxFa",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = capacityColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(scoreBg)
                        .border(1.dp, scoreBorder, RoundedCornerShape(7.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$scoreFa/۱۰",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = scoreTextColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // ردیف اختصاصی پایین: بج واضح وضعیت (فلگ / استراحت / فاصله اطمینان / ظرفیت) بدون Clip شدن
            when {
                owner.isLimited && health.isResting -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CompactGridStatusBadge(
                            modifier = Modifier.weight(1f),
                            text = if (ownerSlot.isLimitedActive) {
                                "فلگ ${JalaliCalendar.toPersianDigits((ownerSlot.limitRemainingDays ?: 0L).toString())}ر"
                            } else {
                                "فلگ"
                            },
                            bg = if (ownerSlot.isLimitedActive) LimitBadgeBg else RetestBadgeBg,
                            border = if (ownerSlot.isLimitedActive) LimitBadgeBorder else RetestBadgeBorder,
                            textColor = if (ownerSlot.isLimitedActive) LimitBadgeText else RetestBadgeText
                        )
                        CompactGridStatusBadge(
                            modifier = Modifier.weight(1f),
                            text = "استراحت",
                            bg = RestBadgeBg,
                            border = RestBadgeBorder,
                            textColor = RestBadgeText
                        )
                    }
                }

                ownerSlot.isLimitedActive -> {
                    val remFa = JalaliCalendar.toPersianDigits((ownerSlot.limitRemainingDays ?: 0L).toString())
                    CompactGridStatusBadge(
                        modifier = Modifier.fillMaxWidth(),
                        text = "فلگ • $remFa روز",
                        bg = LimitBadgeBg,
                        border = LimitBadgeBorder,
                        textColor = LimitBadgeText
                    )
                }

                ownerSlot.isLimitReadyToRetest -> {
                    CompactGridStatusBadge(
                        modifier = Modifier.fillMaxWidth(),
                        text = "فلگ • آماده تست",
                        bg = RetestBadgeBg,
                        border = RetestBadgeBorder,
                        textColor = RetestBadgeText
                    )
                }

                health.isResting -> {
                    CompactGridStatusBadge(
                        modifier = Modifier.fillMaxWidth(),
                        text = "حالت استراحت",
                        bg = RestBadgeBg,
                        border = RestBadgeBorder,
                        textColor = RestBadgeText
                    )
                }

                health.hasAddCooldown -> {
                    val dFa = JalaliCalendar.toPersianDigits(health.effectiveAddCooldownDays.toString())
                    CompactGridStatusBadge(
                        modifier = Modifier.fillMaxWidth(),
                        text = "⏳ فاصله: $dFa روز",
                        bg = CooldownChipBg,
                        border = CooldownChipBorder,
                        textColor = CooldownChipText
                    )
                }

                health.hasRemoveCooldown -> {
                    val dFa = JalaliCalendar.toPersianDigits(health.removeGapDays.toString())
                    CompactGridStatusBadge(
                        modifier = Modifier.fillMaxWidth(),
                        text = "⏳ حذف: $dFa روز",
                        bg = CooldownChipBg,
                        border = CooldownChipBorder,
                        textColor = CooldownChipText
                    )
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceInset)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = capacityLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = capacityColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactGridStatusBadge(
    modifier: Modifier = Modifier,
    text: String,
    bg: Color,
    border: Color,
    textColor: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OwnerDetailsBottomSheet(
    ownerSlot: OwnerWithSlots,
    onDismiss: () -> Unit,
    onAddMember: () -> Unit,
    onBulkMigrate: () -> Unit,
    onManageHealth: () -> Unit,
    onQuickFailedInvite: () -> Unit,
    onClearRestMode: (resetScore: Boolean) -> Unit,
    onManageLimit: () -> Unit,
    onClearLimit: () -> Unit,
    onEditOwner: () -> Unit,
    onDeleteOwner: () -> Unit,
    onMemberClick: (MemberUiModel) -> Unit,
    onIssueInvoice: (MemberUiModel) -> Unit
) {
    val owner = ownerSlot.owner
    val health = ownerSlot.health
    val safeMaxSlots = owner.maxSlots.coerceIn(1, 10)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showArchived by remember(owner.id) { mutableStateOf(false) }

    val usedFa = JalaliCalendar.toPersianDigits(ownerSlot.usedSlots.toString())
    val maxFa = JalaliCalendar.toPersianDigits(safeMaxSlots.toString())
    val freeFa = JalaliCalendar.toPersianDigits(ownerSlot.freeSlots.toString())
    val scoreFa = JalaliCalendar.toPersianDigits(health.score.toString())

    val statusDotColor = when {
        !owner.isActive -> DangerRose
        owner.isLimited -> LimitBadgeText
        health.isResting -> RestBadgeText
        else -> ProfitGreen
    }
    val capacityColor = when {
        !owner.isActive -> DangerRose
        owner.isLimited && ownerSlot.freeSlots > 0 -> LimitBadgeText
        ownerSlot.isFull -> WarningAmber
        else -> ProfitGreen
    }
    val capacityLabel = when {
        !owner.isActive -> "غیرفعال"
        owner.isLimited && ownerSlot.freeSlots > 0 -> "$freeFa معلق"
        ownerSlot.freeSlots > 0 -> "$freeFa جا خالی"
        else -> "تکمیل"
    }
    val scoreBg = when {
        health.isResting -> RestBadgeBg
        health.isWarningScore -> ScoreWarnBg
        else -> ScoreSafeBg
    }
    val scoreBorder = when {
        health.isResting -> RestBadgeBorder
        health.isWarningScore -> ScoreWarnBorder
        else -> ScoreSafeBorder
    }
    val scoreTextColor = when {
        health.isResting -> RestBadgeText
        health.isWarningScore -> ScoreWarnText
        else -> ScoreSafeText
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f),
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = TextMuted.copy(alpha = 0.45f))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // سربرگ فمیلی در شیت جزئیات
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusDotColor)
                        )
                        Text(
                            text = owner.ownerEmail,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    val subParts = buildList {
                        if (owner.label.isNotBlank()) add(owner.label)
                        if (!owner.isActive) add("غیرفعال / پریده")
                        if (owner.ownerCost > 0L) add("هزینه: ${JalaliCalendar.formatToman(owner.ownerCost)}")
                    }
                    if (subParts.isNotEmpty()) {
                        Text(
                            text = subParts.joinToString(" • "),
                            fontSize = 11.sp,
                            color = if (owner.isActive) TextSecondary else DangerRose,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(11.dp))
                        .background(capacityColor.copy(alpha = if (IsDarkTheme) 0.16f else 0.12f))
                        .border(1.dp, capacityColor.copy(alpha = 0.42f), RoundedCornerShape(11.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$usedFa / $maxFa",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = capacityColor
                    )
                    Text(
                        text = capacityLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = capacityColor
                    )
                }
            }

            // نوار بصری اسلات‌ها
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (slotIndex in 0 until safeMaxSlots) {
                    val isFilled = slotIndex < ownerSlot.usedSlots
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .then(
                                if (isFilled) Modifier.background(FlowAccentBrush)
                                else Modifier.background(BgCard)
                            )
                    )
                }
            }

            // کارت خلاصه سلامت، امتیاز، حالت استراحت و فاصله‌های اطمینان
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(scoreBg.copy(alpha = if (IsDarkTheme) 0.55f else 0.65f))
                    .border(1.dp, scoreBorder, RoundedCornerShape(14.dp))
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (health.isResting) Icons.Rounded.Bedtime else Icons.Rounded.HealthAndSafety,
                            contentDescription = null,
                            tint = scoreTextColor,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = if (health.isResting) "حالت استراحت • امتیاز $scoreFa/۱۰" else "امتیاز سلامت جیمیل: $scoreFa/۱۰",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = scoreTextColor
                        )
                    }
                    Text(
                        text = "کالیبراسیون",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentBlue,
                        modifier = Modifier.clickable(onClick = onManageHealth)
                    )
                }

                health.nextScoreDrop?.let { drop ->
                    val countFa = JalaliCalendar.toPersianDigits(health.activeEvents.size.toString())
                    Text(
                        text = "${drop.fullHintText()} • $countFa رویداد فعال ۳۰ روزه",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                }

                if (health.hasAnyCooldown) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        health.activeAddCooldownDetails.forEach { detail ->
                            Text(
                                text = "• ${detail.fullLabel}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }
                        health.removeCooldownBannerText()?.let { remText ->
                            Text(
                                text = "• $remText",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }
                    }
                } else {
                    Text(
                        text = "بدون فاصله اطمینان فعال • آماده دعوت و مدیریت",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                if (health.isResting) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (health.isAutoResting) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(SuccessChipBg)
                                    .border(1.dp, SuccessChipBorder, RoundedCornerShape(9.dp))
                                    .clickable { onClearRestMode(true) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("رفع استراحت / ریست امتیاز", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SuccessChipText)
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(SuccessChipBg)
                                    .border(1.dp, SuccessChipBorder, RoundedCornerShape(9.dp))
                                    .clickable { onClearRestMode(false) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("رفع استراحت", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SuccessChipText)
                            }
                            if (health.score > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(SurfaceInset)
                                        .border(1.dp, RestBadgeBorder, RoundedCornerShape(9.dp))
                                        .clickable { onClearRestMode(true) }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("ریست امتیاز به ۰", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RestBadgeText)
                                }
                            }
                        }
                    }
                }
            }

            // وضعیت لیمیت / فلگ
            if (owner.isLimited) {
                OwnerLimitStatusBanner(
                    ownerSlot = ownerSlot,
                    onManageLimit = onManageLimit,
                    onClearLimit = onClearLimit
                )
            }

            // دکمه‌های عملیاتی سریع فمیلی
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (owner.isActive) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(AccentBlue.copy(alpha = if (IsDarkTheme) 0.16f else 0.12f))
                            .border(1.dp, AccentBlue.copy(alpha = 0.38f), RoundedCornerShape(11.dp))
                            .clickable(onClick = onAddMember)
                            .padding(vertical = 9.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("افزودن ممبر", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentBlue)
                    }
                }

                if (ownerSlot.activeMembers.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(AccentPurple.copy(alpha = if (IsDarkTheme) 0.16f else 0.12f))
                            .border(1.dp, AccentPurple.copy(alpha = 0.38f), RoundedCornerShape(11.dp))
                            .clickable(onClick = onBulkMigrate)
                            .padding(vertical = 9.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("انتقال گروهی", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentPurple)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(RestBadgeBg)
                        .border(1.dp, RestBadgeBorder, RoundedCornerShape(11.dp))
                        .clickable(onClick = onManageHealth)
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = RestBadgeText, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("سلامت و امتیاز", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RestBadgeText)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(LimitBadgeBg)
                        .border(1.dp, LimitBadgeBorder, RoundedCornerShape(11.dp))
                        .clickable(onClick = onQuickFailedInvite)
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = LimitBadgeText, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("دعوت ناموفق +۳", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LimitBadgeText)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(LimitBadgeBg)
                        .border(1.dp, LimitBadgeBorder, RoundedCornerShape(11.dp))
                        .clickable(onClick = onManageLimit)
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (owner.isLimited) Icons.Rounded.HourglassTop else Icons.Rounded.Block,
                        contentDescription = null,
                        tint = LimitBadgeText,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (owner.isLimited) "تنظیم لیمیت" else "لیمیت شده",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = LimitBadgeText
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (IsDarkTheme) 0.72f else 0.78f))
                        .border(1.dp, GlassBorder, RoundedCornerShape(11.dp))
                        .clickable(onClick = onEditOwner)
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ویرایش", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }

                Row(
                    modifier = Modifier
                        .weight(0.8f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(DangerRose.copy(alpha = if (IsDarkTheme) 0.16f else 0.12f))
                        .border(1.dp, DangerRose.copy(alpha = 0.38f), RoundedCornerShape(11.dp))
                        .clickable(onClick = onDeleteOwner)
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = DangerRose, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("حذف", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DangerRose)
                }
            }

            HorizontalDivider(color = FlowDivider)

            Text(
                text = "اعضای فعال (${JalaliCalendar.toPersianDigits(ownerSlot.activeMembers.size.toString())})",
                style = MaterialTheme.typography.titleMedium,
                fontSize = 13.sp,
                color = TextPrimary
            )

            if (ownerSlot.activeMembers.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    ownerSlot.activeMembers.forEach { memberUi ->
                        MemberCompactRow(
                            item = memberUi,
                            onClick = { onMemberClick(memberUi) },
                            onInvoiceClick = { onIssueInvoice(memberUi) }
                        )
                    }
                }
            } else {
                Text(
                    text = "هنوز عضو فعالی در این فمیلی ثبت نشده است.",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            if (ownerSlot.inactiveOrExpiredMembers.isNotEmpty()) {
                Text(
                    text = if (showArchived) {
                        "بستن آرشیو (${JalaliCalendar.toPersianDigits(ownerSlot.inactiveOrExpiredMembers.size.toString())})"
                    } else {
                        "نمایش منقضی/عودت‌شده‌ها (${JalaliCalendar.toPersianDigits(ownerSlot.inactiveOrExpiredMembers.size.toString())})"
                    },
                    fontSize = 11.sp,
                    color = AccentCyan,
                    modifier = Modifier
                        .clickable { showArchived = !showArchived }
                        .padding(vertical = 2.dp)
                )
                if (showArchived) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ownerSlot.inactiveOrExpiredMembers.forEach { memberUi ->
                            MemberCompactRow(
                                item = memberUi,
                                onClick = { onMemberClick(memberUi) },
                                onInvoiceClick = { onIssueInvoice(memberUi) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun MemberCompactRow(
    item: MemberUiModel,
    onClick: () -> Unit,
    onInvoiceClick: () -> Unit
) {
    val m = item.member
    val badgeText: String
    val badgeColor: Color
    when {
        m.status == AccountStatus.REFUNDED -> {
            badgeText = "عودت وجه"
            badgeColor = DangerRose
        }
        item.isExpired -> {
            badgeText = "منقضی‌شده"
            badgeColor = TextMuted
        }
        item.remainingDays == 0L -> {
            badgeText = "انقضا امروز"
            badgeColor = WarningAmber
        }
        item.isExpiringSoon -> {
            badgeText = "${JalaliCalendar.toPersianDigits(item.remainingDays.toString())} روز مانده"
            badgeColor = WarningAmber
        }
        else -> {
            badgeText = "${JalaliCalendar.toPersianDigits(item.remainingDays.toString())} روز مانده"
            badgeColor = ProfitGreen
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BgDeep.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = m.memberEmail,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val sub = buildList {
                if (m.customerTelegramId.isNotBlank()) add(m.customerTelegramId)
                add("روزانه ${JalaliCalendar.formatToman(item.dailyRateToday)}")
                add("کل ${JalaliCalendar.formatToman(m.salePrice)}")
                if (m.isWithoutWarranty) {
                    add("بدون گارانتی")
                } else if (m.warrantyDays > 0 && m.warrantyDays != m.durationDays) {
                    add("گارانتی ${JalaliCalendar.toPersianDigits(m.effectiveWarrantyDays.toString())} روزه")
                }
            }.joinToString(" • ")
            Text(
                text = sub,
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(badgeColor.copy(alpha = 0.16f))
                .padding(horizontal = 7.dp, vertical = 3.dp)
        ) {
            Text(
                text = badgeText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = badgeColor
            )
        }

        IconButton(onClick = onInvoiceClick, modifier = Modifier.size(28.dp)) {
            Icon(
                imageVector = Icons.Rounded.ReceiptLong,
                contentDescription = "فاکتور",
                tint = AccentBlue,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SupportSearchResultCard(
    item: MemberUiModel,
    onOpenActions: () -> Unit,
    onQuickReplace: () -> Unit,
    onIssueInvoice: () -> Unit
) {
    val m = item.member
    val today = m.endEpochDay - item.remainingDays
    val warrantyEndDay = m.startEpochDay + m.effectiveWarrantyDays - 1L
    val warrantyRemaining = warrantyEndDay - today

    val warrantyStatusText = when {
        m.isWithoutWarranty -> "بدون گارانتی"
        warrantyRemaining >= 0L -> "${JalaliCalendar.toPersianDigits(warrantyRemaining.toString())} روز گارانتی"
        else -> "اتمام گارانتی"
    }
    val warrantyStatusColor = when {
        m.isWithoutWarranty || warrantyRemaining < 0L -> DangerRose
        warrantyRemaining > 3L -> ProfitGreen
        else -> WarningAmber
    }

    FlowGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenActions),
        highlight = true,
        cornerRadius = 18.dp,
        contentPadding = 14.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = m.memberEmail,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Owner فعلی: ${item.ownerEmail}",
                        fontSize = 12.sp,
                        color = AccentBlue
                    )
                }
                Text(
                    text = warrantyStatusText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = warrantyStatusColor
                )
            }

            Text(
                text = "شروع: ${JalaliCalendar.epochDayToJalali(m.startEpochDay).formatNumeric()} • " +
                    "انقضا: ${JalaliCalendar.epochDayToJalali(m.endEpochDay).formatNumeric()} • " +
                    "مشتری: ${m.customerTelegramId.ifBlank { m.customerName.ifBlank { "ثبت‌نشده" } }}",
                fontSize = 11.sp,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onQuickReplace,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = OnGradient),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(vertical = 7.dp)
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("جایگزینی سریع", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onIssueInvoice,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue.copy(alpha = 0.2f), contentColor = AccentBlue),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(vertical = 7.dp)
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("فاکتور", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ExpiringMemberCard(
    item: MemberUiModel,
    onQuickRenew: () -> Unit,
    onOpenDetails: () -> Unit
) {
    val m = item.member
    val statusText = when {
        item.remainingDays < 0L -> "${JalaliCalendar.toPersianDigits((-item.remainingDays).toString())} روز گذشته از انقضا"
        item.remainingDays == 0L -> "انقضا امروز!"
        else -> "${JalaliCalendar.toPersianDigits(item.remainingDays.toString())} روز مانده"
    }
    val statusColor = if (item.remainingDays <= 0L) DangerRose else WarningAmber

    FlowGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetails),
        cornerRadius = 18.dp,
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = statusColor, modifier = Modifier.size(20.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = m.memberEmail,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$statusText • ${m.customerTelegramId.ifBlank { item.ownerEmail }}",
                    fontSize = 11.sp,
                    color = statusColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "انقضا: ${JalaliCalendar.epochDayToJalali(m.endEpochDay).formatReadable()}",
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }

            Button(
                onClick = onQuickRenew,
                colors = ButtonDefaults.buttonColors(containerColor = ProfitGreen, contentColor = OnAccent),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تمدید", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ReplacementLogCard(log: ReplacementLogEntity) {
    FlowGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        contentPadding = 13.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(16.dp))
                    Text(
                        text = log.memberEmail,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                Text(
                    text = JalaliCalendar.epochDayToJalali(log.replacedEpochDay).formatNumeric(),
                    fontSize = 11.sp,
                    color = AccentBlue
                )
            }
            Text(
                text = "${log.oldOwnerEmail}  ←  ${log.newOwnerEmail}",
                fontSize = 11.sp,
                color = AccentCyan
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = log.reason, fontSize = 11.sp, color = TextSecondary)
                if (log.replacementCost > 0L) {
                    Text(
                        text = "هزینه: ${JalaliCalendar.formatToman(log.replacementCost)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DangerRose
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyGeminiCard(title: String, subtitle: String) {
    FlowGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(text = subtitle, fontSize = 12.sp, color = TextSecondary)
        }
    }
}
