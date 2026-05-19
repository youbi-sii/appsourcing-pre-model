package com.example.appsourciingm.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.appsourciingm.R
import com.example.appsourciingm.data.Remote.BesoinApi
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.data.model.RetrofitInstance
import com.example.appsourciingm.data.repository.BesoinRepository
import com.example.appsourciingm.ui.theme.AppSourciingMTheme
import com.example.appsourciingm.viewmodel.AppViewModelFactory
import com.example.appsourciingm.viewmodel.BesoinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BesoinFormScreen(
    navController: NavController = rememberNavController(),
    onBackClick: () -> Unit = {}
) {
   val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val api = remember { RetrofitInstance.getRetrofit(tokenManager).create(BesoinApi::class.java) }
    val repository = remember { BesoinRepository(api) }


    val viewModel: BesoinViewModel = viewModel(
        factory = AppViewModelFactory(repository, tokenManager)
    )

    var libelle by remember { mutableStateOf("") }
    var projet by remember { mutableStateOf("") }
    var precision by remember { mutableStateOf("") }
    var owner by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var pru by remember { mutableIntStateOf(0) }
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }
    val selectedDate = datePickerState.selectedDateMillis?.let {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        sdf.format(Date(it))
    } ?: ""

    // SITE
    var expandedSite by remember { mutableStateOf(false) }
    val siteOptions = listOf("Casa", "Oujda")
    val siteMap = mapOf("Casa" to 1, "Oujda" to 2)
    var selectedSite by remember { mutableStateOf(siteOptions[0]) }

    // PRIORITE
    var expandedPriority by remember { mutableStateOf(false) }
    val priorityOptions = listOf("Haute", "Moyenne", "Basse")
    val priorityMap = mapOf("Haute" to 1, "Moyenne" to 2, "Basse" to 3)
    var selectedPriority by remember { mutableStateOf(priorityOptions[0]) }

    // STATUT
    var expandedStatus by remember { mutableStateOf(false) }
    val statusOptions = listOf("Ouvert", "Sourcing")
    val statusMap = mapOf("Ouvert" to 1, "Sourcing" to 2)
    var selectedStatus by remember { mutableStateOf(statusOptions[0]) }

    val isLoading by viewModel.isLoading.collectAsState()

    AppScaffold(
        title = stringResource(id = R.string.nav_needs),
        onBackClick = onBackClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(id = R.color.BackgroundLight))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(dimensionResource(id = R.dimen.padding_medium))
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacer_medium))
            ) {
                Text(
                    text = stringResource(id = R.string.create_need_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.BleuPrimary),
                    modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_small))
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                    colors = CardDefaults.cardColors(containerColor = colorResource(id = R.color.White)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacer_medium))
                    ) {
                        Column {
                            LabelText(stringResource(id = R.string.label_libelle))
                            OutlinedTextField(
                                value = libelle,
                                onValueChange = { libelle = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                                singleLine = true,
                            )
                        }

                        Column {
                            LabelText(stringResource(id = R.string.label_projet))
                            OutlinedTextField(
                                value = projet,
                                onValueChange = { projet = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                                singleLine = true
                            )
                        }

                        Column {
                            LabelText(stringResource(id = R.string.label_owner_rm))
                            OutlinedTextField(
                                value = owner,
                                onValueChange = { owner = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                                singleLine = true
                            )
                        }

                        Column {
                            LabelText(stringResource(id = R.string.label_creation_date))
                            OutlinedTextField(
                                value = selectedDate,
                                onValueChange = { },
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = { showDatePicker = true }) {
                                        Icon(
                                            imageVector = Icons.Default.EditCalendar,
                                            contentDescription = stringResource(id = R.string.label_creation_date),
                                            tint = colorResource(id = R.color.BleuPrimary)
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showDatePicker = true },
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium))
                            )
                        }

                        Column {
                            LabelText(stringResource(id = R.string.label_site))
                            ExposedDropdownMenuBox(
                                expanded = expandedSite,
                                onExpandedChange = { expandedSite = !expandedSite },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = selectedSite,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = expandedSite
                                        )
                                    },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium))
                                )

                                ExposedDropdownMenu(
                                    expanded = expandedSite,
                                    onDismissRequest = { expandedSite = false }
                                ) {
                                    siteOptions.forEach { site ->
                                        DropdownMenuItem(
                                            text = { Text(text = site) },
                                            onClick = {
                                                selectedSite = site
                                                expandedSite = false
                                            },
                                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                                        )
                                    }
                                }
                            }
                        }
                        Column {
                            LabelText(stringResource(id = R.string.label_experience))
                            OutlinedTextField(
                                value = experience,
                                onValueChange = { experience = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                                singleLine = true,
                                placeholder = { Text(text = stringResource(id = R.string.placeholder_experience)) }
                            )
                        }
                        Column {
                            LabelText(stringResource(id = R.string.label_pru))
                            OutlinedTextField(
                                value = pru.toString(),
                                onValueChange = {
                                    pru = it.toIntOrNull() ?: 0
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                                singleLine = true,
                                trailingIcon = {
                                    Row(
                                        modifier = Modifier.padding(end = dimensionResource(id = R.dimen.padding_small)),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(onClick = { if (pru > 0) pru-- }) {
                                            Icon(
                                                imageVector = Icons.Default.Remove,
                                                contentDescription = "Diminuer",
                                                tint = colorResource(id = R.color.BleuPrimary)
                                            )
                                        }
                                        IconButton(onClick = { pru++ }) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Augmenter",
                                                tint = colorResource(id = R.color.BleuPrimary)
                                            )
                                        }
                                    }
                                }
                            )
                        }
                        Column {
                            LabelText(stringResource(id = R.string.label_priority))
                            ExposedDropdownMenuBox(
                                expanded = expandedPriority,
                                onExpandedChange = { expandedPriority = !expandedPriority },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = selectedPriority,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = expandedPriority
                                        )
                                    },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium))
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedPriority,
                                    onDismissRequest = { expandedPriority = false }
                                ) {
                                    priorityOptions.forEach { priority ->
                                        DropdownMenuItem(
                                            text = { Text(text = priority) },
                                            onClick = {
                                                selectedPriority = priority
                                                expandedPriority = false
                                            },
                                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                                        )
                                    }
                                }
                            }
                        }
                        Column {
                            LabelText(stringResource(id = R.string.label_status))
                            ExposedDropdownMenuBox(
                                expanded = expandedStatus,
                                onExpandedChange = { expandedStatus = !expandedStatus },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = selectedStatus,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = expandedStatus
                                        )
                                    },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium))
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedStatus,
                                    onDismissRequest = { expandedStatus = false }
                                ) {
                                    statusOptions.forEach { status ->
                                        DropdownMenuItem(
                                            text = { Text(text = status) },
                                            onClick = {
                                                selectedStatus = status
                                                expandedStatus = false
                                            },
                                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                                        )
                                    }
                                }
                            }
                        }
                        Column(modifier = Modifier.padding(dimensionResource(id = R.dimen.rounded_corner_medium))) {
                            LabelText(stringResource(id = R.string.label_precisions))
                            OutlinedTextField(
                                value = precision,
                                onValueChange = { precision = it },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium))
                            )
                        }
                    }
                }



                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_large)))

                Button(
                    onClick = { 
                        viewModel.saveBesoin(
                            libelle = libelle,
                            projet = projet,
                            precision = precision,
                            owner = owner,
                            pru = pru.toDouble(),
                            nbrExperience = experience,
                            prioriteId = priorityMap[selectedPriority] ?: 1,
                            statusId = statusMap[selectedStatus] ?: 1,
                            siteId = siteMap[selectedSite] ?: 1,
                            onSuccess = onBackClick
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(id = R.dimen.button_height)),
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(id = R.color.BleuPrimary)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Spacer(Modifier.width(dimensionResource(id = R.dimen.padding_small)))
                        Text(
                            text = stringResource(id = R.string.btn_save_need),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_large)))
            }

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text(stringResource(id = R.string.dialog_ok)) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text(stringResource(id = R.string.dialog_cancel)) }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BesoinFormScreenPreview() {
    AppSourciingMTheme {
        BesoinFormScreen() }
}
