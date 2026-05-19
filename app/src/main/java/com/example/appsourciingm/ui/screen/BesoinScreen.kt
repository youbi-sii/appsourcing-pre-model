package com.example.appsourciingm.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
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
import com.example.appsourciingm.data.model.RetrofitInstance
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.data.model.Besoin
import com.example.appsourciingm.data.model.Referentiel
import com.example.appsourciingm.data.repository.BesoinRepository
import com.example.appsourciingm.viewmodel.BesoinViewModel
import com.example.appsourciingm.viewmodel.AppViewModelFactory
import com.example.appsourciingm.ui.theme.AppSourciingMTheme

@Composable
fun BesoinScreen(
    navController: NavController = rememberNavController(),
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current

    if (LocalInspectionMode.current) {
        BesoinScreenContent(
            besoins = listOf(
                Besoin(libelle = "Développeur Kotlin (Preview)", projet = "Projet Mobile", status = Referentiel(id = 1, libelle = "Ouvert"), dateCreation = "2023-10-27"),
                Besoin(libelle = "Expert Compose (Preview)", projet = "App Refonte", status = Referentiel(id = 2, libelle = "En cours"), dateCreation = "2023-10-28")
            ),
            isLoading = false,
            onBackClick = onBackClick,
            navController = navController
        )
    } else {
        val tokenManager = remember { TokenManager(context) }
        val api = remember { RetrofitInstance.getRetrofit(tokenManager).create(BesoinApi::class.java) }
        val repository = remember { BesoinRepository(api) }

        val viewModel: BesoinViewModel = viewModel(
            factory = AppViewModelFactory(repository, tokenManager)
        )

        val besoins by viewModel.besoins.collectAsState()
        val isLoading by viewModel.isLoading.collectAsState()

        BesoinScreenContent(
            besoins = besoins,
            isLoading = isLoading,
            onBackClick = onBackClick,
            navController = navController
        )
    }
}

@Composable
fun BesoinScreenContent(
    besoins: List<Besoin>,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    navController: NavController
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredBesoins = besoins.filter {
        it.libelle.contains(searchQuery, ignoreCase = true) ||
                it.projet.contains(searchQuery, ignoreCase = true)
    }

    AppScaffold(
        title = stringResource(id = R.string.Besoins_title),
        onBackClick = onBackClick,
        currentRoute = "besoins",
        onBottomNavClick = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.startDestinationId)
                launchSingleTop = true
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("besoin_form") },
                containerColor = colorResource(id = R.color.BleuPrimary),
                contentColor = colorResource(id = R.color.White),
                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium))
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(id = R.string.add_button_desc))
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(id = R.color.BackgroundLight))
        ) {
            // Barre de recherche
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(id = R.dimen.padding_medium)),
                placeholder = { Text(text = stringResource(id = R.string.Bare_recherche_besoins)) },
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
            } else if (filteredBesoins.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = stringResource(id = R.string.no_needs_found), color = colorResource(id = R.color.grey))
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(dimensionResource(id = R.dimen.padding_medium)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacer_medium)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredBesoins) { besoin ->
                        BesoinCard(besoin)
                    }
                }
            }
        }
    }
}

@Composable
fun BesoinCard(besoin: Besoin) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                    text = besoin.libelle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.BleuPrimary)
                )
                StatusBadge(besoin.status?.libelle ?: stringResource(id = R.string.status_unknown))
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Business,
                    null,
                    modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_small)),
                    tint = colorResource(id = R.color.grey)
                )
                Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.padding_small)))
                Text(text = besoin.projet, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.rounded_corner_medium)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(id = R.string.date_label, besoin.dateCreation ?: "N/A"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(id = R.color.grey)
                )

                val priorityLabel = besoin.priorite?.libelle ?: "Basse"
                val priorityColor = when(priorityLabel) {
                    "Haute" -> colorResource(id = R.color.error_red)
                    "Moyenne" -> colorResource(id = R.color.warning_yellow)
                    else -> colorResource(id = R.color.success_green)
                }
                Text(
                    text = stringResource(id = R.string.priority_label, priorityLabel),
                    style = MaterialTheme.typography.bodySmall,
                    color = priorityColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val badgeColor = when (status) {
        "Ouvert" -> colorResource(id = R.color.success_green).copy(alpha = 0.1f)
        "En cours" -> colorResource(id = R.color.BleuPrimary).copy(alpha = 0.1f)
        else -> colorResource(id = R.color.light_grey).copy(alpha = 0.3f)
    }
    val textColor = when (status) {
        "Ouvert" -> colorResource(id = R.color.success_green)
        "En cours" -> colorResource(id = R.color.BleuPrimary)
        else -> colorResource(id = R.color.grey)
    }

    Surface(
        color = badgeColor,
        shape = RoundedCornerShape(dimensionResource(id = R.dimen.padding_small))
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(
                horizontal = dimensionResource(id = R.dimen.padding_small),
                vertical = 4.dp
            ),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BesoinScreenPreview() {
    AppSourciingMTheme {
        BesoinScreen()
    }
}
