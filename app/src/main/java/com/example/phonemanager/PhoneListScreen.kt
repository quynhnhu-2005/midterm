package com.example.phonemanager

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.phonemanager.data.PhoneItem
import com.example.phonemanager.until.base64ToBitmap
import com.example.phonemanager.until.uriToBase64

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneListScreen(
    vm: PhoneViewModel,
    onAdd: () -> Unit,
    onLogout: () -> Unit
) {
    val phones by vm.phones.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val currentRole by vm.currentRole.collectAsState()
    val currentUsername by vm.currentUsername.collectAsState()

    LaunchedEffect(Unit) { vm.loadPhones() }

    val c = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Quản lý điện thoại",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (currentRole == "admin") c.primary else c.secondary
                            )
                            Text(
                                text = "$currentUsername (${if (currentRole == "admin") "Quản trị viên" else "Nhân viên"})",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                },
                actions = {
                    // Chỉ admin mới có quyền thêm
                    if (currentRole == "admin") {
                        IconButton(
                            onClick = onAdd,
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = c.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Thêm sản phẩm"
                            )
                        }
                    }
                    TextButton(
                        onClick = onLogout,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = c.error
                        )
                    ) {
                        Text(
                            "Đăng xuất",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = c.surface,
                    titleContentColor = c.onSurface
                )
            )
        }
    ) { inner ->
        Column(Modifier.padding(inner)) {
            if (loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = c.primary
                )
            }

            error?.let {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    color = c.errorContainer.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "Lỗi: $it",
                        color = c.error,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(phones, key = { it.id }) { phone ->
                    PhoneRow(phone, vm, currentRole)
                }
            }
        }
    }
}

@Composable
private fun PhoneRow(phone: PhoneItem, vm: PhoneViewModel, currentRole: String?) {
    var openEdit by remember { mutableStateOf(false) }
    var openDelete by remember { mutableStateOf(false) }
    val c = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = c.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val bmp = phone.image?.let { base64ToBitmap(it) }
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(c.surfaceVariant)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(c.surfaceVariant)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    phone.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = c.onSurface
                )
                Text(
                    "Loại: ${phone.category}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurface.copy(alpha = 0.7f)
                )
                Text(
                    "Giá: ${phone.price}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = c.primary
                )
            }

            // Chỉ admin mới có quyền sửa/xóa
            if (currentRole == "admin") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { openEdit = true },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = c.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Sửa"
                        )
                    }
                    IconButton(
                        onClick = { openDelete = true },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = c.error
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Xóa"
                        )
                    }
                }
            }
        }
    }

    if (openEdit) EditPhoneDialog(phone, vm, onDismiss = { openEdit = false })
    if (openDelete) ConfirmDeleteDialog(
        phoneName = phone.name,
        onConfirm = { vm.deletePhone(phone.id); openDelete = false },
        onDismiss = { openDelete = false }
    )
}

@Composable
private fun EditPhoneDialog(phone: PhoneItem, vm: PhoneViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(TextFieldValue(phone.name)) }
    var category by remember { mutableStateOf(TextFieldValue(phone.category)) }
    var price by remember { mutableStateOf(TextFieldValue(phone.price)) }
    var newImageB64 by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) newImageB64 = uriToBase64(context, uri)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Sửa sản phẩm",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên sản phẩm") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Loại sản phẩm") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Giá") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = { picker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (newImageB64 != null) "Đã chọn hình mới" else "Chọn hình ảnh")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    vm.updatePhone(
                        docId = phone.id,
                        name = name.text.takeIf { it.isNotBlank() && it != phone.name },
                        category = category.text.takeIf { it.isNotBlank() && it != phone.category },
                        price = price.text.takeIf { it.isNotBlank() && it != phone.price },
                        image = newImageB64
                    )
                    onDismiss()
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Hủy")
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun ConfirmDeleteDialog(
    phoneName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text(
                "Xóa sản phẩm",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        },
        text = {
            Text(
                "Bạn có chắc muốn xóa sản phẩm \"$phoneName\"?",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Xóa")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Hủy")
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

