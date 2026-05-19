package com.example.appsourciingm.ui.screen

import android.annotation.SuppressLint
import android.app.Activity
import android.content.IntentSender
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appsourciingm.R
import com.example.appsourciingm.viewmodel.ScanningViewModel

@Composable
fun Scranningscreen(
    onNavigateBack: () -> Unit = {},
    viewModel: ScanningViewModel = viewModel()
) {
    val context = LocalContext.current
    
    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // Ici tu peux récupérer les résultats (PDF/JPEG) depuis result.data
        }
    }

    ScranningscreenContent(
        onNavigateBack = onNavigateBack,
        onScanClick = {
            (context as? Activity)?.let { activity ->
                viewModel.scanner.getStartScanIntent(activity)
                    .addOnSuccessListener { intentSender: IntentSender ->
                        scannerLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                    }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ScranningscreenContent(
    onNavigateBack: () -> Unit = {},
    onScanClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorResource(id = R.color.BleuPrimary),
                    titleContentColor = colorResource(id = R.color.white),
                    navigationIconContentColor = colorResource(id = R.color.white),
                    actionIconContentColor = colorResource(id = R.color.white)
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.back_to_home_desc)
                        )
                    }
                },
                title = {
                    Text(text = stringResource(id = R.string.scanner_cv_title))
                },
                actions = {
                    Image(
                        painter = painterResource(id = R.drawable.sii_logo),
                        contentDescription = stringResource(id = R.string.sii_logo_desc),
                        modifier = Modifier.size(dimensionResource(id = R.dimen.logo_size_toolbar))
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.importer_cv_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = dimensionResource(id = R.dimen.padding_medium)),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
            )

            Button(
                onClick = { /* Action pour importer les cvs */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(id = R.dimen.scanning_button_height)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(id = R.color.blue_button),
                    contentColor = colorResource(id = R.color.white)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Upload,
                    contentDescription = stringResource(id = R.string.upload_cv_desc)
                )
                Spacer(modifier = Modifier.size(dimensionResource(id = R.dimen.spacer_large)))
                
                Text(
                    text = stringResource(id = R.string.importer_cv_btn),
                    fontWeight = FontWeight.Bold,
                )
            }
            
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_medium)))
            Button(
                onClick = onScanClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(id = R.dimen.scanning_button_height)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(id = R.color.blue_button),
                    contentColor = colorResource(id = R.color.white)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Camera,
                    contentDescription = stringResource(id = R.string.open_camera_desc)
                )
                Spacer(modifier = Modifier.size(dimensionResource(id = R.dimen.spacer_large)))
                Text(
                    text = stringResource(id = R.string.open_camera_btn),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    ScranningscreenContent()
}
