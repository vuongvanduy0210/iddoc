package com.duyvv.kmadoc.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import com.duyvv.kmadoc.R
import com.duyvv.kmadoc.base.BaseNonBindingFragment
import com.duyvv.kmadoc.base.mvi.MviEffect
import com.duyvv.kmadoc.data.model.Student
import com.duyvv.kmadoc.ui.student.changeinfo.EditStudentFragment
import com.duyvv.kmadoc.util.DateTimeExt
import com.duyvv.kmadoc.util.SharePreferenceExt
import dagger.hilt.android.AndroidEntryPoint
import es.dmoral.toasty.Toasty

@AndroidEntryPoint
class StudentDetailFragment :
    BaseNonBindingFragment<StudentDetailViewModel>() {
    override val viewModel: StudentDetailViewModel by viewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        // 1. Lấy dữ liệu ban đầu từ arguments
        arguments?.let {
            val studentArg = it.getSerializable(ARG_STUDENT) as? Student
            if (studentArg != null) {
                // Set dữ liệu ban đầu để hiển thị ngay
                viewModel.setInitialData(studentArg)
            }
        }
        viewModel.checkLockStatus()

        // 2. Lắng nghe tín hiệu từ màn Edit trả về
        findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<Boolean>(
            EditStudentFragment.KEY_REFRESH_DETAIL
        )
            ?.observe(viewLifecycleOwner) { shouldRefresh ->
                if (shouldRefresh) {
                    // Nếu có tín hiệu reload, gọi API lấy lại dữ liệu mới nhất
                    viewModel.studentState.value?.studentId?.let { id ->
                        viewModel.getStudentDetail(id)
                    }
                }
            }

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val studentState = viewModel.studentState.collectAsStateWithLifecycle().value
                val lockStatus by viewModel.studentLockStatus.collectAsStateWithLifecycle()
                studentState?.let { data ->
                    StudentDetailScreen(
                        student = data,
                        isLock = lockStatus,
                        onBackClick = { findNavController().navigateUp() },
                        onEditClick = { navigateToEdit(data) },
                        onLockClick = { viewModel.updateLockStatus(data.studentId, true) },
                        onUnlockClick = { viewModel.updateLockStatus(data.studentId, false) }
                    )
                }
            }
        }
    }

    override fun handleEffect(effect: MviEffect) {
        when (effect) {
            is StudentDetailEffect.UpdateLockStatusSuccess -> {
                Toasty.success(requireContext(), "Cập nhật trạng thái khóa thành công").show()
                viewModel.checkLockStatus()
            }
        }
    }

    private fun navigateToEdit(student: Student) {
        val bundle = Bundle().apply { putSerializable(ARG_STUDENT, student) }
        findNavController().navigate(R.id.editStudentFragment, bundle)
    }

    companion object {
        const val ARG_STUDENT = "arg_student"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailScreen(
    student: Student,
    isLock: Boolean?,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onLockClick: () -> Unit,   // [MỚI]
    onUnlockClick: () -> Unit  // [MỚI]
) {
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // Background Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color(0xFF2575FC), Color(0xFF6A11CB))
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(top = 100.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(130.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(4.dp)
                ) {
                    ModernAvatar(name = student.username, size = 122)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tên và MSV
                Text(
                    text = student.username,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = student.studentCode,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Info List
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    shadowElevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "Hồ sơ cá nhân",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        ModernInfoRow(Icons.Default.Badge, "Mã sinh viên", student.studentCode)
                        MyDivider()
                        ModernInfoRow(Icons.Default.AccountCircle, "Họ và tên", student.username)
                        MyDivider()
                        ModernInfoRow(Icons.Default.Home, "Lớp", student.className)
                        MyDivider()
                        ModernInfoRow(
                            Icons.Default.Face,
                            "Giới tính",
                            if (student.gender == 1) "Nam" else "Nữ"
                        )
                        MyDivider()
                        ModernInfoRow(Icons.Default.Email, "Email", student.email)
                        MyDivider()
                        ModernInfoRow(Icons.Default.Call, "Số điện thoại", student.phoneNumber)
                        MyDivider()
                        ModernInfoRow(Icons.Default.LocationOn, "Nơi sinh", student.birthPlace)
                        MyDivider()
                        ModernInfoRow(
                            Icons.Default.CalendarToday,
                            "Ngày tạo",
                            DateTimeExt.convertToDate(student.createdAt)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                if (isLock != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (!isLock) {
                            Button(
                                onClick = onLockClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Khóa tài khoản")
                            }
                        } else {
                            Button(
                                onClick = onUnlockClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF4CAF50
                                    )
                                ), // Màu xanh lá
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.LockOpen, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Mở khóa")
                            }
                        }
                    }
                }


                Spacer(modifier = Modifier.height(20.dp))
            }

            // Nút Back (Góc trái trên)
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 40.dp, start = 16.dp)
                    .statusBarsPadding()
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }

            // Nút Edit (Góc phải trên)
            IconButton(
                onClick = onEditClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 40.dp, end = 16.dp)
                    .statusBarsPadding()
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
            }
        }
    }
}

@Composable
fun MyDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    )
}

@Composable
fun ModernInfoRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value.ifEmpty { "N/A" },
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}