package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.AppUpdateInfo
import com.example.ui.components.AppVersionFooterCard
import com.example.ui.theme.DeficitBg
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SurplusBg
import com.example.ui.theme.SurplusGreen

@Composable
fun LoginScreen(
    updateInfo: AppUpdateInfo,
    isDarkTheme: Boolean,
    isSyncing: Boolean,
    lastSyncedAt: String,
    loginError: String?,
    signUpNotice: String?,
    onToggleTheme: () -> Unit,
    onLoginWithCredentials: (name: String, phone: String, pin: String) -> Unit,
    onSignUpUser: (name: String, phone: String, pin: String, confirmPin: String) -> Unit,
    onSyncNow: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onClearMessages: () -> Unit
) {
    // 0 = Login, 1 = Sign Up
    var authTab by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            // Luxury Architectural Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(238.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_site_hero_1797253730170),
                    contentDescription = "SY Construction & Real Estate ERP Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    NavyDeep.copy(alpha = 0.72f),
                                    NavyPrimary.copy(alpha = 0.68f),
                                    NavyDeep.copy(alpha = 0.96f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(enabled = !isSyncing) { onSyncNow() }
                                .testTag("login_sync_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = GoldHighlight
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (lastSyncedAt.isNotBlank()) Icons.Filled.CloudDone else Icons.Filled.CloudSync,
                                        contentDescription = "Sync Users from Sheet",
                                        tint = GoldHighlight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isSyncing -> "Syncing Sheet..."
                                        lastSyncedAt.isNotBlank() -> "Synced · $lastSyncedAt"
                                        else -> "Tap to Sync Sheet"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(color = Color.White)
                                )
                            }
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, GoldHighlight.copy(alpha = 0.5f))
                        ) {
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("login_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = "Toggle Light or Dark Mode",
                                    tint = GoldHighlight,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Column {
                        Surface(
                            color = GoldHighlight.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, GoldHighlight.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "PAKISTAN CONSTRUCTION & REAL ESTATE SUITE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldHighlight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "SY Construction & Real Estate ERP",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Site Cash · Material Khata · Labor Hazri · BOQ & Plot",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        )
                    }
                }
            }

            // Auth Card (Login & Sign Up)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("Login (Dakhal Hon)", "Sign Up (Naya Account)").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = authTab == idx,
                            onClick = {
                                authTab = idx
                                onClearMessages()
                            },
                            shape = SegmentedButtonDefaults.itemShape(idx, 2),
                            modifier = Modifier.testTag(if (idx == 0) "auth_tab_login" else "auth_tab_signup")
                        ) {
                            Text(label, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    AnimatedContent(targetState = authTab, label = "auth_mode_switch") { mode ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (mode == 0) Icons.Filled.VerifiedUser else Icons.Filled.PersonAdd,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (mode == 0) "Staff & Admin Login" else "New Staff Registration",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = if (mode == 0) {
                                            "Naam, Mobile Number aur PIN Code se login karein"
                                        } else {
                                            "Sign up ke baad Owner/Admin aapka Role & Status Active karein ge"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = name,
                                onValueChange = {
                                    name = it
                                    onClearMessages()
                                },
                                label = { Text("Full Name (Poora Naam)") },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_name_input")
                            )

                            OutlinedTextField(
                                value = phone,
                                onValueChange = { input ->
                                    if (input.length <= 15 && input.all { it.isDigit() || it == '-' || it == '+' || it == ' ' }) {
                                        phone = input
                                        onClearMessages()
                                    }
                                },
                                label = { Text("Phone Number (e.g. 03234817434)") },
                                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_phone_input")
                            )

                            OutlinedTextField(
                                value = pin,
                                onValueChange = { input ->
                                    if (input.length <= 6 && input.all { it.isDigit() }) {
                                        pin = input
                                        onClearMessages()
                                    }
                                },
                                label = { Text("PIN Code (4-6 Digits)") },
                                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_pin_input")
                            )

                            if (mode == 1) {
                                OutlinedTextField(
                                    value = confirmPin,
                                    onValueChange = { input ->
                                        if (input.length <= 6 && input.all { it.isDigit() }) {
                                            confirmPin = input
                                            onClearMessages()
                                        }
                                    },
                                    label = { Text("Confirm PIN Code") },
                                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_confirm_pin_input")
                                )
                            }

                            if (!loginError.isNullOrBlank()) {
                                Surface(
                                    color = DeficitBg,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = loginError,
                                        color = DeficitRed,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            if (!signUpNotice.isNullOrBlank()) {
                                Surface(
                                    color = SurplusBg,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = signUpNotice,
                                        color = SurplusGreen,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    if (mode == 0) {
                                        onLoginWithCredentials(name, phone, pin)
                                    } else {
                                        onSignUpUser(name, phone, pin, confirmPin)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("auth_submit_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                            ) {
                                Text(
                                    text = if (mode == 0) "Login to ERP / Dakhal Hon" else "Submit Sign Up (Pending Approval)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }

                            Text(
                                text = if (mode == 0) {
                                    "Admin aur Active Staff dono Google Sheet ke Users tab wale Name, Phone aur PIN se login kar sakte hain."
                                } else {
                                    "Naya account 'Pending' status ke sath Google Sheet mein save hoga. Owner role tag kar ke 'Active' karein ge."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Version & Release Details Card at bottom of Auth screen
                AppVersionFooterCard(
                    updateInfo = updateInfo,
                    isSyncing = isSyncing,
                    onCheckUpdates = onCheckUpdates,
                    onDownloadUpdate = onDownloadUpdate
                )
            }
        }
    }
}
