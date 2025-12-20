package com.duyvv.kmadoc.ui.student.changeinfo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.duyvv.kmadoc.base.BaseNonBindingFragment
import com.duyvv.kmadoc.base.mvi.MviEffect
import com.duyvv.kmadoc.data.model.Student
import com.duyvv.kmadoc.ui.student.StudentDetailFragment
import com.duyvv.kmadoc.ui.student.edit.EditStudentEffect
import com.duyvv.kmadoc.ui.student.edit.EditStudentScreen
import com.duyvv.kmadoc.ui.student.edit.EditStudentViewModel
import dagger.hilt.android.AndroidEntryPoint
import es.dmoral.toasty.Toasty

@AndroidEntryPoint
class EditStudentFragment : BaseNonBindingFragment<EditStudentViewModel>() {

    override val viewModel: EditStudentViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        arguments?.let {
            val student = it.getSerializable(StudentDetailFragment.ARG_STUDENT) as? Student
            if (student != null) {
                viewModel.initData(student)
            }
        }

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                EditStudentScreen(
                    viewModel = viewModel,
                    onBackClick = { findNavController().navigateUp() }
                )
            }
        }
    }

    override fun handleEffect(effect: MviEffect) {
        when (effect) {
            EditStudentEffect.UpdateSuccess -> {
                context?.let {
                    Toasty.success(it, "Cập nhật thành công!", Toast.LENGTH_SHORT, true).show()
                }
                findNavController().previousBackStackEntry?.savedStateHandle?.set(KEY_REFRESH_DETAIL, true)
                try {
                    findNavController().getBackStackEntry(com.duyvv.kmadoc.R.id.studentListFragment)
                        .savedStateHandle[KEY_REFRESH_LIST] = true
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                findNavController().navigateUp()
            }
        }
    }

    // Định nghĩa Key dùng chung
    companion object {
        const val KEY_REFRESH_DETAIL = "key_refresh_detail"
        const val KEY_REFRESH_LIST = "key_refresh_list"
    }
}