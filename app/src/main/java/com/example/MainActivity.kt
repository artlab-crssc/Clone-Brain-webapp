package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.AacMainScreen
import com.example.ui.AacViewModel
import com.example.ui.AppModule
import com.example.ui.ModuleSelectionScreen
import com.example.ui.SimpleBoardScreen
import com.example.ui.components.ProfileDialog
import com.example.ui.components.SettingsDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.DisclaimerDialog
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AacViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val currentModule by viewModel.currentModule.collectAsState()
                val userProfile by viewModel.userProfile.collectAsState()
                val backendType by viewModel.backendType.collectAsState()
                val customRemoteUrl by viewModel.customRemoteUrl.collectAsState()
                val sheetsWebhookUrl by viewModel.sheetsWebhookUrl.collectAsState()

                var showProfileDialog by remember { mutableStateOf(false) }
                var showSettingsDialog by remember { mutableStateOf(false) }
                var showDisclaimerDialog by remember { mutableStateOf(false) }

                if (showProfileDialog) {
                    ProfileDialog(
                        currentProfile = userProfile,
                        onDismiss = { showProfileDialog = false },
                        onSave = { viewModel.updateProfile(it) },
                        onLoadJson = { json, name -> viewModel.loadProfileFromJson(json, name) },
                        onResetDefault = { viewModel.resetToDefaultProfile() }
                    )
                }

                if (showSettingsDialog) {
                    SettingsDialog(
                        currentBackend = backendType,
                        currentRemoteUrl = customRemoteUrl,
                        currentWebhookUrl = sheetsWebhookUrl,
                        onDismiss = { showSettingsDialog = false },
                        onSave = { b, u, w -> viewModel.updateSettings(b, u, w) },
                        onTestConnection = { url, cb -> viewModel.testSheetConnection(url, cb) },
                        onOpenProfile = { showProfileDialog = true }
                    )
                }

                if (showDisclaimerDialog) {
                    DisclaimerDialog(
                        onDismiss = { showDisclaimerDialog = false }
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.app_background),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            color = Color.Transparent
                        ) {
                            when (currentModule) {
                                AppModule.SELECTION -> {
                                    ModuleSelectionScreen(
                                        onSelectModule = { viewModel.selectModule(it) },
                                        onOpenSettings = { showSettingsDialog = true },
                                        onOpenProfile = { showSettingsDialog = true },
                                        onOpenDisclaimer = { showDisclaimerDialog = true },
                                        phoneIdentity = viewModel.phoneIdentity
                                    )
                                }

                                AppModule.BRAIN_CLONING -> {
                                    BackHandler {
                                        viewModel.selectModule(AppModule.SELECTION)
                                    }
                                    AacMainScreen(
                                        viewModel = viewModel,
                                        onSwitchModule = { viewModel.selectModule(AppModule.SELECTION) }
                                    )
                                }

                                AppModule.SIMPLE_BOARD -> {
                                    BackHandler {
                                        viewModel.selectModule(AppModule.SELECTION)
                                    }
                                    SimpleBoardScreen(
                                        viewModel = viewModel,
                                        onBackToModules = { viewModel.selectModule(AppModule.SELECTION) }
                                    )
                                }
                            }
                        }

                        // Persistent Clause always shown at the bottom of the apps
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White.copy(alpha = 0.94f),
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Text(
                                text = "© 2026 ARTLab. All Rights Reserved. 本程式由 ARTLab 研發及擁有。",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF475569),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp, horizontal = 8.dp)
                            )
                        }
                    }
                } // Box
            } // MyApplicationTheme
        } // setContent
    } // onCreate
} // MainActivity

