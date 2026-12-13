package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.PdfReportGenerator
import com.example.data.YogVaaibhavRepository
import com.example.data.attemptAutoSignIn
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.localization.stringsFor
import com.example.model.CatalogDefaults
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.BirthDetailsScreen
import com.example.ui.screens.CareerGuidanceScreen
import com.example.ui.screens.ConfirmationInvoiceScreen
import com.example.ui.screens.DailyHoroscopeScreen
import com.example.ui.screens.DnaVastuScreen
import com.example.ui.screens.NumerologyChartScreen
import com.example.ui.screens.OurServicesScreen
import com.example.ui.screens.PaymentCheckoutScreen
import com.example.ui.screens.PersonalDashboardScreen
import com.example.ui.screens.ProblemSolutionReportScreen
import com.example.ui.screens.ProductDetailsScreen
import com.example.ui.screens.ProfileAndSupportScreen
import com.example.ui.screens.RecommendedProductsScreen
import com.example.ui.screens.RegistrationAuthScreen
import com.example.ui.screens.ReportsAndHistoryScreen
import com.example.ui.screens.ServiceBookingScreen
import com.example.ui.screens.ShoppingCartScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VedicBirthChartScreen
import com.example.ui.screens.WelcomeAndLanguageScreen
import com.example.ui.theme.YogVaaibhavTheme
import com.example.viewmodel.UiState
import com.example.viewmodel.YogVaaibhavViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object Routes {
    const val DASHBOARD = "dashboard"
    const val REPORTS_HISTORY = "reports_history"
    const val PRODUCTS = "products"
    const val SERVICES = "services"
    const val PROFILE = "profile"
    const val BIRTH_DETAILS = "birth_details"
    const val VEDIC_CHART = "vedic_chart"
    const val NUMEROLOGY = "numerology"
    const val DNA_VASTU = "dna_vastu"
    const val CAREER = "career"
    const val PROBLEM_SOLUTION = "problem_solution"
    const val DAILY_HOROSCOPE = "daily_horoscope"
    const val PRODUCT_DETAIL = "product_detail/{code}"
    const val SERVICE_BOOKING = "service_booking/{code}"
    const val CART = "cart"
    const val PAYMENT = "payment"
    const val CONFIRMATION = "confirmation/{mode}"
    const val ADMIN = "admin"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YogVaaibhavTheme {
                YogVaaibhavRoot()
            }
        }
    }
}

private enum class UnauthStep { SPLASH, WELCOME, AUTH }

