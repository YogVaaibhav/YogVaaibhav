package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.engine.FullYogVaaibhavReport
import com.example.localization.LocalAppStrings
import com.example.model.CartItem
import com.example.model.CatalogDefaults
import com.example.model.CatalogProduct
import com.example.model.CatalogService
import com.example.model.ProductOrder
import com.example.model.ServiceBooking
import com.example.ui.components.GoldSectionHeader
import com.example.ui.components.MethodologyDisclosureCard
import com.example.ui.components.RoyalBannerCard
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.StatusPill
import com.example.ui.components.YogTopBar
import com.example.ui.components.formatInr
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.TempleGold
import com.example.ui.theme.VastuEmerald
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Screen 12: Recommended Products & Catalogue */
@Composable
fun RecommendedProductsScreen(
    products: List<CatalogProduct>,
    report: FullYogVaaibhavReport?,
    cartCount: Int,
    onOpenProductDetail: (String) -> Unit,
    onAddToCart: (CatalogProduct) -> Unit,
    onBuyNow: (CatalogProduct) -> Unit,
    onOpenCart: () -> Unit
) {
    val strings = LocalAppStrings.current
    val recMap = remember(report) {
        report?.recommendedProducts?.associateBy { it.productCode.uppercase() }.orEmpty()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        YogTopBar(
            title = strings.recommendedProducts,
            subtitle = "Curated Remedies in INR (₹)",
            cartCount = cartCount,
            onCartClick = onOpenCart
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(products, key = { it.code }) { product ->
                val rec = recMap[product.code.uppercase()]
                SanctuaryCard(
                    modifier = Modifier.testTag("product_card_${product.code.lowercase()}"),
                    onClick = { onOpenProductDetail(product.code) }
                ) {
                    Image(
                        painter = painterResource(CatalogDefaults.productDrawableFor(product.code)),
                        contentDescription = product.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = rec?.priorityLabel ?: product.recommendationCategory)
                        Text(
                            text = formatInr(product.priceInr),
                            style = MaterialTheme.typography.titleLarge,
                            color = TempleGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(product.name, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = rec?.personalizedReason ?: product.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onAddToCart(product) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_cart_${product.code.lowercase()}")
                        ) {
                            Text(strings.addToCart)
                        }
                        Button(
                            onClick = { onBuyNow(product) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("buy_now_${product.code.lowercase()}")
                        ) {
                            Text(strings.buyNow)
                        }
                    }
                }
            }
            item { MethodologyDisclosureCard() }
        }
    }
}

/** Screen 13: Product Details */
@Composable
fun ProductDetailsScreen(
    product: CatalogProduct,
    personalizedReason: String?,
    cartCount: Int,
    onBack: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit,
    onOpenCart: () -> Unit
) {
    val strings = LocalAppStrings.current

    Scaffold(
        topBar = {
            YogTopBar(
                title = product.name,
                subtitle = strings.productDetails,
                onBack = onBack,
                cartCount = cartCount,
                onCartClick = onOpenCart
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Image(
                        painter = painterResource(CatalogDefaults.productDrawableFor(product.code)),
                        contentDescription = product.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            item {
                SanctuaryCard {
                    StatusPill(text = product.recommendationCategory)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(product.name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                        Text(
                            text = formatInr(product.priceInr),
                            style = MaterialTheme.typography.headlineSmall,
                            color = TempleGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!personalizedReason.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Why Recommended For You: $personalizedReason",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Description", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(product.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Text("Intended Purpose", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(product.intendedPurpose, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Text("Usage Instructions", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(product.usageInstructions, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onAddToCart,
                        modifier = Modifier.weight(1f).height(52.dp).testTag("detail_add_cart")
                    ) {
                        Text(strings.addToCart)
                    }
                    Button(
                        onClick = onBuyNow,
                        modifier = Modifier.weight(1f).height(52.dp).testTag("detail_buy_now")
                    ) {
                        Text(strings.buyNow)
                    }
                }
            }

            item { MethodologyDisclosureCard() }
        }
    }
}

/** Screen 14: Our Services */
@Composable
fun OurServicesScreen(
    services: List<CatalogService>,
    cartCount: Int,
    onBookService: (String) -> Unit,
    onOpenCart: () -> Unit
) {
    val strings = LocalAppStrings.current

    Column(modifier = Modifier.fillMaxSize()) {
        YogTopBar(
            title = strings.ourServices,
            subtitle = "1-on-1 Professional Consultancy",
            cartCount = cartCount,
            onCartClick = onOpenCart
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                RoyalBannerCard {
                    Text("Personal & Business Consultancy", style = MaterialTheme.typography.headlineSmall, color = LuminousGold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Book structured video or in-person consultations with YogVaaibhav specialists for DNA Vastu, Scientific Business Logo design, Workplace Negativity Clearance, and Business Growth Vaastu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDCD4EC)
                    )
                }
            }

            items(services, key = { it.code }) { service ->
                SanctuaryCard(modifier = Modifier.testTag("service_card_${service.code.lowercase()}")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(service.title, style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = TempleGold)
                                Spacer(Modifier.width(4.dp))
                                Text("${service.durationMinutes} min session", style = MaterialTheme.typography.labelSmall, color = TempleGold)
                            }
                        }
                        Text(
                            text = formatInr(service.priceInr),
                            style = MaterialTheme.typography.titleLarge,
                            color = TempleGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(service.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = service.deliverables,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onBookService(service.code) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("book_service_${service.code.lowercase()}")
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.bookAppointment)
                    }
                }
            }
            item { MethodologyDisclosureCard() }
        }
    }
}

/** Screen 15: Service Booking */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServiceBookingScreen(
    service: CatalogService,
    isBusy: Boolean,
    onBack: () -> Unit,
    onConfirmBooking: (date: String, slot: String, notes: String, paymentMethod: String) -> Unit
) {
    val strings = LocalAppStrings.current
    val upcomingDates = remember {
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy", Locale.ENGLISH)
        (1..6).map { offset ->
            Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }.let { sdf.format(it.time) }
        }
    }

    var selectedDate by remember { mutableStateOf(upcomingDates.first()) }
    var selectedSlot by remember { mutableStateOf(CatalogDefaults.availableAppointmentSlots.first()) }
    var notes by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("UPI") }

    Scaffold(
        topBar = {
            YogTopBar(title = strings.serviceBooking, subtitle = service.title, onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SanctuaryCard {
                    Text(service.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(4.dp))
                    Text("${service.durationMinutes} min · ${formatInr(service.priceInr)}", style = MaterialTheme.typography.titleMedium, color = TempleGold, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(service.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item {
                SanctuaryCard {
                    Text("Select Available Date", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        upcomingDates.forEach { d ->
                            FilterChip(
                                selected = selectedDate == d,
                                onClick = { selectedDate = d },
                                label = { Text(d, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Select Time Slot (IST)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CatalogDefaults.availableAppointmentSlots.forEach { slot ->
                            FilterChip(
                                selected = selectedSlot == slot,
                                onClick = { selectedSlot = slot },
                                label = { Text(slot, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }
            }

            item {
                SanctuaryCard {
                    Text("Consultation Notes (Optional)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it.take(450) },
                        label = { Text("Share business/home goals or specific questions") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("booking_notes_input")
                    )
                    Spacer(Modifier.height(14.dp))
                    Text("Payment Method (INR)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    PaymentMethodSelector(
                        selected = paymentMethod,
                        amountInr = service.priceInr,
                        onSelect = { paymentMethod = it }
                    )
                }
            }

            item {
                Button(
                    onClick = { onConfirmBooking(selectedDate, selectedSlot, notes, paymentMethod) },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("confirm_booking_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    } else {
                        Text("${strings.payNow} · ${formatInr(service.priceInr)}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

/** Screen 16: Shopping Cart */
@Composable
fun ShoppingCartScreen(
    cartItems: List<CartItem>,
    subtotalInr: Long,
    gstInr: Long,
    totalInr: Long,
    onBack: () -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onProceedToPayment: () -> Unit,
    onBrowseProducts: () -> Unit
) {
    val strings = LocalAppStrings.current

    Scaffold(
        topBar = {
            YogTopBar(title = strings.shoppingCart, subtitle = "${cartItems.sumOf { it.quantity }} item(s)", onBack = onBack)
        }
    ) { padding ->
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                SanctuaryCard {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = TempleGold, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Your Cart Is Empty", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text("Explore personalized YogVaaibhav Vastu & spiritual remedies.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = onBrowseProducts, modifier = Modifier.fillMaxWidth()) {
                        Text(strings.recommendedProducts)
                    }
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(cartItems, key = { it.product.code }) { item ->
                SanctuaryCard {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(CatalogDefaults.productDrawableFor(item.product.code)),
                            contentDescription = item.product.name,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.product.name, style = MaterialTheme.typography.titleMedium)
                            Text(formatInr(item.product.priceInr), style = MaterialTheme.typography.labelLarge, color = TempleGold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onUpdateQty(item.product.code, -1) }) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease quantity")
                            }
                            Text(item.quantity.toString(), style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { onUpdateQty(item.product.code, 1) }) {
                                Icon(Icons.Default.Add, contentDescription = "Increase quantity")
                            }
                        }
                    }
                }
            }

            item {
                SanctuaryCard {
                    Text("Order Price Summary (INR)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    SummaryRow("Subtotal", formatInr(subtotalInr))
                    SummaryRow("GST (18%)", formatInr(gstInr))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SummaryRow("Grand Total", formatInr(totalInr), bold = true)
                }
            }

            item {
                Button(
                    onClick = onProceedToPayment,
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("cart_proceed_payment_button")
                ) {
                    Text("Proceed to Payment · ${formatInr(totalInr)}")
                }
            }
        }
    }
}

/** Screen 17: Payment Checkout */
@Composable
fun PaymentCheckoutScreen(
    cartItems: List<CartItem>,
    subtotalInr: Long,
    gstInr: Long,
    totalInr: Long,
    isBusy: Boolean,
    onBack: () -> Unit,
    onCompletePayment: (shippingAddress: String, paymentMethod: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var shippingAddress by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("UPI") }

    Scaffold(
        topBar = {
            YogTopBar(title = strings.paymentCheckout, subtitle = "INR Checkout", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SanctuaryCard {
                    Text("Delivery Address", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = shippingAddress,
                        onValueChange = { shippingAddress = it.take(280) },
                        label = { Text("Full Street Address, City, State & PIN Code") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
                    )
                }
            }

            item {
                SanctuaryCard {
                    Text("Select Indian Payment Mode", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    PaymentMethodSelector(
                        selected = paymentMethod,
                        amountInr = totalInr,
                        onSelect = { paymentMethod = it }
                    )
                }
            }

            item {
                SanctuaryCard {
                    Text("Order Summary (${cartItems.sumOf { it.quantity }} item(s))", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    cartItems.forEach { ci ->
                        SummaryRow("${ci.product.name} ×${ci.quantity}", formatInr(ci.product.priceInr * ci.quantity))
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SummaryRow("Subtotal", formatInr(subtotalInr))
                    SummaryRow("GST (18%)", formatInr(gstInr))
                    SummaryRow("Total Payable", formatInr(totalInr), bold = true)
                }
            }

            item {
                Button(
                    onClick = { onCompletePayment(shippingAddress, paymentMethod) },
                    enabled = !isBusy && shippingAddress.trim().length >= 6 && cartItems.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("complete_payment_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    } else {
                        Text("${strings.payNow} · ${formatInr(totalInr)}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

/** Screen 18: Invoice & Order / Booking Confirmation */
@Composable
fun ConfirmationInvoiceScreen(
    order: ProductOrder?,
    booking: ServiceBooking?,
    isBookingMode: Boolean,
    onDownloadInvoicePdf: (ProductOrder) -> Unit,
    onBackToDashboard: () -> Unit
) {
    val strings = LocalAppStrings.current

    Scaffold(
        topBar = {
            YogTopBar(title = strings.invoiceConfirmation, subtitle = "Confirmed")
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                RoyalBannerCard {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LuminousGold, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isBookingMode) "Appointment Confirmed" else "Order Confirmed & Invoice Issued",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isBookingMode) "Booking Ref: ${booking?.bookingCode.orEmpty()}" else "Invoice No: ${order?.invoiceNumber.orEmpty()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = LuminousGold
                    )
                }
            }

            if (isBookingMode && booking != null) {
                item {
                    SanctuaryCard {
                        GoldSectionHeader("Consultancy Appointment Details")
                        Spacer(Modifier.height(12.dp))
                        SummaryRow("Service", booking.serviceTitle)
                        SummaryRow("Date", booking.appointmentDate)
                        SummaryRow("Time Slot", booking.appointmentSlot)
                        SummaryRow("Payment Ref", "${booking.paymentReference} (${booking.paymentMethod})")
                        SummaryRow("Amount Paid", formatInr(booking.amountInr), bold = true)
                    }
                }
            } else if (order != null) {
                item {
                    SanctuaryCard {
                        GoldSectionHeader("Tax Invoice Summary")
                        Spacer(Modifier.height(12.dp))
                        SummaryRow("Invoice Number", order.invoiceNumber)
                        SummaryRow("Customer", order.customerName)
                        SummaryRow("Items", order.itemsSummary)
                        SummaryRow("Delivery Address", order.shippingAddress)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        SummaryRow("Subtotal", formatInr(order.subtotalInr))
                        SummaryRow("GST (18%)", formatInr(order.gstInr))
                        SummaryRow("Total Paid", formatInr(order.totalInr), bold = true)
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = { onDownloadInvoicePdf(order) },
                            modifier = Modifier.fillMaxWidth().testTag("download_invoice_pdf_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Download / Share Invoice PDF")
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onBackToDashboard,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("confirmation_back_home_button")
                ) {
                    Text("Return to Personal Dashboard")
                }
            }
        }
    }
}

private const val YOGVAAIBHAV_UPI_ID = "info.yogvaibhav@okhdfcbank"
private const val YOGVAAIBHAV_UPI_PAYEE = "Vaibhavi"

@Composable
private fun PaymentMethodSelector(
    selected: String,
    amountInr: Long,
    onSelect: (String) -> Unit
) {
    val methods = listOf(
        "UPI" to "UPI QR Code (GPay, PhonePe, Paytm, BHIM)",
        "CARD" to "Credit / Debit Card (RuPay, Visa, Mastercard)",
        "NETBANKING" to "Indian NetBanking"
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        methods.forEach { (code, label) ->
            val isSelected = selected == code
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(code) }
                    .testTag("pay_method_${code.lowercase()}"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) TempleGold else MaterialTheme.colorScheme.outlineVariant
                ),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = isSelected, onClick = { onSelect(code) })
                        Spacer(Modifier.width(6.dp))
                        if (code == "UPI") {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = null,
                                tint = TempleGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }

                    if (code == "UPI") {
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            UpiQrPaymentPanel(amountInr = amountInr)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpiQrPaymentPanel(amountInr: Long) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    var showFullScreenQr by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Scan & Pay via UPI QR",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (amountInr > 0L) {
                StatusPill(
                    text = "Pay ${formatInr(amountInr)}",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showFullScreenQr = true }
                .testTag("upi_qr_image_card"),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF6F8FC),
            border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.55f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.img_yogvaaibhav_upi_qr),
                    contentDescription = "YogVaaibhav UPI QR Code for $YOGVAAIBHAV_UPI_ID",
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp, max = 320.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Tap QR to enlarge · UPI ID: $YOGVAAIBHAV_UPI_ID",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("YogVaaibhav UPI ID", YOGVAAIBHAV_UPI_ID))
                    copied = true
                    Toast.makeText(context, "UPI ID copied: $YOGVAAIBHAV_UPI_ID", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("copy_upi_id_button")
            ) {
                Icon(
                    imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (copied) VastuEmerald else MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (copied) "UPI Copied" else "Copy UPI ID",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = { showFullScreenQr = true },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("enlarge_qr_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ZoomIn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Full QR",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                val upiUri = Uri.Builder()
                    .scheme("upi")
                    .authority("pay")
                    .appendQueryParameter("pa", YOGVAAIBHAV_UPI_ID)
                    .appendQueryParameter("pn", YOGVAAIBHAV_UPI_PAYEE)
                    .appendQueryParameter("cu", "INR")
                    .appendQueryParameter("tn", "YogVaaibhav Payment")
                    .apply {
                        if (amountInr > 0L) appendQueryParameter("am", amountInr.toString())
                    }
                    .build()
                val intent = Intent(Intent.ACTION_VIEW, upiUri)
                runCatching {
                    context.startActivity(Intent.createChooser(intent, "Pay with UPI App"))
                }.onFailure {
                    Toast.makeText(
                        context,
                        "No UPI app found on this device. Please scan the QR code or copy the UPI ID.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_upi_app_button")
        ) {
            Icon(
                imageVector = Icons.Default.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (amountInr > 0L) "Open UPI App · ${formatInr(amountInr)}" else "Open UPI App",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }

    if (showFullScreenQr) {
        Dialog(onDismissRequest = { showFullScreenQr = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFF6F8FC),
                border = BorderStroke(1.5.dp, TempleGold)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (amountInr > 0L) "Scan & Pay ${formatInr(amountInr)}" else "YogVaaibhav UPI QR",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF141026)
                        )
                        IconButton(
                            onClick = { showFullScreenQr = false },
                            modifier = Modifier.testTag("close_qr_dialog_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close QR preview",
                                tint = Color(0xFF141026)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Image(
                        painter = painterResource(R.drawable.img_yogvaaibhav_upi_qr),
                        contentDescription = "Full-size YogVaaibhav UPI QR Code",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 320.dp, max = 440.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = if (bold) TempleGold else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.58f)
        )
    }
}
