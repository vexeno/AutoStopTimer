package com.vexeno.autostoptimer.presentation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.graphics.drawable.Drawable
import android.widget.ImageView
import com.vexeno.autostoptimer.BuildConfig
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.zIndex
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.vexeno.autostoptimer.domain.model.DurationUnit
import com.vexeno.autostoptimer.domain.model.ExecutionLog
import com.vexeno.autostoptimer.domain.model.ExecutorType
import com.vexeno.autostoptimer.domain.model.InstalledApp
import com.vexeno.autostoptimer.domain.model.RecentApp
import com.vexeno.autostoptimer.domain.model.StopTask
import com.vexeno.autostoptimer.domain.model.TaskStatus
import com.vexeno.autostoptimer.presentation.theme.ThemePreset
import com.vexeno.autostoptimer.presentation.theme.presetPrimaryColor
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoStopAppScreen(viewModel: MainViewModel) {
    var pillMessage by remember { mutableStateOf("") }
    var isPillVisible by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.statusMessage) {
        val message = viewModel.statusMessage
        if (message.isNotBlank() && message != "准备就绪") {
            pillMessage = message
            isPillVisible = true
            delay(2_000L)
            if (pillMessage == message) {
                isPillVisible = false
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "AutoStop Timer", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = viewModel::refreshAll) {
                        Icon(imageVector = Icons.Filled.Refresh, contentDescription = "刷新")
                    }
                    IconButton(onClick = { viewModel.selectTab(MainTab.Settings) }) {
                        Icon(imageVector = Icons.Filled.Settings, contentDescription = "设置")
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(viewModel.selectedTab, viewModel::selectTab)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            TopMessagePill(
                message = pillMessage,
                visible = isPillVisible,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(1f)
            )
            Crossfade(
                targetState = viewModel.selectedTab,
                animationSpec = tween(durationMillis = 180)
            ) { selectedTab ->
                when (selectedTab) {
                    MainTab.Home -> HomePage(viewModel)
                    MainTab.Apps -> AppPickerPage(viewModel)
                    MainTab.Create -> CreateTaskPage(viewModel)
                    MainTab.Tasks -> TaskListPage(viewModel)
                    MainTab.Settings -> SettingsPage(viewModel)
                }
            }
        }
    }
}

@Composable
private fun TopMessagePill(message: String, visible: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        modifier = modifier,
        visible = visible,
        enter = slideInVertically(initialOffsetY = { -it - 24 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it - 24 }) + fadeOut()
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            tonalElevation = 6.dp
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BottomNavBar(selectedTab: MainTab, onSelect: (MainTab) -> Unit) {
    NavigationBar {
        MainTab.values().forEach { tab ->
            NavigationBarItem(
                selected = tab == selectedTab,
                onClick = { onSelect(tab) },
                icon = {
                    Icon(imageVector = tab.icon, contentDescription = tab.title)
                },
                label = { Text(tab.title) }
            )
        }
    }
}

private val MainTab.icon
    get() = when (this) {
        MainTab.Home -> Icons.Filled.Home
        MainTab.Apps -> Icons.Filled.Apps
        MainTab.Create -> Icons.Filled.AddTask
        MainTab.Tasks -> Icons.Filled.ListAlt
        MainTab.Settings -> Icons.Filled.Settings
    }

@Composable
private fun HomePage(viewModel: MainViewModel) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            SystemStatusCard(
                executor = executorText(viewModel.executorType),
                shizukuStatus = viewModel.shizukuStatus,
                onAuthorize = viewModel::requestShizukuPermission
            )
        }
        viewModel.nextPendingTask?.let { task ->
            item {
                NextTaskCard(
                    task = task,
                    onOpenTasks = { viewModel.selectTab(MainTab.Tasks) }
                )
            }
        }
        item {
            LowPowerBanner("有未完成任务时启用低打扰前台服务守护；任务完成后自动退出。")
        }
        item {
            RecentAppsSection(
                recentApps = viewModel.recentApps,
                onSelect = viewModel::selectRecentApp
            )
        }
        item {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.selectTab(MainTab.Apps) },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Icon(imageVector = Icons.Filled.Apps, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("选择应用")
            }
        }
    }
}

