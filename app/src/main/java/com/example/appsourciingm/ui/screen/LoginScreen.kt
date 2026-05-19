package com.example.appsourciingm.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.appsourciingm.R
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.data.repository.AuthRepository
import com.example.appsourciingm.ui.theme.AppSourciingMTheme
import com.example.appsourciingm.viewmodel.AuthViewModel
import com.example.appsourciingm.viewmodel.LoginUiState

@Composable
fun LoginScreen(
    onLoginSucces: () -> Unit = {},
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val authRepository = remember { AuthRepository() }

    val viewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(authRepository, tokenManager)
    )

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isLoginSuccess) {
        if (uiState.isLoginSuccess) {
            onLoginSucces()
        }
    }

    AppSourciingMTheme {
        LoginScreenContent(
            uiState = uiState,
            onEmailChanged = viewModel::onEmailChanged,
            onPasswordChanged = viewModel::onPasswordChanged,
            onLoginClick = viewModel::login
        )
    }
}

@Composable
fun LoginScreenContent(
    uiState: LoginUiState,
    onEmailChanged: (String) -> Unit = {},
    onPasswordChanged: (String) -> Unit = {},
    onLoginClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(id = R.color.BleuPrimary))
    ) {
        var isPasswordVisible by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxWidth()
                .background(colorResource(id = R.color.BleuPrimary))
                .padding(dimensionResource(id = R.dimen.padding_large)),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(id = R.dimen.logo_size))
                    .clip(CircleShape)
                    .background(colorResource(id = R.color.White))
                    .padding(dimensionResource(id = R.dimen.rounded_corner_medium)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sii_logo),
                    contentDescription = stringResource(id = R.string.sii_logo_desc),
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_medium)))

            Text(
                text = stringResource(id = R.string.app_title),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.White)
                )
            )
            Text(
                text = stringResource(id = R.string.app_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(id = R.color.White).copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
        }

        Surface(
            modifier = Modifier
                .weight(0.65f)
                .fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(
                topStart = dimensionResource(id = R.dimen.rounded_corner_large),
                topEnd = dimensionResource(id = R.dimen.rounded_corner_large)
            ),
            shadowElevation = dimensionResource(id = R.dimen.surface_elevation)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = dimensionResource(id = R.dimen.padding_large),
                        vertical = dimensionResource(id = R.dimen.padding_extra_large)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
            ) {
                OutlinedTextField(
                    value = uiState.email,
                    onValueChange = onEmailChanged,
                    label = { Text(stringResource(id = R.string.label_email)) },
                    placeholder = { Text(stringResource(id = R.string.placeholder_email)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.sii_logo),
                            contentDescription = stringResource(id = R.string.email_icon_desc),
                            tint = Color.Unspecified,
                            modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_small))
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(maxWidth = dimensionResource(id = R.dimen.max_width_input)),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface
                    )
                )

                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChanged,
                    label = { Text(stringResource(id = R.string.label_password)) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = stringResource(id = R.string.lock_icon_desc)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(maxWidth = dimensionResource(id = R.dimen.max_width_input)),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    visualTransformation = if (isPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        val image = if (isPasswordVisible) Icons.Default.Visibility
                        else Icons.Default.VisibilityOff

                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = image,
                                contentDescription = stringResource(id = R.string.password_visibility_desc)
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface
                    )
                )

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_small)))

                Button(
                    onClick = onLoginClick,
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(maxWidth = dimensionResource(id = R.dimen.max_width_button))
                        .height(dimensionResource(id = R.dimen.button_height)),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = colorResource(id = R.color.White)
                    )
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = colorResource(id = R.color.White),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = stringResource(id = R.string.btn_login),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                // Status Message
                uiState.error?.let { status ->
                    Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_small)))
                    Text(
                        text = status,
                        color = colorResource(id = R.color.error_red),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(1.dp))

                Text(
                    text = stringResource(id = R.string.help_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(id = R.string.footer_text),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_small))
                )
            }
        }
    }
}

class AuthViewModelFactory(
    private val repository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository, tokenManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    AppSourciingMTheme {
        LoginScreenContent(
            uiState = LoginUiState()
        )
    }
}
