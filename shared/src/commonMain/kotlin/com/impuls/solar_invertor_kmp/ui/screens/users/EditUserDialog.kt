package com.impuls.solar_invertor_kmp.ui.screens.users

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.impuls.solar_invertor_kmp.data.remote.dto.UserDto
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.TopBarIcons
import org.jetbrains.compose.resources.stringResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.btn_save
import solar_invertor_kmp.shared.generated.resources.users_edit_user
import solar_invertor_kmp.shared.generated.resources.users_email
import solar_invertor_kmp.shared.generated.resources.users_is_disabled
import solar_invertor_kmp.shared.generated.resources.users_new_password_optional
import solar_invertor_kmp.shared.generated.resources.users_role
import solar_invertor_kmp.shared.generated.resources.users_username

@Composable
fun EditUserDialog(
    user: UserDto,
    onDismiss: () -> Unit,
    onConfirm: (username: String?, email: String?, password: String?, role: String?, isDisabled: Boolean?) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            EditUserDialogContent(
                user = user,
                onDismiss = onDismiss,
                onConfirm = onConfirm
            )
        }
    }
}

@Composable
fun EditUserDialogContent(
    user: UserDto,
    onDismiss: () -> Unit,
    onConfirm: (username: String?, email: String?, password: String?, role: String?, isDisabled: Boolean?) -> Unit,
    modifier: Modifier = Modifier
) {
    var username by remember { mutableStateOf(user.username) }
    var email by remember { mutableStateOf(user.email) }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(user.role) }
    var isDisabled by remember { mutableStateOf(user.isDisabled) }

    var showRoleDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.users_edit_user),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Text("✕", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(Res.string.users_username)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(Res.string.users_email)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(Res.string.users_new_password_optional)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Role Selector
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = role,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(Res.string.users_role)) },
                trailingIcon = {
                    Icon(
                        imageVector = if (showRoleDropdown) TopBarIcons.ChevronUpIcon else TopBarIcons.ChevronDownIcon,
                        contentDescription = null
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { showRoleDropdown = true }
            )
            DropdownMenu(
                expanded = showRoleDropdown,
                onDismissRequest = { showRoleDropdown = false }
            ) {
                listOf("USER", "ADMIN").forEach { r ->
                    DropdownMenuItem(
                        text = { Text(r) },
                        onClick = {
                            role = r
                            showRoleDropdown = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isDisabled = !isDisabled }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(Res.string.users_is_disabled), style = MaterialTheme.typography.bodyMedium)
            Checkbox(
                checked = isDisabled,
                onCheckedChange = { isDisabled = it },
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                onConfirm(
                    username.takeIf { it != user.username },
                    email.takeIf { it != user.email },
                    password.takeIf { it.isNotBlank() },
                    role.takeIf { it != user.role },
                    isDisabled.takeIf { it != user.isDisabled }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(stringResource(Res.string.btn_save), fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

@Preview
@Composable
fun EditUserDialogPreview() {
    AppTheme {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            EditUserDialogContent(
                user = UserDto(
                    id = "1",
                    username = "Инженер Петров",
                    email = "engineer@solar.ru",
                    role = "ADMIN",
                    isDisabled = false
                ),
                onDismiss = {},
                onConfirm = { _, _, _, _, _ -> }
            )
        }
    }
}
