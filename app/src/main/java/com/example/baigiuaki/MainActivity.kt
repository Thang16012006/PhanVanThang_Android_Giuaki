package com.example.baigiuaki

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Khởi tạo Firebase
        com.google.firebase.FirebaseApp.initializeApp(this)
        val viewModel: MainViewModel by viewModels()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF5F5F5) // Màu nền xám nhạt cho sạch
                ) {
                    val currentUser by viewModel.currentUser
                    if (currentUser == null) {
                        LoginScreen(viewModel)
                    } else {
                        MainAdminUserScreen(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: MainViewModel) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color(0xFF1976D2)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("HỆ THỐNG QUẢN TRỊ", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = user,
            onValueChange = { user = it },
            label = { Text("Tài khoản") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.medium
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = pass,
            onValueChange = { pass = it },
            label = { Text("Mật khẩu") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.medium
        )

        Button(
            onClick = {
                viewModel.login(user, pass) { success ->
                    if (!success) Toast.makeText(context, "Sai tài khoản!", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp).height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("ĐĂNG NHẬP", fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAdminUserScreen(viewModel: MainViewModel) {
    val users by viewModel.users.collectAsState()
    val loggedInUser = viewModel.currentUser.value
    val isAdmin = loggedInUser?.role == "admin"
    val context = LocalContext.current

    var showDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserAccount?>(null) }
    var newUsername by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var newRole by remember { mutableStateOf("user") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingUser == null) "Thêm người dùng" else "Sửa thông tin", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = newUsername, onValueChange = { newUsername = it }, label = { Text("Tên đăng nhập") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = newPassword, onValueChange = { newPassword = it }, label = { Text("Mật khẩu") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = newRole, onValueChange = { newRole = it }, label = { Text("Quyền (admin/user)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newUsername.isNotEmpty() && newPassword.isNotEmpty()) {
                        if (editingUser == null) {
                            viewModel.addUser(UserAccount("", newUsername, newPassword, newRole))
                        } else {
                            viewModel.updateUser(editingUser!!.copy(username = newUsername, password = newPassword, role = newRole))
                        }
                        showDialog = false
                    }
                }) { Text("Lưu") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Hủy") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chào, ${loggedInUser?.username}", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1976D2)),
                actions = {
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingUser = null; newUsername = ""; newPassword = ""; newRole = "user"; showDialog = true
                    },
                    containerColor = Color(0xFF1976D2),
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(top = 8.dp)) {
            items(users) { user ->
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = if (user.role == "admin") Color(0xFFD32F2F) else Color(0xFF1976D2)
                            )
                        },
                        headlineContent = { Text(user.username, fontWeight = FontWeight.Bold) },
                        supportingContent = {
                            val roleColor = if (user.role == "admin") Color(0xFFD32F2F) else Color(0xFF388E3C)
                            Text("Quyền: ${user.role}", color = roleColor, fontWeight = FontWeight.Medium)
                        },
                        trailingContent = {
                            if (isAdmin) {
                                Row {
                                    IconButton(onClick = {
                                        editingUser = user; newUsername = user.username; newPassword = user.password; newRole = user.role; showDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF1976D2))
                                    }
                                    IconButton(onClick = { viewModel.deleteUser(user.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFD32F2F))
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}