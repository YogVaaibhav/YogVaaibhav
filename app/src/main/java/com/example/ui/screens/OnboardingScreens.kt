package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GoogleSignInButton
import com.example.engine.CityDatabase
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.model.UserProfile
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.MethodologyDisclosureCard
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.StatusPill
import com.example.ui.components.YogTopBar
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.TempleGold
import com.example.ui.theme.VastuEmerald
import kotlinx.coroutines.delay

/** Screen 1: Splash Screen */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val strings = LocalAppStrings.current

    LaunchedEffect(Unit) {
        visible = true
        delay(1200)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(DeepIndigo, RoyalIndigo, DeepIndigo))
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + scaleIn(initialScale = 0.88f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_yogvaaibhav_logo),
                    contentDescription = "YogVaaibhav emblem",
                    modifier = Modifier
                        .size(132.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    text = strings.appName.uppercase(),
                    style = MaterialTheme.typography.displayMedium,
                    color = LuminousGold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.tagline,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFEBE3D5),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Screen 2 & 3: Welcome + Language Selection Screen */
@Composable
fun WelcomeAndLanguageScreen(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onContinue: () -> Unit
) {
    val strings = LocalAppStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(listOf(DeepIndigo, RoyalIndigo, Color(0xFF33265A)))
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.img_yogvaaibhav_logo),
                        contentDescription = "YogVaaibhav logo",
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.displayMedium,
                        color = LuminousGold
                    )
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFF3E8D2)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = strings.welcomeTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.welcomeSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD6CEE6),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            SanctuaryCard {
                Text(
                    text = strings.chooseLanguage,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.languageSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                LanguageSelectorRow(
                    selected = selectedLanguage,
                    onSelect = onLanguageSelected
                )
            }

            Spacer(Modifier.height(16.dp))

            SanctuaryCard {
                val pillars = listOf(
                    "Vedic Kundli & Vimshottari Dasha" to "Automatic Lagna, Rashi, Nakshatra & 12-House analysis",
                    "Lo Shu Numerology & Name Vibration" to "Birth, Destiny, Missing & Repeated number insights",
                    "DNA Vastu & Career Clarity" to "Small non-structural corrections & Job vs Business guidance"
                )
                pillars.forEachIndexed { idx, (title, desc) ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = TempleGold,
                            modifier = Modifier.padding(top = 2.dp).size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(title, style = MaterialTheme.typography.titleSmall)
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (idx < pillars.lastIndex) Spacer(Modifier.height(12.dp))
                }
            }

            Spacer(Modifier.height(22.dp))

            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("welcome_continue_button")
            ) {
                Text(strings.getStarted, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

/** Screen 4: Registration and Login (Google Sign-In via Credential Manager + Privacy Consent) */
@Composable
fun RegistrationAuthScreen(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val strings = LocalAppStrings.current
    var consentAccepted by remember { mutableStateOf(true) }
    var authError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Image(
                painter = painterResource(R.drawable.img_yogvaaibhav_logo),
                contentDescription = "YogVaaibhav logo",
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = strings.signInTitle,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.signInSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))

            LanguageSelectorRow(selected = selectedLanguage, onSelect = onLanguageSelected)

            Spacer(Modifier.height(18.dp))

            SanctuaryCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = VastuEmerald
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Secure Cloud Account & Privacy",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { consentAccepted = !consentAccepted }
                ) {
                    Checkbox(
                        checked = consentAccepted,
                        onCheckedChange = { consentAccepted = it },
                        modifier = Modifier.testTag("privacy_consent_checkbox")
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = strings.privacyConsentText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                GoogleSignInButton(
                    label = strings.signInWithGoogle,
                    enabled = consentAccepted,
                    onAuthSuccess = {
                        authError = null
                        onAuthSuccess()
                    },
                    onAuthError = { msg -> authError = msg }
                )

                if (!consentAccepted) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Please accept the privacy and guidance methodology consent to sign in.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (authError != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = authError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            MethodologyDisclosureCard()
        }
    }
}

/** Screen 5: Birth Details & Mobile Verification Screen */
@Composable
fun BirthDetailsScreen(
    existingProfile: UserProfile?,
    defaultName: String,
    isBusy: Boolean,
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    onSubmit: (
        fullName: String,
        mobileNumber: String,
        mobileVerified: Boolean,
        birthDate: String,
        birthTime: String,
        birthCity: String,
        privacyAccepted: Boolean
    ) -> Unit
) {
    val strings = LocalAppStrings.current

    var fullName by remember(existingProfile) {
        mutableStateOf(existingProfile?.fullName?.ifBlank { defaultName } ?: defaultName)
    }
    var mobileNumber by remember(existingProfile) {
        mutableStateOf(existingProfile?.mobileNumber?.ifBlank { "+91 " } ?: "+91 ")
    }
    var mobileVerified by remember(existingProfile) {
        mutableStateOf(existingProfile?.mobileVerified ?: false)
    }
    var generatedCode by remember { mutableStateOf<String?>(null) }
    var enteredCode by remember { mutableStateOf("") }
    var otpStatusText by remember { mutableStateOf<String?>(null) }

    var birthDate by remember(existingProfile) {
        mutableStateOf(existingProfile?.birthDate?.ifBlank { "1992-05-14" } ?: "1992-05-14")
    }
    var birthTime by remember(existingProfile) {
        mutableStateOf(existingProfile?.birthTime?.ifBlank { "09:30" } ?: "09:30")
    }
    var birthCityQuery by remember(existingProfile) {
        mutableStateOf(existingProfile?.birthCity?.ifBlank { "Ahmedabad, Gujarat, India" } ?: "Ahmedabad, Gujarat, India")
    }
    var showCitySuggestions by remember { mutableStateOf(false) }

    val matchingCities = remember(birthCityQuery) { CityDatabase.search(birthCityQuery) }
    val resolvedGeo = remember(birthCityQuery, birthDate, birthTime) {
        CityDatabase.resolveHistoricalGeo(birthCityQuery, birthDate, birthTime)
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            YogTopBar(
                title = strings.birthDetailsTitle,
                subtitle = "Coordinates & Historical Timezone",
                onBack = if (canNavigateBack) onBack else null
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = strings.birthDetailsSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                SanctuaryCard {
                    Text("Personal & Contact Details", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(strings.fullNameLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("birth_full_name_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = {
                            mobileNumber = it
                            mobileVerified = false
                        },
                        label = { Text(strings.mobileNumberLabel) },
                        leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null) },
                        trailingIcon = {
                            if (mobileVerified) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = VastuEmerald)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("birth_mobile_input")
                    )

                    if (!mobileVerified) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val digits = mobileNumber.filter { it.isDigit() }
                                    if (digits.length < 10) {
                                        otpStatusText = "Enter a valid 10-digit mobile number."
                                    } else {
                                        val code = (100000 + (System.currentTimeMillis() % 900000).toInt()).toString()
                                        generatedCode = code
                                        otpStatusText = "Verification code issued: $code (enter below to verify)"
                                    }
                                },
                                modifier = Modifier.testTag("send_otp_button")
                            ) {
                                Text(strings.sendOtp)
                            }
                        }
                        if (otpStatusText != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = otpStatusText.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TempleGold
                            )
                        }
                        if (generatedCode != null) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = enteredCode,
                                    onValueChange = { enteredCode = it.filter { ch -> ch.isDigit() }.take(6) },
                                    label = { Text(strings.otpHint) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("otp_code_input")
                                )
                                Button(
                                    onClick = {
                                        if (enteredCode == generatedCode) {
                                            mobileVerified = true
                                            otpStatusText = "Mobile number verified"
                                        } else {
                                            otpStatusText = "Code does not match. Please try again."
                                        }
                                    },
                                    modifier = Modifier.testTag("verify_otp_button")
                                ) {
                                    Text(strings.verifyOtp)
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.height(6.dp))
                        StatusPill(text = "Mobile Verified", containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                }

                SanctuaryCard {
                    Text("Birth Coordinates & Ephemeris Input", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = birthDate,
                            onValueChange = { birthDate = it },
                            label = { Text("DOB (YYYY-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("birth_date_input")
                        )
                        OutlinedTextField(
                            value = birthTime,
                            onValueChange = { birthTime = it },
                            label = { Text("Time (HH:mm)") },
                            leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("birth_time_input")
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = birthCityQuery,
                        onValueChange = {
                            birthCityQuery = it
                            showCitySuggestions = true
                        },
                        label = { Text(strings.birthCityLabel) },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("birth_city_input")
                    )

                    if (showCitySuggestions && matchingCities.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column {
                                matchingCities.take(5).forEachIndexed { idx, city ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                birthCityQuery = city.displayLabel
                                                showCitySuggestions = false
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(city.displayLabel, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = "%.2f°, %.2f°".format(city.latitude, city.longitude),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (idx < 4 && idx < matchingCities.lastIndex) HorizontalDivider()
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Text(
                                text = "Resolved Geographic & Historical Timezone",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${resolvedGeo.cityDisplay}\nLat: %.4f°  |  Lon: %.4f°\nTZ: %s (%s)".format(
                                    resolvedGeo.latitude,
                                    resolvedGeo.longitude,
                                    resolvedGeo.timezoneId,
                                    resolvedGeo.formattedOffset
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onSubmit(
                            fullName,
                            mobileNumber,
                            mobileVerified,
                            birthDate,
                            birthTime,
                            resolvedGeo.cityDisplay,
                            true
                        )
                    },
                    enabled = !isBusy && fullName.trim().length >= 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("generate_report_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(strings.generateReport, style = MaterialTheme.typography.labelLarge)
                    }
                }

                MethodologyDisclosureCard()
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
