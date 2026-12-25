package com.example.hallmate.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallmate.model.UserModel
import com.example.hallmate.repo.UserRepoImpl
import com.example.hallmate.viewmodel.UserViewModel

private val BgDark = Color(0xFF10192B)
private val HeaderBg = Color(0xFF16213A)
private val FieldBg = Color(0xFF19223B)
private val FieldBorder = Color(0xFF263354)
private val TextPrimary = Color(0xFFFFFFFF)
private val TextMuted = Color(0xFF7C8AB0)
private val Accent = Color(0xFF6B8CEB)
private val BrandOrange = Color(0xFFF5A623)

class RegistrationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RegistrationBody()
        }
    }
}

@Composable
fun RegistrationBody() {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordHidden by remember { mutableStateOf(true) }
    var confirmPasswordHidden by remember { mutableStateOf(true) }

    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    val context = LocalContext.current
    val activity = context as? Activity

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    fun onCreateAccount() {
        when {
            fullName.isBlank() || email.isBlank() || phone.isBlank() ||
                    password.isBlank() || confirmPassword.isBlank() ->
                toast("Please fill in all fields")

            password != confirmPassword ->
                toast("Passwords do not match")

            else -> {
                val parts = fullName.trim().split(Regex("\\s+"), limit = 2)
                val first = parts.first()
                val last = parts.getOrElse(1) { "" }

                userViewModel.register(email.trim(), password) { success, message, userId ->
                    if (success && userId != null) {
                        val model = UserModel(
                            id = userId,
                            email = email.trim(),
                            firstName = first,
                            lName = last,
                            phone = phone.trim()
                        )
                        userViewModel.addUserToDatabase(userId, model) { ok, msg ->
                            if (ok) {
                                toast("Account created successfully")
                                activity?.finish()
                            } else {
                                toast(msg)
                            }
                        }
                    } else {
                        toast(message)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        // ---------- Top Bar ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderBg)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BrandOrange)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "HallMate",
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // ---------- Form Content ----------
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            Text(
                "Create your account",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Book a hall in a few minutes.",
                color = TextMuted,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(20.dp))

            LabeledField(
                label = "Full name",
                value = fullName,
                onValueChange = { fullName = it },
                placeholder = "Ram Sharma",
                keyboardType = KeyboardType.Text
            )
            LabeledField(
                label = "Email",
                value = email,
                onValueChange = { email = it },
                placeholder = "ram.sharma@email.com",
                keyboardType = KeyboardType.Email
            )
            LabeledField(
                label = "Phone",
                value = phone,
                onValueChange = { phone = it },
                placeholder = "98XXXXXXXX",
                keyboardType = KeyboardType.Phone
            )
            LabeledField(
                label = "Password",
                value = password,
                onValueChange = { password = it },
                placeholder = "••••••••",
                keyboardType = KeyboardType.Password,
                isPassword = true,
                hidden = passwordHidden,
                onToggleHidden = { passwordHidden = !passwordHidden }
            )
            LabeledField(
                label = "Confirm password",
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                placeholder = "••••••••",
                keyboardType = KeyboardType.Password,
                isPassword = true,
                hidden = confirmPasswordHidden,
                onToggleHidden = { confirmPasswordHidden = !confirmPasswordHidden }
            )
        }

        // ---------- Bottom Actions ----------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { onCreateAccount() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor = TextPrimary
                )
            ) {
                Text("Create account", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextMuted)) { append("Already registered? ") }
                    withStyle(SpanStyle(color = Accent, fontWeight = FontWeight.SemiBold)) {
                        append("Log in")
                    }
                },
                fontSize = 13.sp,
                modifier = Modifier.clickable {
                    val intent = Intent(context, LoginActivity::class.java)
                    activity?.startActivity(intent)
                    activity?.finish()
                }
            )
        }
    }
}

@Composable
private fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    isPassword: Boolean = false,
    hidden: Boolean = false,
    onToggleHidden: () -> Unit = {}
) {
    Text(
        label,
        color = TextPrimary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 6.dp)
    )
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        placeholder = { Text(placeholder, color = TextMuted) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword && hidden) PasswordVisualTransformation()
        else VisualTransformation.None,
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = onToggleHidden) {
                    Icon(
                        imageVector = if (hidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (hidden) "Show password" else "Hide password",
                        tint = TextMuted
                    )
                }
            }
        } else null,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = FieldBg,
            unfocusedContainerColor = FieldBg,
            focusedIndicatorColor = Accent,
            unfocusedIndicatorColor = FieldBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = Accent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun RegistrationPreview() {
    RegistrationBody()
}
