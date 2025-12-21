package com.duyvv.kmadoc.ui.student.changeinfo

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.duyvv.kmadoc.ui.component.BaseButton
import com.duyvv.kmadoc.ui.component.BaseHeaderView
import com.duyvv.kmadoc.ui.student.edit.EditStudentViewModel

@Composable
fun EditStudentScreen(
    viewModel: EditStudentViewModel,
    onBackClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    // Collect state từ ViewModel
    val code = viewModel.studentCode.collectAsStateWithLifecycle().value
    val name = viewModel.username.collectAsStateWithLifecycle().value
    val birthPlace = viewModel.birthPlace.collectAsStateWithLifecycle().value
    val phone = viewModel.phoneNumber.collectAsStateWithLifecycle().value
    val className = viewModel.className.collectAsStateWithLifecycle().value
    // Logic: 1 = Nam, 0 = Nữ
    val gender = viewModel.gender.collectAsStateWithLifecycle().value
    val isFormValid = viewModel.isFormValid.collectAsStateWithLifecycle(initialValue = false).value

    Scaffold(
        topBar = {
            BaseHeaderView(
                title = "Chỉnh sửa thông tin",
                onClickBack = onBackClick
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState), // Cho phép cuộn nếu bàn phím che
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // 1. Mã Sinh Viên
            SimpleTextField(
                value = code,
                onValueChange = { viewModel.studentCode.value = it },
                label = "Mã sinh viên"
            )

            // 2. Họ và tên
            SimpleTextField(
                value = name,
                onValueChange = { viewModel.username.value = it },
                label = "Họ và tên"
            )

            // 3. Lớp
            SimpleTextField(
                value = className,
                onValueChange = { viewModel.className.value = it },
                label = "Lớp"
            )

            // 4. Nơi sinh
            SimpleTextField(
                value = birthPlace,
                onValueChange = { viewModel.birthPlace.value = it },
                label = "Nơi sinh"
            )

            // 5. Số điện thoại (Bàn phím số)
            SimpleTextField(
                value = phone,
                onValueChange = { viewModel.phoneNumber.value = it },
                label = "Số điện thoại",
                keyboardType = KeyboardType.Phone
            )

            // 6. Giới tính (Radio Button)
            Text(
                text = "Giới tính",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(top = 8.dp)
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                // Nút NAM: Value = 1
                GenderRadioButton(
                    selected = (gender == 1),
                    text = "Nam",
                    onClick = { viewModel.gender.value = 1 }
                )

                Spacer(modifier = Modifier.width(24.dp))

                // Nút NỮ: Value = 0 (hoặc khác 1)
                GenderRadioButton(
                    selected = (gender == 0),
                    text = "Nữ",
                    onClick = { viewModel.gender.value = 0 }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Nút Lưu
            BaseButton(
                text = "Lưu thay đổi",
                onClickButton = { viewModel.updateStudent() },
                enabled = isFormValid,
                modifier = Modifier.height(60.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// --- Các Component con dùng chung ---

@Composable
fun SimpleTextField(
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
fun GenderRadioButton(
    selected: Boolean,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null // onClick được handle bởi Row selectable
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}