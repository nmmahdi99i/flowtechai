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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowtechai.app.data.db.AccountStatus
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.data.db.ReplacementLogEntity
import com.flowtechai.app.domain.InvoicePayload
import com.flowtechai.app.ui.components.ConfirmDeleteDialog
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentCyan
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgCard
import com.flowtechai.app.ui.theme.BgDeep
import com.flowtechai.app.ui.theme.DangerRose
import com.flowtechai.app.ui.theme.FlowAccentBrush
import com.flowtechai.app.ui.theme.FlowDivider
import com.flowtechai.app.ui.theme.FlowGlassCard
import com.flowtechai.app.ui.theme.GlassBorder
import com.flowtechai.app.ui.theme.OnAccent
import com.flowtechai.app.ui.theme.ProfitGreen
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

    var showAddOwnerDialog by remember { mutableStateOf(false) }
    var editingOwner by remember { mutableStateOf<FamilyOwnerEntity?>(null) }
    var deletingOwner by remember { mutableStateOf<OwnerWithSlots?>(null) }
    var bulkMigratingOwner by remember { mutableStateOf<OwnerWithSlots?>(null) }

    var addMemberOwnerId by remember { mutableStateOf<Long?>(null) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var selectedMemberForActions by remember { mutableStateOf<MemberUiModel?>(null) }
    var editingMember by remember { mutableStateOf<MemberUiModel?>(null) }
    var renewingMember by remember { mutableStateOf<MemberUiModel?>(null) }
    var replacingSingleMember by remember { mutableStateOf<MemberUiModel?>(null) }
    var refundingMember by remember { mutableStateOf<MemberUiModel?>(null) }
    var deletingMember by remember { mutableStateOf<MemberUiModel?>(null) }

    if (showAddOwnerDialog || editingOwner != null) {
        AddOrEditOwnerDialog(
            existing = editingOwner,
            onDismiss = {
                showAddOwnerDialog = false
                editingOwner = null
            },
            onSave = { email, label, cost, slots, createdDay, isActive, notes ->
                viewModel.saveOwner(editingOwner, email, label, cost, slots, createdDay, isActive, notes)
                onShowMessage(if (editingOwner == null) "Family Owner جدید اضافه شد" else "اطلاعات فمیلی ذخیره شد")
                showAddOwnerDialog = false
                editingOwner = null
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
            availableOwners = state.activeOwners,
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

    if (showAddMemberDialog || editingMember != null || renewingMember != null) {
        val dialogTitle = when {
            editingMember != null -> "ویرایش اکانت ممبر"
            renewingMember != null -> "تمدید سریع اشتراک جمنای"
            else -> "ثبت فروش جمنای فمیلی"
        }
        val allOwnersList = state.ownersWithSlots.map { it.owner }
        if (allOwnersList.isNotEmpty()) {
            AddOrEditMemberDialog(
                title = dialogTitle,
                owners = allOwnersList,
                initialOwnerId = addMemberOwnerId ?: editingMember?.member?.ownerId ?: renewingMember?.member?.ownerId,
                existingForEdit = editingMember?.member,
                prefillForRenew = renewingMember?.member,
                onDismiss = {
                    showAddMemberDialog = false
                    addMemberOwnerId = null
                    editingMember = null
                    renewingMember = null
                },
                onSave = { ownerId, email, tg, name, price, cost, duration, startDay, notes, hasWarranty, warrantyDays ->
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
                        warrantyDays = warrantyDays
                    )
                    val msg = when {
                        editingMember != null -> "اکانت ممبر ویرایش شد"
                        renewingMember != null -> "اشتراک برای دوره جدید تمدید شد"
                        else -> "اکانت جمنای فمیلی با موفقیت ثبت شد"
                    }
                    onShowMessage(msg)
                    showAddMemberDialog = false
                    addMemberOwnerId = null
                    editingMember = null
                    renewingMember = null
                }
            )
        } else {
            showAddMemberDialog = false
            onShowMessage("ابتدا یک Family Owner اضافه کنید")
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
            availableOwners = state.activeOwners,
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
        RefundMemberDialog(
            item = item,
            onDismiss = { refundingMember = null },
            onConfirm = { refundAmt, stopDay, note ->
                viewModel.refundMember(item.member, refundAmt, stopDay, note)
                refundingMember = null
                onShowMessage("عودت وجه ثبت و شمارش روزانه متوقف شد")
            }
        )
    }

    deletingMember?.let { item ->
        ConfirmDeleteDialog(
            title = "حذف اکانت ممبر",
            message = "آیا از حذف کامل ${item.member.memberEmail} مطمئن هستید؟ درآمد ثبت‌شده این اکانت از گزارش‌ها حذف خواهد شد.",
            onDismiss = { deletingMember = null },
            onConfirm = {
                viewModel.deleteMember(item.member)
                deletingMember = null
                onShowMessage("اکانت ممبر حذف شد")
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "جمنای فمیلی",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "مدیریت اسلات‌ها، گارانتی و درآمد روزشمار",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentBlue
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showAddOwnerDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentPurple,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Owner", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (state.ownersWithSlots.isNotEmpty()) {
                        Button(
                            onClick = {
                                addMemberOwnerId = state.ownersWithSlots.firstOrNull { it.owner.isActive && !it.isFull }?.owner?.id
                                    ?: state.ownersWithSlots.first().owner.id
                                showAddMemberDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentBlue,
                                contentColor = OnAccent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("فروش", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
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
                    color = ProfitGreen
                )
                GeminiTopStatPill(
                    modifier = Modifier.weight(1.25f),
                    label = "روزشمار امروز",
                    value = JalaliCalendar.formatToman(state.todayDailyRunRate),
                    color = AccentPurple
                )
            }
        }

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
                    focusedContainerColor = BgDeep.copy(alpha = 0.72f),
                    unfocusedContainerColor = BgDeep.copy(alpha = 0.55f)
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
                    } else {
                        items(state.ownersWithSlots, key = { "owner_${it.owner.id}" }) { ownerSlot ->
                            OwnerSlotCard(
                                ownerSlot = ownerSlot,
                                onAddMember = {
                                    addMemberOwnerId = ownerSlot.owner.id
                                    showAddMemberDialog = true
                                },
                                onBulkMigrate = { bulkMigratingOwner = ownerSlot },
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
    color: Color
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BgDeep.copy(alpha = 0.6f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = label, fontSize = 10.sp, color = TextSecondary)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
                    color = if (isSel) Color.White else TextSecondary,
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
    onEditOwner: () -> Unit,
    onDeleteOwner: () -> Unit,
    onMemberClick: (MemberUiModel) -> Unit,
    onIssueInvoice: (MemberUiModel) -> Unit
) {
    val owner = ownerSlot.owner
    var isExpanded by rememberSaveable(owner.id) { mutableStateOf(false) }
    var showArchived by remember { mutableStateOf(false) }

    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "ownerChevronRotation"
    )

    val usedFa = JalaliCalendar.toPersianDigits(ownerSlot.usedSlots.toString())
    val maxFa = JalaliCalendar.toPersianDigits(owner.maxSlots.toString())
    val freeFa = JalaliCalendar.toPersianDigits(ownerSlot.freeSlots.toString())
    val totalMembersCount = ownerSlot.activeMembers.size + ownerSlot.inactiveOrExpiredMembers.size

    val capacityColor = when {
        !owner.isActive -> DangerRose
        ownerSlot.isFull -> WarningAmber
        else -> ProfitGreen
    }
    val capacityLabel = when {
        !owner.isActive -> "غیرفعال"
        ownerSlot.freeSlots > 0 -> "$freeFa جا خالی"
        else -> "تکمیل"
    }

    FlowGlassCard(
        modifier = Modifier.fillMaxWidth(),
        highlight = owner.isActive && !ownerSlot.isFull,
        cornerRadius = 20.dp,
        contentPadding = 15.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // ردیف اصلی کارت Owner: ایمیل، بج ظرفیت (پر/کل)، دکمه‌های ویرایش/حذف و آیکون کشویی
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
                                .background(if (owner.isActive) ProfitGreen else DangerRose)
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
                    IconButton(onClick = onEditOwner, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "ویرایش", tint = TextSecondary, modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onDeleteOwner, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = DangerRose.copy(alpha = 0.8f), modifier = Modifier.size(17.dp))
                    }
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
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = Color.White),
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
