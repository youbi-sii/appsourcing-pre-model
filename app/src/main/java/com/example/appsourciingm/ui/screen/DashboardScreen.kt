package com.example.appsourciingm.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.appsourciingm.R
import com.example.appsourciingm.data.Remote.DashboardApi
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.data.model.RetrofitInstance
import com.example.appsourciingm.ui.theme.AppSourciingMTheme
import com.example.appsourciingm.viewmodel.AppViewModelFactory
import com.example.appsourciingm.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val api = remember { RetrofitInstance.getRetrofit(tokenManager).create(DashboardApi::class.java) }
    
    val viewModel: DashboardViewModel = viewModel(
        factory = AppViewModelFactory(api, tokenManager)
    )

    LaunchedEffect(Unit) {
        val token = tokenManager.getToken() ?: ""
        viewModel.loadDashboardData(token)
    }

    AppScaffold(
        title = stringResource(id = R.string.dashboard_title),
        currentRoute = "home",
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
            // Header modernisé avec dégradé
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colorResource(id = R.color.BleuPrimary),
                                colorResource(id = R.color.BleuSecondary)
                            )
                        )
                    )
                    .padding(
                        top = dimensionResource(id = R.dimen.padding_medium),
                        start = dimensionResource(id = R.dimen.padding_medium),
                        end = dimensionResource(id = R.dimen.padding_medium),
                        bottom = 40.dp
                    )
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = colorResource(id = R.color.White),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.sii_logo),
                                    contentDescription = null,
                                    modifier = Modifier.padding(8.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(id = R.string.app_title),
                                    color = colorResource(id = R.color.White),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Sourcing & Recruitment",
                                    color = colorResource(id = R.color.White).copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        Row {
                            BadgedBox(badge = { Badge { Text("3") } }) {
                                IconButton(onClick = { /* Notifications */ }) {
                                    Icon(Icons.Default.Notifications, null, tint = Color.White)
                                }
                            }
                            IconButton(onClick = { /* Logout */ }) {
                                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color.White)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Text(
                        text = stringResource(id = R.string.welcome_message),
                        color = colorResource(id = R.color.White),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(id = R.string.user_role_rh),
                        color = colorResource(id = R.color.White).copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Stats en relief
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModernStatCard(modifier = Modifier.weight(1f), count = viewModel.besoinCount.value.toString(), label = stringResource(id = R.string.nav_needs))
                        ModernStatCard(modifier = Modifier.weight(1f), count = viewModel.candidatCount.value.toString(), label = stringResource(id = R.string.nav_candidates))
                        ModernStatCard(modifier = Modifier.weight(1f), count = viewModel.propositionsCount.value.toString(), label = "PROPS")
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = stringResource(id = R.string.label_quick_actions),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(modifier = Modifier.width(40.dp).height(3.dp).background(colorResource(id = R.color.BleuPrimary), RoundedCornerShape(2.dp)))
                    }
                }
                
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ModernQuickActionCard(
                            modifier = Modifier.weight(1f),
                            title = stringResource(id = R.string.nav_needs),
                            subtitle = stringResource(id = R.string.label_needs_subtitle, viewModel.besoinCount.value),
                            icon = Icons.Default.ListAlt,
                            color = colorResource(id = R.color.BleuPrimary),
                            onClick = { navController.navigate("besoins") }
                        )
                        ModernQuickActionCard(
                            modifier = Modifier.weight(1f),
                            title = stringResource(id = R.string.nav_candidates),
                            subtitle = stringResource(id = R.string.label_candidates_subtitle, viewModel.candidatCount.value),
                            icon = Icons.Default.Person,
                            color = colorResource(id = R.color.success_green),
                            onClick = { navController.navigate("candidats") }
                        )
                    }
                }
                
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ModernQuickActionCard(
                            modifier = Modifier.weight(1f),
                            title = stringResource(id = R.string.nav_proposals),
                            subtitle = stringResource(id = R.string.label_props_subtitle, viewModel.propositionsCount.value),
                            icon = Icons.Default.Description,
                            color = Color(0xFF7B1FA2),
                            onClick = { navController.navigate("props") }
                        )
                        ModernQuickActionCard(
                            modifier = Modifier.weight(1f),
                            title = stringResource(id = R.string.scanner_cv_title),
                            subtitle = stringResource(id = R.string.label_scanner_subtitle),
                            icon = Icons.Default.QrCodeScanner,
                            color = colorResource(id = R.color.warning_yellow),
                            onClick = { navController.navigate("scanning") }
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = stringResource(id = R.string.label_recent_activity),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Box(modifier = Modifier.width(40.dp).height(3.dp).background(colorResource(id = R.color.BleuPrimary), RoundedCornerShape(2.dp)))
                        }
                        Text(text = "Voir tout", color = colorResource(id = R.color.BleuPrimary), style = MaterialTheme.typography.labelMedium)
                    }
                }

                items(listOf("Ali Bennani", "Sara El Amrani", "Dev Java Senior")) { name ->
                    ModernActivityItem(name)
                }
            }
        }
    }
}

@Composable
fun ModernStatCard(modifier: Modifier, count: String, label: String) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.15f),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = count, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text(text = label.uppercase(), color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}

@Composable
fun ModernQuickActionCard(
    modifier: Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                color = color.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(26.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
            Text(text = subtitle, color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
fun ModernActivityItem(name: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colorResource(id = R.color.BleuPrimary).copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.split(" ").mapNotNull { it.firstOrNull() }.joinToString("").uppercase(),
                    color = colorResource(id = R.color.BleuPrimary),
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Text(text = stringResource(id = R.string.label_last_update), color = Color.Gray, fontSize = 12.sp)
            }
            
            Surface(
                color = colorResource(id = R.color.success_green).copy(alpha = 0.1f),
                shape = CircleShape
            ) {
                Text(
                    text = stringResource(id = R.string.label_in_progress),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = colorResource(id = R.color.success_green),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ModernDashboardPreview() {
    AppSourciingMTheme {
        DashboardScreen()
    }
}