@Composable
private fun NextTaskCard(task: StopTask, onOpenTasks: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "下一次自动停止",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "还有 ${remainingTimeText(task.triggerAtMillis)} 将停止 ${task.appName}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${task.packageName} · 触发时间 ${formatTime(task.triggerAtMillis)}",
                style = MaterialTheme.typography.bodySmall
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onOpenTasks, shape = RoundedCornerShape(18.dp)) {
                    Text("查看任务")
                }
            }
        }
    }
}

@Composable
private fun LowPowerBanner(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun RecentAppsSection(recentApps: List<RecentApp>, onSelect: (RecentApp) -> Unit) {
    if (recentApps.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "最近选择",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            recentApps.forEach { app ->
                RecentAppChip(app = app, onClick = { onSelect(app) })
            }
        }
    }
}

@Composable
private fun RecentAppChip(app: RecentApp, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .width(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = app.label,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = appTypeText(app.isSystemApp) + " · " + app.packageName,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SystemStatusCard(
    executor: String,
    shizukuStatus: String,
    onAuthorize: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("系统服务", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Text("当前执行引擎：$executor", style = MaterialTheme.typography.bodyLarge)
            Text(shizukuStatus, style = MaterialTheme.typography.bodySmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onAuthorize, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Settings, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("授权 Shizuku")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppPickerPage(viewModel: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextField(
            modifier = Modifier.fillMaxWidth(),
            value = viewModel.searchQuery,
            onValueChange = viewModel::updateSearchQuery,
            placeholder = { Text("搜索应用名或包名") },
            leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = TextFieldDefaults.textFieldColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            )
        )
        AppScopeFilterRow(
            selected = viewModel.appScopeFilter,
            onSelect = viewModel::updateAppScopeFilter
        )
        Text(
            text = "系统应用也可选择；停止系统应用可能影响蓝牙、通知或系统功能。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Crossfade(
            targetState = viewModel.isLoadingApps,
            animationSpec = tween(durationMillis = 180)
        ) { isLoading ->
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            Text(
                                text = "正在读取应用列表",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
                viewModel.filteredApps.isEmpty() -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        EmptyState("没有匹配当前搜索和筛选的应用。")
                        Button(onClick = viewModel::refreshApps, shape = RoundedCornerShape(22.dp)) {
                            Text("刷新应用")
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = viewModel.filteredApps,
                            key = { app -> app.packageName }
                        ) { app ->
                            AppRow(app = app, onClick = { viewModel.selectApp(app) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppScopeFilterRow(selected: AppScopeFilter, onSelect: (AppScopeFilter) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppScopeFilter.values().forEach { filter ->
            val colors = if (filter == selected) {
                ButtonDefaults.buttonColors()
            } else {
                ButtonDefaults.outlinedButtonColors()
            }
            OutlinedButton(
                onClick = { onSelect(filter) },
                shape = RoundedCornerShape(18.dp),
                colors = colors,
                contentPadding = PaddingValues(horizontal = 14.dp)
            ) {
                Text(filter.title)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateTaskPage(viewModel: MainViewModel) {
    val app = viewModel.selectedApp
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppSelectorRow(
            app = app,
            onClick = { viewModel.selectTab(MainTab.Apps) }
        )
        RecentAppsSection(
            recentApps = viewModel.recentApps,
            onSelect = viewModel::selectRecentApp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.durationValue,
                onValueChange = viewModel::updateDurationValue,
                label = { Text("倒计时") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp)
            )
            DurationUnitRow(viewModel.durationUnit, viewModel::updateDurationUnit)
        }
        SwitchRow(
            title = "到时执行 force-stop",
            subtitle = "到点后立即停止目标应用",
            checked = viewModel.actionForceStop,
            onCheckedChange = viewModel::updateForceStop
        )
        SwitchRow(
            title = "执行后保留通知",
            subtitle = "保留一条完成提示，便于确认结果",
            checked = viewModel.actionNotify,
            onCheckedChange = viewModel::updateNotify
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            onClick = viewModel::createTask,
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text("保存任务")
        }
    }
}

@Composable
private fun DurationUnitRow(selected: DurationUnit, onSelect: (DurationUnit) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DurationUnit.values().forEach { unit ->
            val isSelected = unit == selected
            val colors = if (isSelected) {
                ButtonDefaults.buttonColors()
            } else {
                ButtonDefaults.outlinedButtonColors()
            }
            OutlinedButton(
                modifier = Modifier.height(56.dp),
                onClick = { onSelect(unit) },
                shape = RoundedCornerShape(16.dp),
                colors = colors,
                contentPadding = PaddingValues(horizontal = 14.dp)
            ) {
                Text(unit.label)
            }
        }
    }
}

@Composable
private fun AppSelectorRow(app: InstalledApp?, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (app == null) {
                    Icon(imageVector = Icons.Filled.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                } else {
                    AndroidView(
                        modifier = Modifier.size(40.dp),
                        factory = { context ->
                            ImageView(context).apply { setImageDrawable(app.icon) }
                        },
                        update = { imageView -> imageView.setImageDrawable(app.icon) }
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app?.label ?: "选择目标应用",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = app?.let { appTypeText(it) + " · " + it.packageName }
                        ?: "点击选择一个要定时停止的应用",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Icon(imageVector = Icons.Filled.ArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
            Switch(
                modifier = Modifier.scale(0.86f),
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun TaskListPage(viewModel: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = viewModel::refreshAll, shape = RoundedCornerShape(22.dp)) {
                Text("刷新状态")
            }
        }
        if (viewModel.tasks.isEmpty()) {
            EmptyState("暂无定时任务。")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = viewModel.tasks,
                    key = { task -> task.id }
                ) { task ->
                    TaskCard(
                        task = task,
                        icon = viewModel.iconForPackage(task.packageName),
                        onDelete = { viewModel.deleteTask(task) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskHeader(task: StopTask, icon: Drawable) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AndroidView(
                modifier = Modifier.size(42.dp),
                factory = { context -> ImageView(context).apply { setImageDrawable(icon) } },
                update = { imageView -> imageView.setImageDrawable(icon) }
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.appName,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = task.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusPill(task.status)
        }
    }
}

@Composable
private fun StatusPill(status: TaskStatus) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = statusContainerColor(status),
        contentColor = statusTextColor(status)
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            text = taskStatusText(status),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TaskCard(task: StopTask, icon: Drawable, onDelete: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskHeader(task = task, icon = icon)
        val timingText = taskTimingText(task)
        LowPowerBanner(
            if (timingText.isBlank()) {
                "触发时间 ${formatTime(task.triggerAtMillis)}"
            } else {
                "触发时间 ${formatTime(task.triggerAtMillis)}\n$timingText"
            }
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onDelete, shape = RoundedCornerShape(22.dp)) {
                Text("删除任务")
            }
        }
    }
}

@Composable
private fun SettingsPage(viewModel: MainViewModel) {
    var settingsView: SettingsView? by remember { mutableStateOf(null) }

    BackHandler(enabled = settingsView != null) {
        settingsView = when (settingsView) {
            SettingsView.EXECUTION_LOG,
            SettingsView.DEBUG_LOG -> SettingsView.LOGS
            SettingsView.LOGS,
            SettingsView.RELIABILITY -> null
            null -> null
        }
    }

    Crossfade(
        targetState = settingsView,
        animationSpec = tween(durationMillis = 180)
    ) { view ->
        when (view) {
            null -> SettingsHomePage(
                viewModel = viewModel,
                onOpenReliability = { settingsView = SettingsView.RELIABILITY },
                onOpenLogs = { settingsView = SettingsView.LOGS }
            )
            SettingsView.LOGS -> LogHubPage(
                viewModel = viewModel,
                onBack = { settingsView = null },
                onOpen = { settingsView = it }
            )
            SettingsView.RELIABILITY -> ReliabilityPage(
                viewModel = viewModel,
                onBack = { settingsView = null }
            )
            SettingsView.EXECUTION_LOG -> LogDetailPage(
                viewModel = viewModel,
                view = LogView.EXECUTION,
                onBack = { settingsView = SettingsView.LOGS }
            )
            SettingsView.DEBUG_LOG -> LogDetailPage(
                viewModel = viewModel,
                view = LogView.DEBUG,
                onBack = { settingsView = SettingsView.LOGS }
            )
        }
    }
}

@Composable
private fun SettingsHomePage(viewModel: MainViewModel, onOpenReliability: () -> Unit, onOpenLogs: () -> Unit) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "主题色",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "选择一套柔和配色，立即生效。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ThemePreset.values().forEach { preset ->
                ColorSwatch(
                    preset = preset,
                    selected = preset == viewModel.themeKey,
                    onClick = { viewModel.setTheme(preset) }
                )
            }
        }
        SettingsEntryCard(
            title = "可靠性与保活",
            subtitle = if (viewModel.reliabilityStatus.isReady) "关键权限已就绪" else "检查通知、精确闹钟、电池无限制与厂商后台设置",
            count = reliabilityReadyCount(viewModel),
            onClick = onOpenReliability
        )
        SettingsEntryCard(
            title = "日志",
            subtitle = "执行日志与诊断日志",
            count = viewModel.logs.size + viewModel.appDebugLogs.size,
            onClick = onOpenLogs
        )
        AboutCard()
    }
}

@Composable
private fun ReliabilityPage(viewModel: MainViewModel, onBack: () -> Unit) {
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        viewModel.refreshReliabilityStatus()
    }
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.refreshReliabilityStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "返回")
            }
            Text(
                text = "可靠性与保活",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.weight(1f))
            OutlinedButton(onClick = viewModel::refreshReliabilityStatus, shape = RoundedCornerShape(18.dp)) {
                Text("刷新")
            }
        }
        InfoCard(
            title = if (viewModel.reliabilityStatus.isReady) "关键权限已就绪" else "建议补全关键权限",
            body = "有未完成任务时，AutoStop Timer 会启动一条低打扰前台通知守护任务；任务全部完成或取消后自动停止。",
            icon = "R"
        )
        SwitchRow(
            title = "隐藏最近任务卡片",
            subtitle = "开启后 AutoStop Timer 会从最近任务列表中隐藏，降低误滑清理概率；不影响系统是否会回收进程。",
            checked = viewModel.hideFromRecents,
            onCheckedChange = viewModel::updateHideFromRecents
        )
        ReliabilityActionCard(
            title = "通知权限",
            subtitle = "任务期间前台服务需要显示低打扰通知。",
            ready = viewModel.reliabilityStatus.isNotificationAllowed,
            actionText = "打开通知设置",
            onClick = viewModel::openNotificationSettings
        )
        ReliabilityActionCard(
            title = "精确闹钟",
            subtitle = "允许后可使用 setExactAndAllowWhileIdle 尽量按时触发。",
            ready = viewModel.reliabilityStatus.canScheduleExactAlarms,
            actionText = "打开精确闹钟设置",
            onClick = viewModel::openExactAlarmSettings
        )
        ReliabilityActionCard(
            title = "电池无限制 / 不优化",
            subtitle = "降低 Doze 与系统省电策略导致的延迟或漏执行。",
            ready = viewModel.reliabilityStatus.isIgnoringBatteryOptimizations,
            actionText = "请求电池无限制",
            onClick = viewModel::requestIgnoreBatteryOptimizations
        )
        ReliabilityActionCard(
            title = "厂商后台设置",
            subtitle = "小米/华为/OPPO/vivo/三星等系统请手动允许自启动、后台运行，并在最近任务中锁定本应用。此项无法通用检测。",
            ready = false,
            actionText = "打开应用详情",
            onClick = viewModel::openAppDetailsSettings
        )
    }
}

@Composable
private fun ReliabilityActionCard(
    title: String,
    subtitle: String,
    ready: Boolean,
    actionText: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(if (ready) TaskStatus.COMPLETED else TaskStatus.PENDING)
                Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onClick, shape = RoundedCornerShape(18.dp)) {
                    Text(actionText)
                }
            }
        }
    }
}

private fun reliabilityReadyCount(viewModel: MainViewModel): Int {
    val status = viewModel.reliabilityStatus
    return listOf(
        status.isNotificationAllowed,
        status.canScheduleExactAlarms,
        status.isIgnoringBatteryOptimizations
    ).count { it }
}

@Composable
private fun LogHubPage(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpen: (SettingsView) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "返回")
            }
            Text(
                text = "日志",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        SettingsEntryCard(
            title = "执行日志",
            subtitle = "查看每次 force-stop 的实际命令与结果",
            count = viewModel.logs.size,
            onClick = { onOpen(SettingsView.EXECUTION_LOG) }
        )
        SettingsEntryCard(
            title = "诊断日志",
            subtitle = "查看应用运行期的诊断输出（仅 Debug 包）",
            count = viewModel.appDebugLogs.size,
            onClick = { onOpen(SettingsView.DEBUG_LOG) }
        )
    }
}

