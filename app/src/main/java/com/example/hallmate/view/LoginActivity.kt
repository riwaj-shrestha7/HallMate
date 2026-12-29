package com.example.hallmate.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallmate.repo.UserRepoImpl
import com.example.hallmate.viewmodel.UserViewModel

class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            LoginBody()
        }
    }
}

@Composable
fun LoginBody() {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    var visibility by remember { mutableStateOf(true) }

    var selectedRole by remember { mutableStateOf("Customer") }

    val userViewModel = remember { UserViewModel(UserRepoImpl()) }

    val context = LocalContext.current

    val activity = context as? Activity

    val roles = listOf("Customer", "Admin", "Coordinator")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFF111B2E))
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color(0xFF16213A))
                .padding(horizontal = 15.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF5A623))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                "HallMate", style = TextStyle(
                    fontSize = 17.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Text(
            "Welcome back", style = TextStyle(
                fontSize = 24.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 15.dp, top = 30.dp, bottom = 5.dp)
        )

        Text(
            "Log in to book halls and manage events.",
            style = TextStyle(
                fontSize = 14.sp,
                color = Color.Gray,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 15.dp)
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF16213A)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp)
            ) {
                roles.forEach { role ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedRole == role) {
                                Color(0xFF222F4F)
                            } else {
                                Color.Transparent
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(45.dp),
                        onClick = {
                            selectedRole = role
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                role, style = TextStyle(
                                    fontSize = 14.sp,
                                    color = if (selectedRole == role) Color.White else Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        Text(
            "Email", style = TextStyle(
                fontSize = 13.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(start = 15.dp, bottom = 5.dp)
        )

        OutlinedTextField(
            value = email,
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFF1A2440),
                focusedContainerColor = Color(0xFF1A2440),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedIndicatorColor = Color(0xFF6E8BE6),
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(12.dp),
            placeholder = {
                Text("abc@gmail.com")
            },
            onValueChange = {
                email = it
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp)
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            "Password", style = TextStyle(
                fontSize = 13.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(start = 15.dp, bottom = 5.dp)
        )

        OutlinedTextField(
            value = password,
            visualTransformation = if (visibility) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },

            trailingIcon = {
                IconButton(onClick = {
                    visibility = !visibility
                }) {
                    Icon(
                        imageVector = if (visibility) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.Gray
                    )
                }
            },
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFF1A2440),
                focusedContainerColor = Color(0xFF1A2440),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedIndicatorColor = Color(0xFF6E8BE6),
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(12.dp),
            placeholder = {
                Text("*******")
            },
            onValueChange = {
                password = it
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = {
                userViewModel.forgotPassword(email.trim()) { _, message ->
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                }
            }) {
                Text("Forgot password?", color = Color(0xFF6E8BE6))
            }
        }

        ElevatedButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp),
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6E8BE6),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(size = 12.dp),
            onClick = {
                loading = true
                userViewModel.login(email, password) { success, message ->
                    loading = false
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    if (success) {
                        activity?.startActivity(Intent(context, DashboardActivity::class.java))
                        activity?.finish()
                    }
                }
            }) {
            Text(if (loading) "Please wait..." else "Log in")
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("New here?", color = Color.Gray)
            TextButton(onClick = {
                val intent = Intent(context, RegistrationActivity::class.java)
                activity?.startActivity(intent)
            }) {
                Text("Create an account", color = Color(0xFF6E8BE6))
            }
        }

    }

}

@Preview
@Composable
fun LoginPreview() {
    LoginBody()
}
