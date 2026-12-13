package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.engine.FullYogVaaibhavReport
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.model.CatalogProduct
import com.example.model.CatalogService
import com.example.model.GuidanceConfig
import com.example.model.ProductOrder
import com.example.model.SavedReport
import com.example.model.ServiceBooking
import com.example.model.SupportTicket
import com.example.model.UserProfile
import com.example.ui.components.GoldSectionHeader
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.MethodologyDisclosureCard
import com.example.ui.components.RoyalBannerCard
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.StatusPill
import com.example.ui.components.YogTopBar
import com.example.ui.components.formatInr
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.TempleGold
import com.example.viewmodel.UiState

/** Screen 19: My Reports & History */
@Composable
fun ReportsAndHistoryScreen(
    currentReport: FullYogVaaibhavReport?,
    savedReportsState: UiState<List<SavedReport>>,
    ordersState: UiState<List<ProductOrder>>,
    bookingsState: UiState<List<ServiceBooking>>,
    cartCount: Int,
    onOpenCart: () -> Unit,
    onOpenVedicChart: () -> Unit,
    onOpenNumerology: () -> Unit,
    onOpenDnaVastu: () -> Unit,
    onOpenCareer: () -> Unit,
    onDownloadFullPdf: () -> Unit,
    onDownloadInvoicePdf: (ProductOrder) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Reports", "Orders", "Bookings")

    Column(modifier = Modifier.fillMaxSize()) {
        YogTopBar(
            title = strings.myReportsHistory,
            subtitle = "Saved Charts, Invoices & Appointments",
            cartCount = cartCount,
            onCartClick = onOpenCart
        )

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (currentReport != null) {
                        item {
                            RoyalBannerCard {
                                Text("Active Personalized Report", style = MaterialTheme.typography.titleLarge, color = LuminousGold)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "${currentReport.fullName} · ${currentReport.vedic.lagnaRashi.sanskritName} Lagna · Birth ${currentReport.numerology.birthNumber} / Destiny ${currentReport.numerology.destinyNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE0D7F0)
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(onClick = onOpenVedicChart, modifier = Modifier.weight(1f)) { Text("Kundli", color = Color.White) }
                                    OutlinedButton(onClick = onOpenNumerology, modifier = Modifier.weight(1f)) { Text("Lo Shu", color = Color.White) }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(onClick = onOpenDnaVastu, modifier = Modifier.weight(1f)) { Text("DNA Vastu", color = Color.White) }
                                    OutlinedButton(onClick = onOpenCareer, modifier = Modifier.weight(1f)) { Text("Career", color = Color.White) }
                                }
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = onDownloadFullPdf,
                                    colors = ButtonDefaults.buttonColors(containerColor = LuminousGold, contentColor = Color(0xFF1A1300)),
                                    modifier = Modifier.fillMaxWidth().testTag("history_download_pdf")
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.downloadPdf, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    val reports = (savedReportsState as? UiState.Success)?.data.orEmpty()
                    if (reports.isEmpty()) {
                        item {
                            SanctuaryCard {
                                Text("No Saved Snapshots Yet", style = MaterialTheme.typography.titleMedium)
                                Text("Generating or updating your birth details automatically archives report snapshots here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        items(reports, key = { it.id }) { rep ->
                            SanctuaryCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(rep.fullName, style = MaterialTheme.typography.titleMedium)
                                    StatusPill(rep.careerPrimaryPath)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("${rep.birthDate} · ${rep.birthTime} · ${rep.birthCity}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(6.dp))
                                Text("Lagna: ${rep.lagnaSign} · Rashi: ${rep.rashiSign} · Nakshatra: ${rep.nakshatra}", style = MaterialTheme.typography.bodySmall)
                                Text("Birth ${rep.birthNumber} · Destiny ${rep.destinyNumber} · Name ${rep.nameNumber}", style = MaterialTheme.typography.labelMedium, color = TempleGold)
                            }
                        }
                    }
                }

                1 -> {
                    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
                    if (orders.isEmpty()) {
                        item {
                            SanctuaryCard {
                                Text("No Product Orders Yet", style = MaterialTheme.typography.titleMedium)
                                Text("Your YogVaaibhav remedy orders and GST invoices will appear here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        items(orders, key = { it.id }) { ord ->
                            SanctuaryCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ord.invoiceNumber, style = MaterialTheme.typography.titleMedium)
                                    StatusPill(ord.status)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(ord.itemsSummary, style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(6.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Paid ${formatInr(ord.totalInr)} (${ord.paymentMethod})", style = MaterialTheme.typography.titleSmall, color = TempleGold, fontWeight = FontWeight.Bold)
                                    OutlinedButton(onClick = { onDownloadInvoicePdf(ord) }) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Invoice PDF")
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
                    if (bookings.isEmpty()) {
                        item {
                            SanctuaryCard {
                                Text("No Consultancy Bookings Yet", style = MaterialTheme.typography.titleMedium)
                                Text("Book DNA Vastu, Scientific Logo, or Business Growth Vaastu consultations from the Services tab.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        items(bookings, key = { it.id }) { b ->
                            SanctuaryCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(b.serviceTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    StatusPill(b.status)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("${b.appointmentDate} · ${b.appointmentSlot}", style = MaterialTheme.typography.labelMedium, color = TempleGold)
                                Text("Booking Ref: ${b.bookingCode} · Paid ${formatInr(b.amountInr)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val WHATSAPP_PREFS_NAME = "yogvaaibhav_support_prefs"
private const val KEY_WHATSAPP_NUMBER = "official_whatsapp_number"
private val WhatsAppGreen = Color(0xFF128C7E)

/** Screen 20: My Profile & Customer Support (Last Page) */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileAndSupportScreen(
    profile: UserProfile?,
    userEmail: String,
    userRashiName: String? = null,
    isAdmin: Boolean,
    selectedLanguage: AppLanguage,
    ticketsState: UiState<List<SupportTicket>>,
    isBusy: Boolean,
    onLanguageSelected: (AppLanguage) -> Unit,
    onEditBirthDetails: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSubmitTicket: (String, String, () -> Unit) -> Unit,
    onDeleteCloudData: () -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val supportPrefs = remember(context) {
        context.getSharedPreferences(WHATSAPP_PREFS_NAME, Context.MODE_PRIVATE)
    }
    var officialWhatsAppNumber by remember {
        mutableStateOf(supportPrefs.getString(KEY_WHATSAPP_NUMBER, "").orEmpty())
    }
    var showWhatsAppConfigDialog by remember { mutableStateOf(false) }
    var whatsappTopic by remember { mutableStateOf("Consultancy") }
    var whatsappMessage by remember(profile?.fullName, userRashiName, whatsappTopic) {
        val namePart = profile?.fullName?.takeIf { it.isNotBlank() }?.let { "My name is $it. " }.orEmpty()
        val rashiPart = userRashiName?.takeIf { it.isNotBlank() }?.let { "(Rashi: $it) " }.orEmpty()
        mutableStateOf("Namaste YogVaaibhav! ${namePart}${rashiPart}I would like guidance regarding $whatsappTopic.")
    }

    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        YogTopBar(title = strings.myProfileSupport, subtitle = userEmail)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SanctuaryCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile?.fullName?.ifBlank { "Registered Seeker" } ?: "Registered Seeker", style = MaterialTheme.typography.headlineSmall)
                            Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (!profile?.mobileNumber.isNullOrBlank()) {
                                Text(profile?.mobileNumber.orEmpty(), style = MaterialTheme.typography.labelSmall, color = TempleGold)
                            }
                        }
                        OutlinedButton(onClick = onEditBirthDetails, modifier = Modifier.testTag("profile_edit_birth_button")) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Birth")
                        }
                    }
                    if (profile != null && profile.hasCompleteBirthDetails()) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "DOB: ${profile.birthDate} · ${profile.birthTime}\nCity: ${profile.birthCity} (${profile.birthTimezoneId})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (isAdmin) {
                item {
                    Button(
                        onClick = onOpenAdminDashboard,
                        colors = ButtonDefaults.buttonColors(containerColor = TempleGold, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("open_admin_dashboard_button")
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Open ${strings.adminDashboard}", fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                SanctuaryCard {
                    Text(strings.chooseLanguage, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    LanguageSelectorRow(selected = selectedLanguage, onSelect = onLanguageSelected)
                }
            }

            item {
                SanctuaryCard(borderColor = WhatsAppGreen.copy(alpha = 0.55f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Chat, contentDescription = null, tint = WhatsAppGreen)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.whatsappChatTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (isAdmin) {
                            TextButton(
                                onClick = { showWhatsAppConfigDialog = true },
                                modifier = Modifier.testTag("admin_set_whatsapp_number_button")
                            ) {
                                Text(if (officialWhatsAppNumber.isBlank()) "Set Number" else "Edit Number")
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.whatsappChatSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (officialWhatsAppNumber.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Official WhatsApp: +$officialWhatsAppNumber",
                            style = MaterialTheme.typography.labelSmall,
                            color = WhatsAppGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Consultancy", "DNA Vastu", "Products", "Daily Horoscope").forEach { topic ->
                            FilterChip(
                                selected = whatsappTopic == topic,
                                onClick = { whatsappTopic = topic },
                                label = { Text(topic, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = whatsappMessage,
                        onValueChange = { whatsappMessage = it.take(400) },
                        label = { Text("WhatsApp Message") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("whatsapp_message_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val cleanDigits = officialWhatsAppNumber.filter { it.isDigit() }
                            val encodedText = Uri.encode(whatsappMessage.trim())
                            val targetUrl = if (cleanDigits.length >= 10) {
                                "https://wa.me/$cleanDigits?text=$encodedText"
                            } else {
                                "https://api.whatsapp.com/send?text=$encodedText"
                            }
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                            runCatching {
                                context.startActivity(intent)
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    "Unable to open WhatsApp on this device. Please install WhatsApp or use the Support Desk below.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("whatsapp_direct_chat_button")
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.chatOnWhatsapp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                SanctuaryCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SupportAgent, contentDescription = null, tint = TempleGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Customer Support Desk", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it.take(120) },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it.take(800) },
                        label = { Text("How can YogVaaibhav support you?") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("support_message_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onSubmitTicket(subject, message) {
                                subject = ""
                                message = ""
                            }
                        },
                        enabled = !isBusy && subject.trim().length >= 2 && message.trim().length >= 4,
                        modifier = Modifier.fillMaxWidth().testTag("support_submit_button")
                    ) {
                        Text("Submit Support Request")
                    }

                    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()
                    if (tickets.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(8.dp))
                        Text("Recent Inquiries", style = MaterialTheme.typography.labelMedium, color = TempleGold)
                        tickets.take(3).forEach { t ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(t.subject, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                StatusPill(t.status)
                            }
                        }
                    }
                }
            }

            item {
                SanctuaryCard {
                    Text("Privacy, Compliance & Account Control", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = { showPrivacyDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Privacy Policy, Terms & DPDP Compliance")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().testTag("delete_cloud_data_button")
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.deleteDataLabel)
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.signOutLabel)
                    }
                }
            }

            item { MethodologyDisclosureCard() }
        }
    }

    if (showWhatsAppConfigDialog) {
        var numberDraft by remember(officialWhatsAppNumber) {
            mutableStateOf(officialWhatsAppNumber.ifBlank { "91" })
        }
        AlertDialog(
            onDismissRequest = { showWhatsAppConfigDialog = false },
            title = { Text("Official YogVaaibhav WhatsApp") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter your WhatsApp Business number with country code (e.g., 919876543210) so customers connect directly to your chat.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = numberDraft,
                        onValueChange = { numberDraft = it.filter { ch -> ch.isDigit() }.take(15) },
                        label = { Text("Country Code + Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("whatsapp_number_config_input")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        officialWhatsAppNumber = numberDraft
                        supportPrefs.edit().putString(KEY_WHATSAPP_NUMBER, numberDraft).apply()
                        showWhatsAppConfigDialog = false
                        Toast.makeText(context, "WhatsApp support number updated", Toast.LENGTH_SHORT).show()
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showWhatsAppConfigDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy & Guidance Terms") },
            text = {
                Text(
                    "YogVaaibhav encrypts customer birth data in transit and at rest in accordance with applicable Indian data-protection standards (DPDP Act). You may edit or permanently delete your cloud profile, reports, orders and appointments at any time.\n\n" +
                        "Important Methodology Notice: Vedic Astrology, Numerology and DNA Vastu interpretations are presented as YogVaaibhav's structured traditional guidance methodologies and do not claim scientifically proven genetic, medical or legal outcomes."
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") } }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete All Cloud Data?") },
            text = {
                Text("This permanently deletes your YogVaaibhav birth profile, saved reports, orders, bookings, and support tickets from Firestore and signs you out.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteCloudData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } }
        )
    }
}

/** Admin Dashboard (Section 7 of YogVaaibhav Specification) */
@Composable
fun AdminDashboardScreen(
    customersState: UiState<List<UserProfile>>,
    products: List<CatalogProduct>,
    services: List<CatalogService>,
    guidanceConfig: GuidanceConfig,
    onLoadCustomers: () -> Unit,
    onUpdateProductPrice: (CatalogProduct, Long) -> Unit,
    onUpdateServicePrice: (CatalogService, Long) -> Unit,
    onUpdateGuidanceConfig: (ayanamsa: String, numerology: String, strictMode: Boolean, banner: String) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Rules", "Products", "Services")

    LaunchedEffect(Unit) { onLoadCustomers() }

    Scaffold(
        topBar = {
            YogTopBar(title = "YogVaaibhav Admin", subtitle = "Consultancy Control Center", onBack = onBack)
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { i, title ->
                    Tab(selected = selectedTab == i, onClick = { selectedTab = i }, text = { Text(title) })
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        val customers = (customersState as? UiState.Success)?.data.orEmpty()
                        item {
                            RoyalBannerCard {
                                Text("Business Analytics Overview", style = MaterialTheme.typography.titleLarge, color = LuminousGold)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    "Registered Customers: ${customers.size}  ·  Active Products: ${products.size}  ·  Active Services: ${services.size}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                                Text(
                                    "Ayanamsa: ${guidanceConfig.ayanamsaSystem}  ·  Numerology: ${guidanceConfig.numerologySystem}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFDCD4EC)
                                )
                            }
                        }
                        item { GoldSectionHeader("Registered Customers & Birth Details") }
                        if (customers.isEmpty()) {
                            item {
                                SanctuaryCard {
                                    Text("No customer profiles found yet.", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        } else {
                            items(customers, key = { it.id.ifBlank { it.userId } }) { c ->
                                SanctuaryCard {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(c.fullName, style = MaterialTheme.typography.titleMedium)
                                        StatusPill(c.languageCode.uppercase())
                                    }
                                    Text(c.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("DOB: ${c.birthDate} ${c.birthTime} · ${c.birthCity}", style = MaterialTheme.typography.labelSmall, color = TempleGold)
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            var ayanamsa by remember(guidanceConfig) { mutableStateOf(guidanceConfig.ayanamsaSystem) }
                            var numerology by remember(guidanceConfig) { mutableStateOf(guidanceConfig.numerologySystem) }
                            var strictMode by remember(guidanceConfig) { mutableStateOf(guidanceConfig.dnaVastuStrictMode) }
                            var banner by remember(guidanceConfig) { mutableStateOf(guidanceConfig.announcementBanner) }

                            SanctuaryCard {
                                Text("Astrology, Numerology & DNA Vastu Rules", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(12.dp))
                                Text("Ayanamsa Calculation Standard", style = MaterialTheme.typography.labelMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("LAHIRI", "KP", "RAMAN").forEach { opt ->
                                        FilterChip(selected = ayanamsa == opt, onClick = { ayanamsa = opt }, label = { Text(opt) })
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("Numerology Calculation System", style = MaterialTheme.typography.labelMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("CHALDEAN", "PYTHAGOREAN").forEach { opt ->
                                        FilterChip(selected = numerology == opt, onClick = { numerology = opt }, label = { Text(opt) })
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("DNA Vastu Strict Zone Mode", style = MaterialTheme.typography.bodyMedium)
                                    Switch(checked = strictMode, onCheckedChange = { strictMode = it })
                                }
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = banner,
                                    onValueChange = { banner = it.take(280) },
                                    label = { Text("Customer Broadcast Announcement Banner") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = { onUpdateGuidanceConfig(ayanamsa, numerology, strictMode, banner) },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_save_rules_button")
                                ) {
                                    Text("Save Rules & Broadcast")
                                }
                            }
                        }
                    }

                    2 -> {
                        items(products, key = { it.code }) { prod ->
                            var priceInput by remember(prod.priceInr) { mutableStateOf(prod.priceInr.toString()) }
                            SanctuaryCard {
                                Text(prod.name, style = MaterialTheme.typography.titleMedium)
                                Text(prod.recommendationCategory, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = priceInput,
                                        onValueChange = { priceInput = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Price (INR ₹)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(onClick = {
                                        priceInput.toLongOrNull()?.takeIf { it > 0 }?.let { onUpdateProductPrice(prod, it) }
                                    }) {
                                        Text("Update")
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        items(services, key = { it.code }) { svc ->
                            var priceInput by remember(svc.priceInr) { mutableStateOf(svc.priceInr.toString()) }
                            SanctuaryCard {
                                Text(svc.title, style = MaterialTheme.typography.titleMedium)
                                Text("${svc.durationMinutes} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = priceInput,
                                        onValueChange = { priceInput = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Fee (INR ₹)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(onClick = {
                                        priceInput.toLongOrNull()?.takeIf { it > 0 }?.let { onUpdateServicePrice(svc, it) }
                                    }) {
                                        Text("Update")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
