package com.example.appsourciingm.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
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
import com.example.appsourciingm.data.Remote.CandidatApi
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.data.model.RetrofitInstance
import com.example.appsourciingm.data.repository.CandidatRepository
import com.example.appsourciingm.ui.theme.AppSourciingMTheme
import com.example.appsourciingm.viewmodel.AppViewModelFactory
import com.example.appsourciingm.viewmodel.CandidatsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CandidatFormScreen(
    navController: NavController = rememberNavController(),
    candidatId: Int? = null,
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val api = remember { RetrofitInstance.getRetrofit(tokenManager).create(CandidatApi::class.java) }
    val repository = remember { CandidatRepository(api, tokenManager) }

    val viewModel: CandidatsViewModel = viewModel(
        factory = AppViewModelFactory(repository, tokenManager)
    )

    var prénom by remember { mutableStateOf("") }
    var Nom by remember { mutableStateOf("") }
    var profil by remember { mutableStateOf("") }
    var disponibilité by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var pru by remember { mutableIntStateOf(0) }

    val isLoading = viewModel.loading
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Charger les données si on est en mode modification
    LaunchedEffect(candidatId) {
        if (candidatId != null) {
            val c = viewModel.getCandidatById(candidatId)
            if (c != null) {
                prénom = c.firstName
                Nom = c.lastName
                profil = c.profil ?: ""
                disponibilité = c.dateDisponibilite ?: ""
                experience = c.experience ?: ""
                pru = c.pru?.toInt() ?: 0
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = "Supprimer le candidat") },
            text = { Text(text = "Êtes-vous sûr de vouloir supprimer ce candidat ? Cette action est irréversible.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        candidatId?.let {
                            viewModel.deleteCandidat(it) {
                                showDeleteDialog = false
                                onBackClick()
                            }
                        }
                    }
                ) {
                    Text("Supprimer", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    AppScaffold(
        title = stringResource(id = R.string.candidats_title),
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
                    text = if (candidatId == null) stringResource(id = R.string.create_candidat_title) else "Modifier Candidat",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.BleuPrimary),
                    modifier = Modifier.padding(bottom = 8.dp)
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
                            LabelText(stringResource(id = R.string.label_firstname))
                            OutlinedTextField(
                                value = prénom,
                                onValueChange = { prénom = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                                singleLine = true
                            )
                        }
                        Column {
                            LabelText(stringResource(id = R.string.label_lastname))
                            OutlinedTextField(
                                value = Nom,
                                onValueChange = { Nom = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                                singleLine = true
                            )
                        }
                        Column {
                            LabelText(stringResource(id = R.string.label_profil))
                            OutlinedTextField(
                                value = profil,
                                onValueChange = { profil = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                                singleLine = true
                            )
                        }
                        Column {
                            LabelText(stringResource(id = R.string.label_availability))
                            OutlinedTextField(
                                value = disponibilité,
                                onValueChange = { disponibilité = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                                singleLine = true
                            )
                        }
                        Column {
                            LabelText(stringResource(id = R.string.label_experience))
                            OutlinedTextField(
                                value = experience,
                                onValueChange = { experience = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                                singleLine = true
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
                                        modifier = Modifier.padding(end = 8.dp),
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
                    }
                }

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_large)))

                Button(
                    onClick = {
                        viewModel.saveCandidat(
                            id = candidatId,
                            firstName = prénom,
                            lastName = Nom,
                            profil = profil,
                            dateDisponibilite = disponibilité,
                            experience = experience,
                            pru = pru.toDouble(),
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
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.btn_save_candidat),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                if (candidatId != null) {
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(id = R.dimen.button_height)),
                        shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.Red
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
                        enabled = !isLoading
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Supprimer le candidat",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_large)))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CandidatFormScreenPreview() {
    AppSourciingMTheme {
        CandidatFormScreen()
    }
}
