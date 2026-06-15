package com.ims.app.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.app.ui.theme.*
import com.ims.app.viewmodel.AuthViewModel
import com.ims.app.viewmodel.LoginState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    authViewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onSignUpSuccess: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("") }
    var roleExpanded by remember { mutableStateOf(false) }
    val roles = listOf("Admin", "Student", "Faculty")
    val loginState by authViewModel.loginState.collectAsState()
    var passwordError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success) onSignUpSuccess()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Surface(shape = RoundedCornerShape(12.dp), color = IMSCyanLight, modifier = Modifier.fillMaxWidth()) {
            Text("IMS", fontSize = 32.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Surface(shape = RoundedCornerShape(12.dp), color = IMSPurple, modifier = Modifier.fillMaxWidth()) {
            Text("SIGN-UP", fontSize = 24.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(12.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Name:", fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(value = name, onValueChange = { name = it },
            placeholder = { Text("E.g. - John Doe") },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)

        Spacer(modifier = Modifier.height(12.dp))

        Text("Role:", fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(4.dp))
        ExposedDropdownMenuBox(expanded = roleExpanded, onExpandedChange = { roleExpanded = it }) {
            OutlinedTextField(value = selectedRole, onValueChange = {}, readOnly = true,
                placeholder = { Text("E.g. - Student") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(8.dp))
            ExposedDropdownMenu(expanded = roleExpanded, onDismissRequest = { roleExpanded = false }) {
                roles.forEach { role ->
                    DropdownMenuItem(text = { Text(role) }, onClick = { selectedRole = role; roleExpanded = false })
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Password:", fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(value = password, onValueChange = { password = it; passwordError = null },
            placeholder = { Text("E.g. - jfejgrfr") }, visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)

        Spacer(modifier = Modifier.height(12.dp))

        Text("Confirm Password:", fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it; passwordError = null },
            placeholder = { Text("E.g. - kfgjejkhr") }, visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)

        Spacer(modifier = Modifier.height(12.dp))

        Text("E-mail:", fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(value = email, onValueChange = { email = it },
            placeholder = { Text("E.g. - John.Doe@gmail.com") },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)

        Spacer(modifier = Modifier.height(16.dp))

        if (passwordError != null) {
            Text(passwordError!!, color = IMSRed, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
        }
        if (loginState is LoginState.Error) {
            Text((loginState as LoginState.Error).message, color = IMSRed, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
        }

        Button(
            onClick = {
                if (password != confirmPassword) {
                    passwordError = "Passwords do not match"
                } else {
                    authViewModel.resetState()
                    authViewModel.register(name, email, password, selectedRole)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = IMSOrange),
            shape = RoundedCornerShape(8.dp),
            enabled = name.isNotBlank() && email.isNotBlank() && password.isNotBlank() && confirmPassword.isNotBlank() && selectedRole.isNotBlank()
        ) {
            Text("SUBMIT", fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row {
            Text("Already have an account? ")
            Text("Login", color = Color.Blue, textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { onNavigateToLogin() })
        }
    }
}