enum class SettingsView { RELIABILITY, LOGS, EXECUTION_LOG, DEBUG_LOG }

@Composable
private fun AboutCard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "关于",
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "AutoStop Timer 是一个纯本地倒计时停用工具，到点后通过 Root 或 Shizuku 执行 force-stop。无网络、无广告、无分析，不收集用户数据。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "版本：${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                modifier = Modifier.clickable {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/vexeno/AutoStopTimer")))
                },
                text = "仓库：https://github.com/vexeno/AutoStopTimer",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

enum class LogView { EXECUTION, DEBUG }

@Composable
private fun SettingsEntryCard(
    title: String,
    subtitle: String,
    count: Int? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
            if (count != null) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Icon(imageVector = Icons.Filled.ArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun LogDetailPage(
    viewModel: MainViewModel,
    view: LogView,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val debugLogText = viewModel.appDebugLogs.joinToString("\n")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(onClick = onBack, shape = RoundedCornerShape(22.dp)) {
            Text("返回")
        }
        Button(
            onClick = {
                viewModel.loadLogs()
                viewModel.loadAppDebugLogs()
            },
            shape = RoundedCornerShape(22.dp)
        ) {
            Text("刷新")
        }
        Spacer(modifier = Modifier.weight(1f))
        when (view) {
            LogView.EXECUTION -> {
                if (viewModel.logs.isNotEmpty()) {
                    val text = viewModel.logs.joinToString("\n\n") { log ->
                        val body = "${log.command}\n${if (log.success) "成功" else "失败"}: ${log.errorMessage ?: log.result}"
                        "${formatTime(log.timeMillis)} · ${log.executorType.name}\n$body"
                    }
                    OutlinedButton(
                        onClick = { copyText(context, "执行日志", text) },
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Text("全部复制")
                    }
                }
            }
            LogView.DEBUG -> {
                if (debugLogText.isNotBlank()) {
                    OutlinedButton(
                        onClick = { copyText(context, "应用诊断日志", debugLogText) },
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Text("复制诊断日志")
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.size(12.dp))

    when (view) {
        LogView.EXECUTION -> {
            if (viewModel.logs.isEmpty()) {
                EmptyState("暂无执行日志。")
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    viewModel.logs.forEach { log ->
                        val body = "${log.command}\n${if (log.success) "成功" else "失败"}: ${log.errorMessage ?: log.result}"
                        val fullText = "${formatTime(log.timeMillis)} · ${log.executorType.name}\n$body"
                        LogCard(
                            title = "${formatTime(log.timeMillis)} · ${log.executorType.name}",
                            body = body,
                            onCopy = { copyText(context, "执行日志", fullText) }
                        )
                    }
                }
            }
        }
        LogView.DEBUG -> {
            if (debugLogText.isBlank()) {
                EmptyState("暂无诊断日志。")
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LogCard(
                        title = "应用诊断日志（可长按选择）",
                        body = debugLogText,
                        onCopy = { copyText(context, "应用诊断日志", debugLogText) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSwatch(
    preset: ThemePreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = presetPrimaryColor(preset)
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color)
            .then(
                if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "已选 ${preset.label}",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AppRow(app: InstalledApp, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AndroidView(
                modifier = Modifier.size(40.dp),
                factory = { context ->
                    ImageView(context).apply { setImageDrawable(app.icon) }
                },
                update = { imageView -> imageView.setImageDrawable(app.icon) }
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = app.label, fontWeight = FontWeight.SemiBold)
                Text(text = appTypeText(app) + " · " + app.packageName, style = MaterialTheme.typography.bodySmall)
            }
            Icon(
                imageVector = Icons.Filled.ArrowRight,
                contentDescription = "选择应用"
            )
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String, icon: String = "•") {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = icon,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun LogCard(title: String, body: String, onCopy: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedButton(onClick = onCopy, shape = RoundedCornerShape(18.dp)) {
                    Text("复制这条")
                }
            }
            SelectionContainer {
                Text(
                    text = body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private fun copyText(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

@Composable
private fun EmptyState(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = MaterialTheme.colorScheme.onBackground)
    }
}

private fun appTypeText(app: InstalledApp): String = appTypeText(app.isSystemApp)

private fun appTypeText(isSystemApp: Boolean): String = if (isSystemApp) "系统" else "用户"

private fun executorText(type: ExecutorType): String = when (type) {
    ExecutorType.ROOT -> "Root 可用：将使用 su -c 执行 am force-stop。"
    ExecutorType.SHIZUKU -> "Shizuku 可用：将通过 Shizuku 授权进程执行 am force-stop。"
    ExecutorType.NONE -> "无可用执行引擎：请在具备 Root 的设备上运行，或安装并授权 Shizuku。"
}

private fun taskStatusText(status: TaskStatus): String = when (status) {
    TaskStatus.PENDING -> "等待中"
    TaskStatus.RUNNING -> "执行中"
    TaskStatus.COMPLETED -> "已完成"
    TaskStatus.FAILED -> "失败"
    TaskStatus.CANCELLED -> "已取消"
}

@Composable
private fun statusContainerColor(status: TaskStatus): Color = when (status) {
    TaskStatus.PENDING,
    TaskStatus.RUNNING -> MaterialTheme.colorScheme.primaryContainer
    TaskStatus.COMPLETED -> Color(0xFFD7EAD8)
    TaskStatus.FAILED -> MaterialTheme.colorScheme.errorContainer
    TaskStatus.CANCELLED -> MaterialTheme.colorScheme.surface
}

@Composable
private fun statusTextColor(status: TaskStatus): Color = when (status) {
    TaskStatus.PENDING,
    TaskStatus.RUNNING -> MaterialTheme.colorScheme.onPrimaryContainer
    TaskStatus.COMPLETED -> Color(0xFF2F5F35)
    TaskStatus.FAILED -> MaterialTheme.colorScheme.onErrorContainer
    TaskStatus.CANCELLED -> MaterialTheme.colorScheme.onSurface
}

private fun taskTimingText(task: StopTask): String = when (task.status) {
    TaskStatus.PENDING,
    TaskStatus.RUNNING -> "剩余 ${remainingTimeText(task.triggerAtMillis)}"
    TaskStatus.FAILED -> task.lastError?.let { "失败：$it" }.orEmpty()
    TaskStatus.COMPLETED,
    TaskStatus.CANCELLED -> ""
}

private fun remainingTimeText(triggerAtMillis: Long): String {
    val remainingMillis = triggerAtMillis - System.currentTimeMillis()
    if (remainingMillis <= 0L) {
        return "已到时间"
    }
    val totalSeconds = remainingMillis / 1_000L
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return when {
        hours > 0 -> "${hours}小时${minutes}分钟"
        minutes > 0 -> "${minutes}分钟${seconds}秒"
        else -> "${seconds}秒"
    }
}

private fun formatTime(timeMillis: Long): String = SimpleDateFormat(
    "MM-dd HH:mm:ss",
    Locale.getDefault()
).format(Date(timeMillis))
