package com.example.appsourciingm.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.appsourciingm.R
import com.example.appsourciingm.data.Remote.PropositionApi
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.data.model.Propositions
import com.example.appsourciingm.data.model.RetrofitInstance
import com.example.appsourciingm.data.repository.PropositionRepository
import com.example.appsourciingm.ui.theme.AppSourciingMTheme
import com.example.appsourciingm.viewmodel.AppViewModelFactory
import com.example.appsourciingm.viewmodel.PropositionsViewModel

@Composable
fun PropositionsScreen(
    navController: NavController = rememberNavController(),
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current

    if (LocalInspectionMode.current) {
        PropositionsScreenContent(
            propositions = emptyList(),
            isLoading = false,
            onBackClick = onBackClick,
            navController = navController
        )
    } else {
        val tokenManager = remember { TokenManager(context) }
        val api = remember { RetrofitInstance.getRetrofit(tokenManager).create(PropositionApi::class.java) }
        val repository = remember { PropositionRepository(api, tokenManager) }

        val viewModel: PropositionsViewModel = viewModel(
            factory = AppViewModelFactory(repository, tokenManager)
        )

        PropositionsScreenContent(
            propositions = viewModel.propositions,
            isLoading = viewModel.loading,
            onBackClick = onBackClick,
            navController = navController
        )
    }
}

@Composable
fun PropositionsScreenContent(
    propositions: List<Propositions>,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    navController: NavController
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = propositions.filter {
        it.candidatName?.contains(searchQuery, ignoreCase = true) == true ||
        it.besoinLibelle?.contains(searchQuery, ignoreCase = true) == true
    }

    AppScaffold(
        title = "Propositions",
        onBackClick = onBackClick,
        currentRoute = "props",
        onBottomNavClick = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.startDestinationId)
                launchSingleTop = true
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(id = R.color.BackgroundLight))
        ) {
            // Barre de recherche (Même design que Besoins)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(id = R.dimen.padding_medium)),
                placeholder = { Text(text = "Rechercher une proposition...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colorResource(id = R.color.BleuPrimary))
                }
            } else if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Aucune proposition trouvée", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(dimensionResource(id = R.dimen.padding_medium)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacer_medium)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredList) { prop ->
                        PropositionCardDesign(prop)
                    }
                }
            }
        }
    }
}

@Composable
fun PropositionCardDesign(p: Propositions) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(id = R.dimen.rounded_corner_medium)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium))) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = p.candidatName ?: "Candidat inconnu",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.BleuPrimary)
                )
                StatusBadgePropalDesign(p.statutQualif)
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Description,
                    null,
                    modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_small)),
                    tint = Color.Gray
                )
                Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.padding_small)))
                Text(text = p.besoinLibelle ?: "Besoin non spécifié", style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.rounded_corner_medium)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InfoItemPropalDesign("📅", p.dateProposition)
                InfoItemPropalDesign("⏱", p.delaiReponse)
                InfoItemPropalDesign("🚀", p.dateDemarrage)
            }
        }
    }
}

@Composable
fun InfoItemPropalDesign(icon: String, value: String?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = icon, modifier = Modifier.size(16.dp))
        Text(
            text = value ?: "-",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = 4.dp),
            color = Color.Gray
        )
    }
}

@Composable
fun StatusBadgePropalDesign(status: String?) {
    val (bg, txt) = when (status?.uppercase()) {
        "PLANIFIE" -> colorResource(id = R.color.warning_yellow) to colorResource(id = R.color.warning_yellow)
        "ATTENTE" -> colorResource(id = R.color.BleuPrimary) to colorResource(id = R.color.BleuPrimary)
        "VALIDE" -> colorResource(id = R.color.success_green) to colorResource(id = R.color.success_green)
        else -> Color.Gray to Color.Gray
    }

    Surface(
        color = bg.copy(alpha = 0.1f),
        shape = RoundedCornerShape(dimensionResource(id = R.dimen.padding_small))
    ) {
        Text(
            text = status ?: "Inconnu",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = txt,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PropositionsPreview() {
    AppSourciingMTheme {
        PropositionsScreen()
    }
}
