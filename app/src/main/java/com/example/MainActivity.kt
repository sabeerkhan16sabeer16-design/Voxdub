package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.components.*
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.PurpleGradientEnd
import com.example.ui.theme.PurpleGradientStart
import com.example.ui.theme.VioletSecondary
import com.example.ui.theme.VoxDubTheme

import com.example.ui.theme.FrostedGlassBackground
import androidx.compose.foundation.border

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            VoxDubTheme(darkTheme = true) {
                VoxDubApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoxDubApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val selectedTab by viewModel.selectedTab.collectAsState()
    val userCredits by viewModel.userCredits.collectAsState()
    val userPlan by viewModel.userPlan.collectAsState()

    val faqList by viewModel.faqList.collectAsState()
    val faqSearchQuery by viewModel.faqSearchQuery.collectAsState()
    val isYearlyBilling by viewModel.isYearlyBilling.collectAsState()
    val newsletterEmail by viewModel.newsletterEmail.collectAsState()
    val newsletterSubscribed by viewModel.newsletterSubscribed.collectAsState()
    val savedProjects by viewModel.savedProjects.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    // Show toast for status messages
    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearStatusMessage()
        }
    }

    FrostedGlassBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(PurpleGradientStart, CyanAccent))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Subtitles,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "VoxDub AI",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    fontSize = 18.sp
                                )
                            )
                        }
                    },
                    actions = {
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = CyanAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$userCredits Credits",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF0F172A).copy(alpha = 0.75f),
                        titleContentColor = Color.White
                    ),
                    modifier = Modifier.border(width = 0.5.dp, color = Color.White.copy(alpha = 0.1f))
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF0F172A).copy(alpha = 0.82f),
                    contentColor = Color.White,
                    modifier = Modifier
                        .border(width = 0.5.dp, color = Color.White.copy(alpha = 0.12f))
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { viewModel.setSelectedTab(0) },
                        icon = { Icon(Icons.Default.Movie, contentDescription = "Studio") },
                        label = { Text("Studio") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyanAccent,
                            selectedTextColor = CyanAccent,
                            indicatorColor = Color(0xFF4F46E5).copy(alpha = 0.35f),
                            unselectedIconColor = Color(0xFF94A3B8),
                            unselectedTextColor = Color(0xFF94A3B8)
                        ),
                        modifier = Modifier.testTag("nav_studio_tab")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { viewModel.setSelectedTab(1) },
                        icon = { Icon(Icons.Default.Public, contentDescription = "Showcase Landing") },
                        label = { Text("Showcase") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyanAccent,
                            selectedTextColor = CyanAccent,
                            indicatorColor = Color(0xFF4F46E5).copy(alpha = 0.35f),
                            unselectedIconColor = Color(0xFF94A3B8),
                            unselectedTextColor = Color(0xFF94A3B8)
                        ),
                        modifier = Modifier.testTag("nav_showcase_tab")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { viewModel.setSelectedTab(2) },
                        icon = { Icon(Icons.Default.Folder, contentDescription = "Projects") },
                        label = { Text("Projects") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyanAccent,
                            selectedTextColor = CyanAccent,
                            indicatorColor = Color(0xFF4F46E5).copy(alpha = 0.35f),
                            unselectedIconColor = Color(0xFF94A3B8),
                            unselectedTextColor = Color(0xFF94A3B8)
                        ),
                        modifier = Modifier.testTag("nav_history_tab")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { viewModel.setSelectedTab(3) },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyanAccent,
                            selectedTextColor = CyanAccent,
                            indicatorColor = Color(0xFF4F46E5).copy(alpha = 0.35f),
                            unselectedIconColor = Color(0xFF94A3B8),
                            unselectedTextColor = Color(0xFF94A3B8)
                        ),
                        modifier = Modifier.testTag("nav_settings_tab")
                    )
                }
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Crossfade(targetState = selectedTab, label = "tab_switch") { tab ->
                    when (tab) {
                        0 -> TranslateStudioScreen(viewModel = viewModel)
                        1 -> ShowcaseLandingScreen(
                            viewModel = viewModel,
                            onGetStartedClick = { viewModel.setSelectedTab(0) }
                        )
                        2 -> HistoryScreen(
                            projects = savedProjects,
                            viewModel = viewModel
                        )
                        3 -> SettingsScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun ShowcaseLandingScreen(
    viewModel: MainViewModel,
    onGetStartedClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val isYearlyBilling by viewModel.isYearlyBilling.collectAsState()
    val currentPlan by viewModel.userPlan.collectAsState()
    val faqList by viewModel.faqList.collectAsState()
    val faqSearchQuery by viewModel.faqSearchQuery.collectAsState()
    val newsletterEmail by viewModel.newsletterEmail.collectAsState()
    val newsletterSubscribed by viewModel.newsletterSubscribed.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        // 1. Hero Section
        HeroSection(onGetStartedClick = onGetStartedClick)

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Features Section
        FeaturesSection()

        Spacer(modifier = Modifier.height(16.dp))

        // 3. How It Works Section
        HowItWorksSection(onTryStepAction = onGetStartedClick)

        Spacer(modifier = Modifier.height(16.dp))

        // 3.5 Demo Video Showcase Section
        DemoVideoShowcaseSection(onTryDemoClick = onGetStartedClick)

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Pricing Section
        PricingSection(
            isYearly = isYearlyBilling,
            onToggleBilling = { viewModel.toggleBillingPeriod() },
            onSelectPlan = { planName -> viewModel.upgradePlan(planName) },
            currentPlan = currentPlan
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 5. Testimonials Section
        TestimonialsSection(testimonials = viewModel.testimonials)

        Spacer(modifier = Modifier.height(16.dp))

        // 6. FAQ Section
        FaqSection(
            faqList = faqList,
            searchQuery = faqSearchQuery,
            onSearchChange = { viewModel.setFaqSearchQuery(it) },
            onToggleExpand = { viewModel.toggleFaqExpand(it) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 7. Footer Section
        FooterSection(
            emailValue = newsletterEmail,
            onEmailChange = { viewModel.setNewsletterEmail(it) },
            onSubscribe = { viewModel.subscribeNewsletter() },
            isSubscribed = newsletterSubscribed
        )
    }
}
