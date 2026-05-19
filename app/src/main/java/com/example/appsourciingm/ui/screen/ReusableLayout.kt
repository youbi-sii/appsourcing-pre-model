package com.example.appsourciingm.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.appsourciingm.R
import com.example.appsourciingm.data.model.BottomNavItem
import com.example.appsourciingm.ui.theme.AppSourciingMTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,
    onBackClick: (() -> Unit)? = null,
    currentRoute: String? = null,
    onBottomNavClick: ((String) -> Unit)? = null,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {

    val bottomNavItems = listOf(
        BottomNavItem(
            route = "home",
            label = "Accueil",
            icon = Icons.Outlined.Home
        ),
        BottomNavItem(
            route = "besoins",
            label = "Besoins",
            icon = Icons.AutoMirrored.Outlined.List
        ),
        BottomNavItem(
            route = "candidats",
            label = "Candidats",
            icon = Icons.Outlined.Person
        ),
        BottomNavItem(
            route = "props",
            label = "Props",
            icon = Icons.Outlined.Description
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorResource(id = R.color.BleuPrimary),
                    titleContentColor = colorResource(id = R.color.white),
                    navigationIconContentColor = colorResource(id = R.color.white),
                    actionIconContentColor = colorResource(id = R.color.white)
                ),
                title = { Text(text = title) },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = {
                    Image(
                        painter = painterResource(id = R.drawable.sii_logo),
                        contentDescription = stringResource(id = R.string.sii_logo_desc),
                        modifier = Modifier.size(dimensionResource(id = R.dimen.logo_size_toolbar))
                    )
                }
            )
        },
        bottomBar = {

            if (currentRoute != null && onBottomNavClick != null) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { onBottomNavClick(item.route) },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        },
        floatingActionButton = floatingActionButton
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding)) {
            content()
        }
    }
}

@Composable
fun LabelText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = colorResource(id = R.color.BleuPrimary).copy(alpha = 0.8f),
        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun AppScaffoldPreview() {
    AppSourciingMTheme {
        AppScaffold(
            title = "Preview Title",
            onBackClick = {},
            currentRoute = "home",
            onBottomNavClick = {},
        ) {
            Text(" Content")
        }
    }
}
