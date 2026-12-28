package com.cacaofarm.assistant.presentation.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cacaofarm.assistant.presentation.components.CacaoTextField
import com.cacaofarm.assistant.presentation.theme.ForestGreen
import com.cacaofarm.assistant.presentation.theme.ForestGreenDark
import com.cacaofarm.assistant.presentation.theme.HarvestGold
import com.cacaofarm.assistant.security.PinSecurityHelper
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1300L)
        onFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(ForestGreen, ForestGreenDark))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            AsyncImage(
                model = R.drawable.app_icon_cacao,
                contentDescription = "Cacao Farm Assistant Logo",
                placeholder = if (LocalInspectionMode.current) painterResource(R.drawable.app_icon_cacao) else null,
                modifier = Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(28.dp)),
                contentScale = ContentScale.Crop
            )
            Text(
                text = "Cacao Farm Assistant",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Grow Smarter. Harvest Better.",
                style = MaterialTheme.typography.titleMedium,
                color = HarvestGold,
                textAlign = TextAlign.Center
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.WifiOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("100% Offline • Local Storage", style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onComplete: (loadDemo: Boolean, farmName: String, ownerName: String) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()
    var farmName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }

    val slides = listOf(
        Triple(R.drawable.img_cacao_plantation_hero, "Manage your cacao plantation", "Organize unlimited farms, production zones, cacao varieties, shade stands, and tree inventories in one structured field ledger."),
        Triple(R.drawable.img_cacao_beans_harvest, "Monitor harvests, expenses & profit", "Track wet-to-dry bean recovery, fermentation batches, pest scouting, fertilizer stock, worker payroll, and exact farm profitability."),
        Triple(R.drawable.img_empty_farm, "Anytime, anywhere, without internet", "Built strictly for offline field use. No online accounts, no mobile data required, plus full local PDF/CSV reports and ZIP backups.")
    )

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cacao Farm Assistant",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                if (pagerState.currentPage < 3) {
                    TextButton(onClick = { scope.launch { pagerState.animateScrollToPage(3) } }) {
                        Text("Skip")
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                if (page < 3) {
                    val (imgRes, title, desc) = slides[page]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AsyncImage(
                            model = imgRes,
                            contentDescription = title,
                            placeholder = if (LocalInspectionMode.current) painterResource(imgRes) else null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(if (page == 2) 1.25f else 4f / 3f)
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Spacer(Modifier.height(28.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Set up your local farm",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "No account registration needed. Everything stays safely on this phone.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CacaoTextField(
                            value = farmName,
                            onValueChange = { farmName = it },
                            label = "Farm Name (e.g. San Isidro Cacao Farm)"
                        )
                        CacaoTextField(
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            label = "Owner / Manager Name"
                        )
                        Button(
                            onClick = { onComplete(false, farmName.ifBlank { "My Cacao Farm" }, ownerName.ifBlank { "Farm Owner" }) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("create_farm_onboarding_btn")
                        ) {
                            Text("Create Local Farm & Start")
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f))
                            Text("  OR EXPLORE FIRST  ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            HorizontalDivider(modifier = Modifier.weight(1f))
                        }
                        OutlinedButton(
                            onClick = { onComplete(true, "", "") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("load_demo_onboarding_btn")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Load Demo Farm (2 ha • 1,200 Trees)")
                        }
                    }
                }
            }

            if (pagerState.currentPage < 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(4) { idx ->
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(if (idx == pagerState.currentPage) 24.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx == pagerState.currentPage) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline
                                    )
                            )
                        }
                    }
                    Button(
                        onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_next_btn")
                    ) {
                        Text(if (pagerState.currentPage == 2) "Get Started" else "Next")
                    }
                }
            }
        }
    }
}

@Composable
fun PinLockScreen(
    salt: String,
    expectedHash: String,
    onUnlocked: () -> Unit
) {
    var entered by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text("Enter Farm PIN", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text("Local device protection is enabled.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
            CacaoTextField(
                value = entered,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { entered = it; error = null } },
                label = "4–6 digit PIN",
                keyboardType = KeyboardType.NumberPassword,
                supportingText = error
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (PinSecurityHelper.verifyPin(entered, salt, expectedHash)) {
                        onUnlocked()
                    } else {
                        error = "Incorrect PIN. Try again."
                        entered = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
            ) {
                Text("Unlock")
            }
        }
    }
}
