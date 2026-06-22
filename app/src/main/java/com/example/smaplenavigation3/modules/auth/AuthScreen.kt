package com.example.smaplenavigation3.modules.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.dropUnlessResumed
import com.example.smaplenavigation3.utils.rememberFlowWithLifecycle
import com.example.smaplenavigation3.modules.analytics.AnalyticManager

@Composable
fun AuthChoiceScreen(
    onSignInClicked: () -> Unit,
    onRegisterClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = "Авторизація",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Оберіть дію",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = dropUnlessResumed {
                AnalyticManager.trackEvent("auth_choice_sign_in_click")
                onSignInClicked()
            },
        ) {
            Text("Увійти")
        }
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = dropUnlessResumed {
                AnalyticManager.trackEvent("auth_choice_register_click")
                onRegisterClicked()
            },
        ) {
            Text("Зареєструватись")
        }
    }
}

@Composable
fun AuthSignInScreen(
    onSignedIn: () -> Unit,
    onForgotPasswordClicked: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val effects = rememberFlowWithLifecycle(viewModel.viewEffect)
    
    LaunchedEffect(effects) {
        effects.collect { effect ->
            when (effect) {
                AuthViewEffect.SignedIn -> onSignedIn()
            }
        }
    }

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = "Увійти",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = email,
            onValueChange = { email = it },
            label = { Text("Пошта") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = dropUnlessResumed {
                AnalyticManager.trackEvent("auth_sign_in_submit_click")
                viewModel.signIn()
            },
        ) {
            Text("OK")
        }
        TextButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = dropUnlessResumed {
                AnalyticManager.trackEvent("auth_forgot_password_click")
                onForgotPasswordClicked()
            },
        ) {
            Text("Забули пароль?")
        }
    }
}

@Composable
fun AuthForgotPasswordScreen(
    onSubmitted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var email by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = "Забули пароль",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Введіть адресу пошти для відновлення",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = email,
            onValueChange = { email = it },
            label = { Text("Пошта") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = dropUnlessResumed {
                AnalyticManager.trackEvent("auth_forgot_password_submit_click")
                onSubmitted()
            },
        ) {
            Text("OK")
        }
    }
}

@Composable
fun AuthRegisterScreen(
    onRegistered: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = "Реєстрація",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = email,
            onValueChange = { email = it },
            label = { Text("Пошта") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = dropUnlessResumed {
                AnalyticManager.trackEvent("auth_register_submit_click")
                onRegistered()
            },
        ) {
            Text("OK")
        }
    }
}

@Composable
fun AuthConfirmEmailScreen(
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val effects = rememberFlowWithLifecycle(viewModel.viewEffect)

    LaunchedEffect(effects) {
        effects.collect { effect ->
            when (effect) {
                AuthViewEffect.SignedIn -> onConfirmed()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = "Підтвердіть пошту",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Ми надіслали лист з підтвердженням. Натисніть OK, щоб завершити реєстрацію.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = dropUnlessResumed {
                AnalyticManager.trackEvent("auth_confirm_email_submit_click")
                viewModel.signIn()
            },
        ) {
            Text("OK")
        }
    }
}