@Composable
fun YogVaaibhavRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var unauthStep by rememberSaveable { mutableStateOf(UnauthStep.SPLASH) }
    var preferredLanguageCode by rememberSaveable { mutableStateOf(AppLanguage.EN.code) }
    val preAuthLang = AppLanguage.fromCode(preferredLanguageCode)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    val user = currentUser
    if (user == null) {
        CompositionLocalProvider(
            LocalAppLanguage provides preAuthLang,
            LocalAppStrings provides stringsFor(preAuthLang)
        ) {
            when (unauthStep) {
                UnauthStep.SPLASH -> SplashScreen(onFinished = { unauthStep = UnauthStep.WELCOME })
                UnauthStep.WELCOME -> WelcomeAndLanguageScreen(
                    selectedLanguage = preAuthLang,
                    onLanguageSelected = { preferredLanguageCode = it.code },
                    onContinue = { unauthStep = UnauthStep.AUTH }
                )
                UnauthStep.AUTH -> RegistrationAuthScreen(
                    selectedLanguage = preAuthLang,
                    onLanguageSelected = { preferredLanguageCode = it.code },
                    onAuthSuccess = {}
                )
            }
        }
    } else {
        key(user.uid) {
            AuthenticatedYogVaaibhavApp(
                currentUserId = user.uid,
                currentUserEmail = user.email.orEmpty(),
                currentUserDisplayName = user.displayName.orEmpty(),
                initialLanguage = preAuthLang,
                onSignOut = {
                    signOutUser(credentialManager, scope) {
                        unauthStep = UnauthStep.AUTH
                    }
                }
            )
        }
    }
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
private fun AuthenticatedYogVaaibhavApp(
    currentUserId: String,
    currentUserEmail: String,
    currentUserDisplayName: String,
    initialLanguage: AppLanguage,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: YogVaaibhavViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                YogVaaibhavViewModel(
                    repository = YogVaaibhavRepository(db),
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail,
                    currentUserDisplayName = currentUserDisplayName,
                    initialLanguage = initialLanguage
                )
            }
        }
    )

    val language by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val fullReport by viewModel.fullReport.collectAsStateWithLifecycle()
    val savedReportsState by viewModel.savedReportsState.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    val supportTicketsState by viewModel.supportTicketsState.collectAsStateWithLifecycle()
    val guidanceConfig by viewModel.guidanceConfig.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val services by viewModel.services.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val lastOrder by viewModel.lastConfirmedOrder.collectAsStateWithLifecycle()
    val lastBooking by viewModel.lastConfirmedBooking.collectAsStateWithLifecycle()
    val adminCustomers by viewModel.adminCustomers.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        if (!feedback.isNullOrBlank()) {
            snackbarHostState.showSnackbar(feedback.orEmpty())
            viewModel.clearFeedback()
        }
    }

    val strings = stringsFor(language)
    val cartCount = cartItems.sumOf { it.quantity }

    val downloadFullPdfAction: () -> Unit = {
        val rep = fullReport
        if (rep != null) {
            PdfReportGenerator.generatePersonalReportPdf(context, rep)
                .onSuccess { file ->
                    PdfReportGenerator.sharePdf(context, file, "Share YogVaaibhav Report PDF")
                    viewModel.showFeedback("PDF report ready to view or share")
                }
                .onFailure { err ->
                    viewModel.showFeedback(err.localizedMessage ?: "PDF export failed")
                }
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalAppStrings provides strings
    ) {
        when (val pState = profileState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@CompositionLocalProvider
            }
            is UiState.Error -> {
                BirthDetailsScreen(
                    existingProfile = null,
                    defaultName = currentUserDisplayName,
                    isBusy = isBusy,
                    canNavigateBack = false,
                    onBack = {},
                    onSubmit = { name, mob, verified, dob, time, city, consent ->
                        viewModel.saveBirthDetailsAndGenerateReport(name, mob, verified, dob, time, city, consent) {}
                    }
                )
                return@CompositionLocalProvider
            }
            is UiState.Success -> {
                val profile = pState.data
                if (profile == null || !profile.hasCompleteBirthDetails()) {
                    BirthDetailsScreen(
                        existingProfile = profile,
                        defaultName = currentUserDisplayName,
                        isBusy = isBusy,
                        canNavigateBack = false,
                        onBack = {},
                        onSubmit = { name, mob, verified, dob, time, city, consent ->
                            viewModel.saveBirthDetailsAndGenerateReport(name, mob, verified, dob, time, city, consent) {}
                        }
                    )
                    return@CompositionLocalProvider
                }
            }
        }

        val currentProfile = (profileState as? UiState.Success)?.data
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        val tabs = listOf(
            NavTab(Routes.DASHBOARD, strings.navDashboard, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavTab(Routes.REPORTS_HISTORY, strings.navReports, Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_reports"),
            NavTab(Routes.PRODUCTS, strings.navShop, Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag, "nav_products"),
            NavTab(Routes.SERVICES, strings.navServices, Icons.Filled.SupportAgent, Icons.Outlined.SupportAgent, "nav_services"),
            NavTab(Routes.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
        val topLevelRoutes = remember { tabs.map { it.route }.toSet() }
        val showChrome = currentRoute in topLevelRoutes

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showChrome && !useRail) {
                        NavigationBar(windowInsets = WindowInsets.navigationBars) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    if (showChrome && useRail) {
                        NavigationRail {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.DASHBOARD,
                        modifier = Modifier.weight(1f).fillMaxSize()
                    ) {
                        composable(Routes.DASHBOARD) {
                            PersonalDashboardScreen(
                                report = fullReport,
                                guidanceConfig = guidanceConfig,
                                products = products,
                                cartCount = cartCount,
                                onOpenBirthDetails = { navController.navigate(Routes.BIRTH_DETAILS) },
                                onOpenVedicChart = { navController.navigate(Routes.VEDIC_CHART) },
                                onOpenNumerology = { navController.navigate(Routes.NUMEROLOGY) },
                                onOpenDnaVastu = { navController.navigate(Routes.DNA_VASTU) },
                                onOpenCareer = { navController.navigate(Routes.CAREER) },
                                onOpenProblemSolution = { navController.navigate(Routes.PROBLEM_SOLUTION) },
                                onOpenDailyHoroscope = { navController.navigate(Routes.DAILY_HOROSCOPE) },
                                onOpenProductDetail = { code -> navController.navigate("product_detail/$code") },
                                onOpenCart = { navController.navigate(Routes.CART) },
                                onDownloadPdf = downloadFullPdfAction
                            )
                        }

                        composable(Routes.REPORTS_HISTORY) {
                            ReportsAndHistoryScreen(
                                currentReport = fullReport,
                                savedReportsState = savedReportsState,
                                ordersState = ordersState,
                                bookingsState = bookingsState,
                                cartCount = cartCount,
                                onOpenCart = { navController.navigate(Routes.CART) },
                                onOpenVedicChart = { navController.navigate(Routes.VEDIC_CHART) },
                                onOpenNumerology = { navController.navigate(Routes.NUMEROLOGY) },
                                onOpenDnaVastu = { navController.navigate(Routes.DNA_VASTU) },
                                onOpenCareer = { navController.navigate(Routes.CAREER) },
                                onDownloadFullPdf = downloadFullPdfAction,
                                onDownloadInvoicePdf = { order ->
                                    PdfReportGenerator.generateInvoicePdf(context, order)
                                        .onSuccess { PdfReportGenerator.sharePdf(context, it, "Share Invoice PDF") }
                                        .onFailure { viewModel.showFeedback("Invoice PDF export failed") }
                                }
                            )
                        }

                        composable(Routes.PRODUCTS) {
                            RecommendedProductsScreen(
                                products = products,
                                report = fullReport,
                                cartCount = cartCount,
                                onOpenProductDetail = { code -> navController.navigate("product_detail/$code") },
                                onAddToCart = { viewModel.addToCart(it) },
                                onBuyNow = {
                                    viewModel.buyNow(it)
                                    navController.navigate(Routes.PAYMENT)
                                },
                                onOpenCart = { navController.navigate(Routes.CART) }
                            )
                        }

                        composable(Routes.SERVICES) {
                            OurServicesScreen(
                                services = services,
                                cartCount = cartCount,
                                onBookService = { code -> navController.navigate("service_booking/$code") },
                                onOpenCart = { navController.navigate(Routes.CART) }
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileAndSupportScreen(
                                profile = currentProfile,
                                userEmail = currentUserEmail,
                                userRashiName = fullReport?.vedic?.moonRashi?.sanskritName,
                                isAdmin = viewModel.isAdmin,
                                selectedLanguage = language,
                                ticketsState = supportTicketsState,
                                isBusy = isBusy,
                                onLanguageSelected = { viewModel.updateLanguage(it) },
                                onEditBirthDetails = { navController.navigate(Routes.BIRTH_DETAILS) },
                                onOpenAdminDashboard = { navController.navigate(Routes.ADMIN) },
                                onSubmitTicket = { s, m, done -> viewModel.submitSupportTicket(s, m, done) },
                                onDeleteCloudData = { viewModel.deleteAccountData(onDeleted = onSignOut) },
                                onSignOut = onSignOut
                            )
                        }

                        composable(Routes.BIRTH_DETAILS) {
                            BirthDetailsScreen(
                                existingProfile = currentProfile,
                                defaultName = currentUserDisplayName,
                                isBusy = isBusy,
                                canNavigateBack = true,
                                onBack = { navController.popBackStack() },
                                onSubmit = { name, mob, verified, dob, time, city, consent ->
                                    viewModel.saveBirthDetailsAndGenerateReport(name, mob, verified, dob, time, city, consent) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }

                        composable(Routes.VEDIC_CHART) {
                            fullReport?.let { rep ->
                                VedicBirthChartScreen(
                                    report = rep,
                                    onBack = { navController.popBackStack() },
                                    onDownloadPdf = downloadFullPdfAction
                                )
                            }
                        }

                        composable(Routes.NUMEROLOGY) {
                            fullReport?.let { rep ->
                                NumerologyChartScreen(report = rep, onBack = { navController.popBackStack() })
                            }
                        }

                        composable(Routes.DNA_VASTU) {
                            fullReport?.let { rep ->
                                DnaVastuScreen(
                                    report = rep,
                                    onBack = { navController.popBackStack() },
                                    onOpenProblemSolution = { navController.navigate(Routes.PROBLEM_SOLUTION) }
                                )
                            }
                        }

                        composable(Routes.CAREER) {
                            fullReport?.let { rep ->
                                CareerGuidanceScreen(
                                    report = rep,
                                    onBack = { navController.popBackStack() },
                                    onExploreServices = { navController.navigate(Routes.SERVICES) }
                                )
                            }
                        }

                        composable(Routes.PROBLEM_SOLUTION) {
                            fullReport?.let { rep ->
                                ProblemSolutionReportScreen(
                                    report = rep,
                                    products = products,
                                    onBack = { navController.popBackStack() },
                                    onOpenProductDetail = { code -> navController.navigate("product_detail/$code") }
                                )
                            }
                        }

                        composable(Routes.DAILY_HOROSCOPE) {
                            DailyHoroscopeScreen(
                                userMoonRashi = fullReport?.vedic?.moonRashi,
                                onBack = { navController.popBackStack() },
                                onExploreProducts = { navController.navigate(Routes.PRODUCTS) },
                                onExploreServices = { navController.navigate(Routes.SERVICES) }
                            )
                        }

                        composable(
                            route = Routes.PRODUCT_DETAIL,
                            arguments = listOf(navArgument("code") { type = NavType.StringType })
                        ) { entry ->
                            val code = entry.arguments?.getString("code").orEmpty()
                            val product = products.firstOrNull { it.code.equals(code, ignoreCase = true) }
                                ?: CatalogDefaults.defaultProducts.first()
                            val reason = fullReport?.recommendedProducts
                                ?.firstOrNull { it.productCode.equals(product.code, ignoreCase = true) }
                                ?.personalizedReason
                            ProductDetailsScreen(
                                product = product,
                                personalizedReason = reason,
                                cartCount = cartCount,
                                onBack = { navController.popBackStack() },
                                onAddToCart = { viewModel.addToCart(product) },
                                onBuyNow = {
                                    viewModel.buyNow(product)
                                    navController.navigate(Routes.PAYMENT)
                                },
                                onOpenCart = { navController.navigate(Routes.CART) }
                            )
                        }

                        composable(
                            route = Routes.SERVICE_BOOKING,
                            arguments = listOf(navArgument("code") { type = NavType.StringType })
                        ) { entry ->
                            val code = entry.arguments?.getString("code").orEmpty()
                            val service = services.firstOrNull { it.code.equals(code, ignoreCase = true) }
                                ?: CatalogDefaults.defaultServices.first()
                            ServiceBookingScreen(
                                service = service,
                                isBusy = isBusy,
                                onBack = { navController.popBackStack() },
                                onConfirmBooking = { date, slot, notes, payMethod ->
                                    viewModel.bookConsultancyService(service, date, slot, notes, payMethod) {
                                        navController.navigate("confirmation/booking") {
                                            popUpTo(Routes.SERVICES)
                                        }
                                    }
                                }
                            )
                        }

                        composable(Routes.CART) {
                            ShoppingCartScreen(
                                cartItems = cartItems,
                                subtotalInr = viewModel.cartSubtotalInr(),
                                gstInr = viewModel.cartGstInr(),
                                totalInr = viewModel.cartTotalInr(),
                                onBack = { navController.popBackStack() },
                                onUpdateQty = { code, delta -> viewModel.updateCartQuantity(code, delta) },
                                onProceedToPayment = { navController.navigate(Routes.PAYMENT) },
                                onBrowseProducts = { navController.navigate(Routes.PRODUCTS) }
                            )
                        }

                        composable(Routes.PAYMENT) {
                            PaymentCheckoutScreen(
                                cartItems = cartItems,
                                subtotalInr = viewModel.cartSubtotalInr(),
                                gstInr = viewModel.cartGstInr(),
                                totalInr = viewModel.cartTotalInr(),
                                isBusy = isBusy,
                                onBack = { navController.popBackStack() },
                                onCompletePayment = { address, payMethod ->
                                    viewModel.placeOrder(address, payMethod) {
                                        navController.navigate("confirmation/order") {
                                            popUpTo(Routes.PRODUCTS)
                                        }
                                    }
                                }
                            )
                        }

                        composable(
                            route = Routes.CONFIRMATION,
                            arguments = listOf(navArgument("mode") { type = NavType.StringType })
                        ) { entry ->
                            val isBookingMode = entry.arguments?.getString("mode") == "booking"
                            ConfirmationInvoiceScreen(
                                order = lastOrder,
                                booking = lastBooking,
                                isBookingMode = isBookingMode,
                                onDownloadInvoicePdf = { ord ->
                                    PdfReportGenerator.generateInvoicePdf(context, ord)
                                        .onSuccess { PdfReportGenerator.sharePdf(context, it, "Share Invoice PDF") }
                                        .onFailure { viewModel.showFeedback("Invoice PDF export failed") }
                                },
                                onBackToDashboard = {
                                    navController.navigate(Routes.DASHBOARD) {
                                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.ADMIN) {
                            AdminDashboardScreen(
                                customersState = adminCustomers,
                                products = products,
                                services = services,
                                guidanceConfig = guidanceConfig,
                                onLoadCustomers = { viewModel.loadAdminCustomers() },
                                onUpdateProductPrice = { prod, price -> viewModel.adminSaveProductPrice(prod, price) },
                                onUpdateServicePrice = { svc, price -> viewModel.adminSaveServicePrice(svc, price) },
                                onUpdateGuidanceConfig = { ay, num, strict, banner ->
                                    viewModel.adminUpdateGuidanceConfig(ay, num, strict, banner)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
