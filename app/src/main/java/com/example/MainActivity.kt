package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Upgrade
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameCatalog
import com.example.game.GameViewModel
import com.example.game.KitchenAudioEngine
import com.example.game.StoryCatalog
import com.example.ui.DailyChallengeTab
import com.example.ui.GameScreen
import com.example.ui.HeroCustomizerTab
import com.example.ui.HomeScreen
import com.example.ui.LeaderboardTab
import com.example.ui.PerksTab
import com.example.ui.PlayMapTab
import com.example.ui.SecretIngredientsScreen
import com.example.ui.StardewDialogueOverlay
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.KitchenRushTheme
import com.example.ui.theme.WarmIvory

private enum class HubTab(
    val routeId: String,
    val labelRes: Int,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    PLAY("hub_play", R.string.nav_play, Icons.Filled.PlayArrow, Icons.Outlined.PlayArrow),
    HERO("hub_hero", R.string.nav_hero, Icons.Filled.Person, Icons.Outlined.Person),
    PERKS("hub_perks", R.string.nav_perks, Icons.Filled.Upgrade, Icons.Outlined.Upgrade),
    DAILY("hub_daily", R.string.nav_daily, Icons.Filled.LocalFireDepartment, Icons.Outlined.LocalFireDepartment),
    RANKS("hub_ranks", R.string.nav_ranks, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KitchenRushTheme {
                KitchenRushApp()
            }
        }
    }
}

