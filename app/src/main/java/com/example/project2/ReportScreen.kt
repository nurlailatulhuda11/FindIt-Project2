package com.example.project2

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File


private val LightTeal = Color(0xFF80CBC4)
private val OnLightTeal = Color(0xFF004D40)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(vm: LostFoundViewModel, onBack: () -> Unit, onSubmit: () -> Unit) {
    var showError by remember { mutableStateOf(false) }
    val context = LocalContext.current


    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) vm.formImageUri = uri
    }

    var cameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) vm.formImageUri = cameraUri
    }
    val takePhoto = {
        val file = File(context.filesDir, "photo_camera_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        cameraUri = uri
        camera.launch(uri)
    }

    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) vm.useMyLocation(context)
        else vm.locationMessage = "Location permission denied. Type the place instead."
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (vm.isLostReport) "Report Lost Item" else "Report Found Item") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = vm.formName, onValueChange = { vm.formName = it },
                label = { Text("Item name") },
                isError = showError && vm.formName.isBlank(),
                supportingText = { if (showError && vm.formName.isBlank()) Text("Required") },
                singleLine = true, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium
            )
            OutlinedTextField(
                value = vm.formLocation, onValueChange = { vm.formLocation = it },
                label = { Text(if (vm.isLostReport) "Where did you lose it?" else "Where did you find it?") },
                isError = showError && vm.formLocation.isBlank(),
                supportingText = { if (showError && vm.formLocation.isBlank()) Text("Required") },
                singleLine = true, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium
            )


            Button(
                onClick = {
                    val granted = locationPermissions.any {
                        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
                    }
                    if (granted) vm.useMyLocation(context) else permissionLauncher.launch(locationPermissions)
                },
                enabled = !vm.isLocating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LightTeal,
                    contentColor = OnLightTeal,
                    disabledContainerColor = LightTeal.copy(alpha = 0.5f),
                    disabledContentColor = OnLightTeal.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium
            ) { Text(if (vm.isLocating) "Finding location…" else "📍 Use my location") }
            vm.locationMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }

            OutlinedTextField(
                value = vm.formDescription, onValueChange = { vm.formDescription = it },
                label = { Text("Description (optional)") },
                minLines = 3, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium
            )
            OutlinedTextField(
                value = vm.formContactName, onValueChange = { vm.formContactName = it },
                label = { Text("Contact name") },
                singleLine = true, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium
            )
            OutlinedTextField(
                value = vm.formContactPhone, onValueChange = { vm.formContactPhone = it },
                label = { Text("Contact phone") },
                singleLine = true, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium
            )

            val photo = vm.formImageUri
            if (photo != null) {
                UriImage(
                    uri = photo, contentDescription = "Selected photo",
                    modifier = Modifier.fillMaxWidth().height(180.dp).clip(MaterialTheme.shapes.large),
                    contentScale = ContentScale.Crop
                )
            }


            Button(
                onClick = { takePhoto() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = LightTeal,
                    contentColor = OnLightTeal
                ),
                modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium
            ) { Text("📷 Camera") }

            Button(
                onClick = { picker.launch("image/*") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = LightTeal,
                    contentColor = OnLightTeal
                ),
                modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium
            ) { Text("🖼️ Gallery") }
            if (photo != null) {
                TextButton(onClick = { vm.formImageUri = null }, modifier = Modifier.fillMaxWidth()) {
                    Text("Remove photo", color = MaterialTheme.colorScheme.error)
                }
            }

            Button(
                onClick = {
                    if (vm.formName.isBlank() || vm.formLocation.isBlank()) showError = true
                    else onSubmit()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium
            ) { Text("Submit") }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}