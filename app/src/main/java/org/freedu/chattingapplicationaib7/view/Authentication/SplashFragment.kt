package org.freedu.chattingapplicationaib7.view.Authentication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.freedu.chattingapplicationaib7.MainActivity
import org.freedu.chattingapplicationaib7.R
import org.freedu.chattingapplicationaib7.vieModel.AuthViewModel

class SplashFragment : Fragment() {

    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_splash, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            delay(1800L) // Show splash for 1.8 seconds
            if (authViewModel.isLoggedIn()) {
                // User already logged in → go to MainActivity
                requireActivity().startActivity(
                    android.content.Intent(
                        requireContext(),
                        MainActivity::class.java
                    )
                )
                requireActivity().finish()
            } else {
                findNavController().navigate(R.id.action_splash_to_login)
            }
        }
    }
}