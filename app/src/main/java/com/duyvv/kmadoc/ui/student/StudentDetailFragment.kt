package com.duyvv.kmadoc.ui.student

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.duyvv.kmadoc.data.model.Student
import com.duyvv.kmadoc.util.DateTimeExt
import com.duyvv.kmadoc.util.nonAimClickable
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentDetailFragment : Fragment() {
    // ... (Giữ nguyên phần code khởi tạo Fragment như cũ)
    private var student: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            student = it.getSerializable(ARG_STUDENT) as? Student
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                student?.let { data ->
                    StudentDetailScreen(
                        student = data,
                        onBackClick = {
                            Log.d("TAG", "onCreateView: ádfadfasdfwwqwe")
                            findNavController().navigateUp()
                        }
                    )
                }
            }
        }
    }

    companion object {
        const val ARG_STUDENT = "arg_student"
        fun newInstance(student: Student) = StudentDetailFragment().apply {
            arguments = Bundle().apply { putSerializable(ARG_STUDENT, student) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailScreen(
    student: Student,
    onBackClick: () -> Unit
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
                    .padding(top = 100.dp), // Để chừa chỗ cho background
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Avatar nằm đè lên ranh giới
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(130.dp)
                        .clip(CircleShape)
                        .background(Color.White) // Viền trắng
                        .padding(4.dp) // Độ dày viền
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

                // Container thông tin chi tiết
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "Hồ sơ cá nhân",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        ModernInfoRow(
                            icon = Icons.Default.Badge,
                            label = "Mã sinh viên",
                            value = student.studentCode
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        )

                        ModernInfoRow(
                            icon = Icons.Default.AccountCircle,
                            label = "Tài khoản",
                            value = student.username
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        )

                        ModernInfoRow(
                            icon = Icons.Default.CalendarToday,
                            label = "Ngày tạo",
                            value = DateTimeExt.convertToDate(student.createdAt)
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        )

                        ModernInfoRow(
                            icon = Icons.Default.Info,
                            label = "System ID",
                            value = student.studentId,
                            isSecondary = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(50.dp))
            }

            IconButton(
                onClick = { onBackClick.invoke() },
                modifier = Modifier
                    .padding(top = 40.dp, start = 16.dp)
                    .statusBarsPadding()
                    .nonAimClickable {
                        onBackClick.invoke()
                    }
            ) {
                Icon(
                    modifier = Modifier.nonAimClickable(onBackClick),
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "a",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun ModernInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    isSecondary: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon container
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value.ifEmpty { "N/A" },
                style = if (isSecondary) MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                else MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = if (isSecondary) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}