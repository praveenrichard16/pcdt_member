package com.wmpcreative.pcdt_member

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.razorpay.Checkout
import com.wmpcreative.pcdt_member.ui.SessionViewModel
import com.wmpcreative.pcdt_member.ui.auth.LoginScreen
import com.wmpcreative.pcdt_member.ui.home.HomeShell
import com.wmpcreative.pcdt_member.ui.payments.PcdtPaymentListener
import com.wmpcreative.pcdt_member.ui.payments.RazorpayHelper
import com.wmpcreative.pcdt_member.ui.registration.RegistrationScreen
import com.wmpcreative.pcdt_member.ui.theme.Pcdt_memberTheme

class MainActivity : ComponentActivity(), PcdtPaymentListener {
    private lateinit var razorpayHelper: RazorpayHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Checkout.preload(applicationContext)
        razorpayHelper = RazorpayHelper(this)
        enableEdgeToEdge()

        val app = application.pcdtApp

        setContent {
            Pcdt_memberTheme {
                val sessionVm: SessionViewModel = viewModel(factory = SessionViewModel.factory(app.authRepository))
                val session by sessionVm.state.collectAsState()
                var showRegistration by remember { mutableStateOf(false) }

                when {
                    session.loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    session.user == null -> {
                        LoginScreen(
                            authRepository = app.authRepository,
                            onAuthenticated = { sessionVm.setUser(it) },
                        )
                    }
                    showRegistration -> {
                        RegistrationScreen(
                            memberRepository = app.memberRepository,
                            razorpayHelper = razorpayHelper,
                            onDone = {
                                showRegistration = false
                                sessionVm.refreshUser()
                            },
                            onBack = { showRegistration = false },
                        )
                    }
                    else -> {
                        HomeShell(
                            user = session.user,
                            memberRepository = app.memberRepository,
                            razorpayHelper = razorpayHelper,
                            onPayFee = { showRegistration = true },
                            onUserUpdated = { sessionVm.setUser(it) },
                            onLogout = { sessionVm.logout { } },
                        )
                    }
                }
            }
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?) {
        razorpayHelper.onPaymentSuccess(razorpayPaymentId)
    }

    override fun onPaymentError(code: Int, response: String?) {
        razorpayHelper.onPaymentError(code, response)
    }
}