@Composable
private fun KitchenRushApp(vm: GameViewModel = viewModel()) {
    val progress by vm.progress.collectAsStateWithLifecycle()
    val gameState by vm.gameState.collectAsStateWithLifecycle()
    var showingHome by rememberSaveable { mutableStateOf(true) }
    var selectedTab by rememberSaveable { mutableStateOf(HubTab.PLAY) }
    var showingSecretIngredients by rememberSaveable { mutableStateOf(false) }
    var replayIntroRequested by rememberSaveable { mutableStateOf(false) }
    var introDismissedSession by rememberSaveable { mutableStateOf(false) }
    var audioMuted by rememberSaveable { mutableStateOf(false) }

    val audioEngine = remember { KitchenAudioEngine() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val inMenu = gameState == null
    val currentSkinId by rememberUpdatedState(progress.selectedSkinId)
    val currentInMenu by rememberUpdatedState(inMenu)
    val currentMuted by rememberUpdatedState(audioMuted)

    LaunchedEffect(progress.selectedSkinId, inMenu, audioMuted) {
        audioEngine.updateState(
            skinId = progress.selectedSkinId,
            inMenu = inMenu,
            muted = audioMuted
        )
    }

    DisposableEffect(lifecycleOwner, audioEngine) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> audioEngine.updateState(
                    skinId = currentSkinId,
                    inMenu = currentInMenu,
                    muted = currentMuted
                )
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> audioEngine.pauseAll()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            audioEngine.release()
        }
    }

    // Intercept every tap across the entire app (without consuming it!) for a subtle wooden key-tap SFX
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(audioEngine) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (event.changes.any { it.changedToDownIgnoreConsumed() }) {
                            audioEngine.playClick()
                        }
                    }
                }
            }
    ) {
        val activeGame = gameState
        if (activeGame != null) {
            GameScreen(
                state = activeGame,
                unlockedTowers = progress.unlockedTowers,
                onFieldTap = vm::onFieldTapped,
                onStartWave = vm::triggerNextWave,
                onCallWaveEarly = vm::callWaveEarly,
                onBuildTower = vm::buildTower,
                onUpgradeTower = vm::upgradeTower,
                onChooseBranch = vm::chooseTowerBranch,
                onSellTower = vm::sellTower,
                onCyclePriority = vm::cycleTowerPriority,
                onClearSelection = vm::clearSelection,
                onToggleHotSauce = vm::toggleHotSauceMode,
                onToggleHeroAutoAttack = vm::toggleHeroAutoAttack,
                onActivateHeroSkill = vm::activateHeroAbility,
                onCastBurntToast = vm::castBurntToast,
                onCastSmokeBreak = vm::castSmokeBreak,
                onToggleSpeed = vm::toggleSpeed,
                onTogglePause = vm::togglePause,
                onRestart = { vm.startStage(activeGame.stage) },
                onExit = vm::exitGame,
                onHome = {
                    vm.exitGame()
                    showingHome = true
                },
                onNextStage = {
                    val next = GameCatalog.stages.firstOrNull { it.index == activeGame.stage.index + 1 }
                        ?: GameCatalog.stages.first()
                    vm.startStage(next)
                },
                onDismissDialogue = vm::dismissLevelDialogue,
                onOpenFinalTwist = vm::openFinalTwist,
                onCompleteFinalTwist = vm::completeFinalTwist
            )
            return@Box
        }

        if (showingSecretIngredients) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                SecretIngredientsScreen(
                    progress = progress,
                    onBack = { showingSecretIngredients = false }
                )
            }
            return@Box
        }

        if (showingHome) {
            HomeScreen(
                progress = progress,
                audioMuted = audioMuted,
                onToggleAudio = { audioMuted = !audioMuted },
                onStart = {
                    selectedTab = HubTab.PLAY
                    showingHome = false
                },
                onOpenOutfits = {
                    selectedTab = HubTab.HERO
                    showingHome = false
                },
                onOpenPerks = {
                    selectedTab = HubTab.PERKS
                    showingHome = false
                },
                onOpenStory = { replayIntroRequested = true }
            )
        // Replay intro cleanly on top of Home Screen if triggered
        if (replayIntroRequested) {
            StardewDialogueOverlay(
                lines = StoryCatalog.gameIntro,
                finishLabel = "LET'S COOK!",
                isOpeningIntro = true,
                onFinish = {
                    replayIntroRequested = false
                    introDismissedSession = true
                    vm.markIntroSeen()
                }
            )
        }
            return@Box
        }

    BackHandler {
        showingHome = true
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    HubTab.entries.forEach { tab ->
                        val selected = tab == selectedTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { selectedTab = tab },
                            icon = { Icon(if (selected) tab.activeIcon else tab.inactiveIcon, contentDescription = stringResource(tab.labelRes)) },
                            label = { Text(stringResource(tab.labelRes), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("nav_${tab.routeId}")
                        )
                    }
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 960.dp).fillMaxSize()) {
                        HubTabContent(
                            tab = selectedTab,
                            progress = progress,
                            vm = vm,
                            onOpenSecretIngredients = { showingSecretIngredients = true },
                            onOpenPowers = { selectedTab = HubTab.PERKS },
                            onReplayStory = { replayIntroRequested = true },
                            onGoHome = { showingHome = true }
                        )
                    }
                }
            }
        } else {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(
                        containerColor = WarmIvory,
                        tonalElevation = 4.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        HubTab.entries.forEach { tab ->
                            val selected = tab == selectedTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = { Icon(if (selected) tab.activeIcon else tab.inactiveIcon, contentDescription = stringResource(tab.labelRes)) },
                                label = { Text(stringResource(tab.labelRes), style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = WarmIvory,
                                    selectedTextColor = ChiliRed,
                                    indicatorColor = ChiliRed,
                                    unselectedIconColor = EspressoInk.copy(alpha = 0.72f),
                                    unselectedTextColor = EspressoInk.copy(alpha = 0.72f)
                                ),
                                modifier = Modifier.testTag("nav_${tab.routeId}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    HubTabContent(
                        tab = selectedTab,
                        progress = progress,
                        vm = vm,
                        onOpenSecretIngredients = { showingSecretIngredients = true },
                        onOpenPowers = { selectedTab = HubTab.PERKS },
                        onReplayStory = { replayIntroRequested = true },
                        onGoHome = { showingHome = true }
                    )
                }
            }
        }
    }

    // Opening Silhouette-to-Smiling-Chef Story Intro (first launch + replayable from STORY chip)
    val shouldShowIntro = replayIntroRequested || (!progress.hasSeenIntro && !introDismissedSession)
        if (shouldShowIntro) {
            StardewDialogueOverlay(
                lines = StoryCatalog.gameIntro,
                finishLabel = "LET'S COOK!",
                isOpeningIntro = true,
                onFinish = {
                    replayIntroRequested = false
                    introDismissedSession = true
                    vm.markIntroSeen()
                }
            )
        }
    }
}

@Composable
private fun HubTabContent(
    tab: HubTab,
    progress: com.example.game.PlayerProgress,
    vm: GameViewModel,
    onOpenSecretIngredients: () -> Unit,
    onOpenPowers: () -> Unit,
    onReplayStory: () -> Unit,
    onGoHome: () -> Unit
) {
    when (tab) {
        HubTab.PLAY -> PlayMapTab(
            progress = progress,
            onPlayStage = vm::startStage,
            onOpenSecretIngredients = onOpenSecretIngredients,
            onOpenPowers = onOpenPowers,
            onReplayStory = onReplayStory,
            onGoHome = onGoHome
        )
        HubTab.HERO -> HeroCustomizerTab(
            progress = progress,
            onSelectOrUnlockSkin = vm::selectOrUnlockSkin,
            onSelectAbility = vm::selectHeroAbility
        )
        HubTab.PERKS -> PerksTab(
            progress = progress,
            onUpgradePerk = vm::upgradePerk,
            onUnlockTower = vm::unlockTower,
            onUnlockPower = vm::unlockPower,
            onToggleEquipPower = vm::toggleEquipPower
        )
        HubTab.DAILY -> DailyChallengeTab(progress = progress, onPlayDaily = vm::startStage)
        HubTab.RANKS -> LeaderboardTab(progress = progress, onRenameChef = vm::updateChefName)
    }
}
