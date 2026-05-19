package com.example.appsourciingm.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.appsourciingm.R
import com.example.appsourciingm.data.Remote.CandidatApi
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.data.model.Candidat
import com.example.appsourciingm.data.model.RetrofitInstance
import com.example.appsourciingm.data.repository.CandidatRepository
import com.example.appsourciingm.ui.theme.AppSourciingMTheme
import com.example.appsourciingm.viewmodel.AppViewModelFactory
import com.example.appsourciingm.viewmodel.CandidatsViewModel

@Composable
fun CandidatsScreen(
    navController: NavController = rememberNavController(),
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current

    if (LocalInspectionMode.current) {
        CandidatsScreenContent(
            candidats = listOf(
                Candidat(id = 1, firstName = "Ali", lastName = "Bennani", profil = "Expert Java", experience = "5 ans", dateDisponibilite = "Immédiate", pru = 6500.0),
                Candidat(id = 2, firstName = "Sara", lastName = "El Amrani", profil = "Lead React", experience = "3 ans", dateDisponibilite = "1 mois", pru = 5500.0)
            ),
            isLoading = false,
            onBackClick = onBackClick,
            navController = navController
        )
    } else {
        val tokenManager = remember { TokenManager(context) }
        val api = remember { RetrofitInstance.getRetrofit(tokenManager).create(CandidatApi::class.java) }
        val repository = remember { CandidatRepository(api, tokenManager) }

        val viewModel: CandidatsViewModel = viewModel(
            factory = AppViewModelFactory(repository, tokenManager)
        )

        val lifecycleOwner = LocalLifecycleOwner.current
        LaunchedEffect(lifecycleOwner.lifecycle) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.fetchCandidats()
            }
        }

        CandidatsScreenContent(
            candidats = viewModel.candidats,
            isLoading = viewModel.loading,
            onBackClick = onBackClick,
            navController = navController
        )
    }
}

@Composable
fun CandidatsScreenContent(
    candidats: List<Candidat>,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    navController: NavController
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = candidats.filter {
        it.firstName.contains(searchQuery, ignoreCase = true) ||
                it.lastName.contains(searchQuery, ignoreCase = true) ||
                (it.profil?.contains(searchQuery, ignoreCase = true) ?: false)
    }

    AppScaffold(
        title = stringResource(id = R.string.candidats_title),
        onBackClick = onBackClick,
        currentRoute = "candidats",
        onBottomNavClick = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.startDestinationId)
                launchSingleTop = true
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("candidat_form") },
                containerColor = colorResource(id = R.color.BleuPrimary),
                contentColor = colorResource(id = R.color.White),
                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium))
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(id = R.string.add_candidate_desc))
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(id = R.color.BackgroundLight))
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(id = R.dimen.padding_medium)),
                placeholder = { Text(text = stringResource(id = R.string.search_candidat_placeholder)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colorResource(id = R.color.White),
                    unfocusedContainerColor = colorResource(id = R.color.White)
                )
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colorResource(id = R.color.BleuPrimary))
                }
            } else if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = stringResource(id = R.string.no_candidats_found), color = colorResource(id = R.color.grey))
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(dimensionResource(id = R.dimen.padding_medium)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacer_medium)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredList) { candidat ->
                        CandidatCardDesign(
                            c = candidat,
                            onClick = {
                                navController.navigate("candidat_form?candidatId=${candidat.id}")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CandidatCardDesign(c: Candidat, onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }, // Retour au Modifier.clickable
        shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
        colors = CardDefaults.cardColors(containerColor = colorResource(id = R.color.White)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${c.lastName} ${c.firstName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.BleuPrimary)
                )
                val isDispo = c.dateDisponibilite?.lowercase()?.contains("immédiate") ?: false
                CandidatStatusBadgeDesign(isDispo)
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Person,
                    null,
                    modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_small)),
                    tint = colorResource(id = R.color.grey)
                )
                Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.padding_small)))
                Text(text = c.profil ?: stringResource(id = R.string.status_unknown), style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.rounded_corner_medium)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.experience_label, c.experience ?: "N/A"),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(id = R.color.grey)
                    )

                    Text(
                        text = stringResource(id = R.string.pru_label, c.pru?.toInt() ?: 0),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(id = R.color.BleuPrimary),
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = { /* Action Galaxy */ },
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = dimensionResource(id = R.dimen.padding_small), vertical = 0.dp),
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.padding_small)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, colorResource(id = R.color.BleuPrimary)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colorResource(id = R.color.BleuPrimary))
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = stringResource(id = R.string.btn_galaxy), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CandidatStatusBadgeDesign(isDispo: Boolean) {
    val text = if (isDispo) stringResource(id = R.string.status_dispo) else stringResource(id = R.string.status_soon)
    val color = if (isDispo) colorResource(id = R.color.success_green) else colorResource(id = R.color.warning_yellow)
    
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(dimensionResource(id = R.dimen.padding_small))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CandidatsPreview() {
    AppSourciingMTheme {
        CandidatsScreen()
    }
}
