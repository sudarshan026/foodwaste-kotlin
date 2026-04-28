package com.sudarshan.foodwasteapp.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.sudarshan.foodwasteapp.MainActivity
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.databinding.FragmentSignupBinding

class SignupFragment : Fragment() {

    private var _binding: FragmentSignupBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.signupButton.setOnClickListener {
            val name = binding.nameInput.text.toString().trim()
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()
            val confirmPassword = binding.confirmPasswordInput.text.toString().trim()

            if (validate(name, email, password, confirmPassword)) {
                viewModel.signup(name, email, password)
            }
        }

        binding.loginLink.setOnClickListener {
            findNavController().popBackStack()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.signupButton.isEnabled = !loading
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.authSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                (requireActivity() as MainActivity).showMainContent()
            }
        }
    }

    private fun validate(name: String, email: String, password: String, confirmPassword: String): Boolean {
        var valid = true

        if (name.isEmpty()) {
            binding.nameLayout.error = getString(R.string.error_name_required)
            valid = false
        } else binding.nameLayout.error = null

        if (email.isEmpty()) {
            binding.emailLayout.error = getString(R.string.error_email_required)
            valid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailLayout.error = getString(R.string.error_email_invalid)
            valid = false
        } else binding.emailLayout.error = null

        if (password.isEmpty()) {
            binding.passwordLayout.error = getString(R.string.error_password_required)
            valid = false
        } else if (password.length < 6) {
            binding.passwordLayout.error = getString(R.string.error_password_min)
            valid = false
        } else binding.passwordLayout.error = null

        if (password != confirmPassword) {
            binding.confirmPasswordLayout.error = getString(R.string.error_password_mismatch)
            valid = false
        } else binding.confirmPasswordLayout.error = null

        return valid
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
