package com.duyvv.kmadoc.ui.changeuserinfo.changeinfo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.duyvv.kmadoc.R
import com.duyvv.kmadoc.ui.component.BaseButton
import com.duyvv.kmadoc.ui.component.BaseHeaderView
import com.duyvv.kmadoc.ui.component.BaseInputTextFiled
import com.duyvv.kmadoc.util.SharePreferenceExt

@Composable
fun ChangeInfoScreen(
    modifier: Modifier = Modifier,
    viewModel: ChangeInfoViewModel,
    onClickBack: () -> Unit,
    onClickUpdateInfo: () -> Unit
) {
    val scrollState = rememberScrollState()

    // Collect Data
    val userInfo = viewModel.userInfo.collectAsStateWithLifecycle().value
    val userName = viewModel.userName.collectAsStateWithLifecycle().value
    val isValid = viewModel.isFormValid.collectAsStateWithLifecycle(false).value

    // Student fields
    val birthPlace = viewModel.birthPlace.collectAsStateWithLifecycle().value
    val phone = viewModel.phoneNumber.collectAsStateWithLifecycle().value
    val className = viewModel.className.collectAsStateWithLifecycle().value
    val gender = viewModel.gender.collectAsStateWithLifecycle().value

    val isAdmin = SharePreferenceExt.isAdminAccount

    Box {
        BaseHeaderView(
            modifier = modifier.align(Alignment.TopCenter),
            "Thông tin cá nhân",
            onClickBack = onClickBack
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp) // Giảm padding horizontal chút cho thoáng
            .padding(top = 100.dp)
            .verticalScroll(scrollState), // Cho phép cuộn khi form dài
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // 1. Mã SV / Email
        if (isAdmin) {
            BaseInputTextFiled(
                hint = "Email",
                value = userInfo,
                onValueChange = { viewModel.updateUserInfo(it) },
                singleLine = true,
                startIconRes = R.drawable.ic_mail
            )
        } else {
            // Dùng Style Outlined cho Student để đồng bộ form dài
            InfoTextField(
                value = userInfo,
                onValueChange = { viewModel.updateUserInfo(it) },
                label = "Mã sinh viên"
            )
        }
        Spacer(Modifier.height(16.dp))

        // 2. Họ tên
        if (isAdmin) {
            BaseInputTextFiled(
                hint = "Họ và tên",
                value = userName,
                onValueChange = { viewModel.updateUserName(it) },
                singleLine = true,
                startIconRes = R.drawable.ic_user_name
            )
        } else {
            InfoTextField(
                value = userName,
                onValueChange = { viewModel.updateUserName(it) },
                label = "Họ và tên"
            )
        }

        // --- CÁC TRƯỜNG MỚI CỦA SINH VIÊN ---
        if (!isAdmin) {
            Spacer(Modifier.height(16.dp))
            InfoTextField(
                value = className,
                onValueChange = { viewModel.className.value = it },
                label = "Lớp"
            )

            Spacer(Modifier.height(16.dp))
            InfoTextField(
                value = birthPlace,
                onValueChange = { viewModel.birthPlace.value = it },
                label = "Nơi sinh"
            )

            Spacer(Modifier.height(16.dp))
            InfoTextField(
                value = phone,
                onValueChange = { viewModel.phoneNumber.value = it },
                label = "Số điện thoại",
                keyboardType = KeyboardType.Phone
            )

            Spacer(Modifier.height(16.dp))
            // Gender
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Giới tính:",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                Spacer(Modifier.width(16.dp))
                InfoRadioButton(selected = gender == 1, text = "Nam") { viewModel.gender.value = 1 }
                Spacer(Modifier.width(16.dp))
                InfoRadioButton(selected = gender == 0, text = "Nữ") { viewModel.gender.value = 0 }
            }
        }

        Spacer(Modifier.height(32.dp))

        // Nút Cập nhật
        BaseButton(
            modifier = modifier.height(56.dp), // Height chuẩn Material
            text = "Cập nhật thông tin",
            onClickButton = onClickUpdateInfo,
            enabled = isValid
        )

        Spacer(Modifier.height(32.dp))
    }
}

// -- Components nội bộ cho màn hình này --

@Composable
fun InfoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = MaterialTheme.shapes.medium
    )
}

@Composable
fun InfoRadioButton(selected: Boolean, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(4.dp))
        Text(text)
    }
}