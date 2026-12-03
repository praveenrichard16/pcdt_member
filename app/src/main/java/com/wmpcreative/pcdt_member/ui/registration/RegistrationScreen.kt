package com.wmpcreative.pcdt_member.ui.registration

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.wmpcreative.pcdt_member.data.api.ApiException
import com.wmpcreative.pcdt_member.data.repo.MemberRepository
import com.wmpcreative.pcdt_member.ui.docs.openMemberDocument
import com.wmpcreative.pcdt_member.ui.payments.RazorpayHelper
import com.wmpcreative.pcdt_member.ui.util.obj
import com.wmpcreative.pcdt_member.ui.util.str
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    memberRepository: MemberRepository,
    razorpayHelper: RazorpayHelper,
    onDone: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var data by remember { mutableStateOf<JsonObject?>(null) }
    var utr by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var userId by remember { mutableStateOf<Int?>(null) }
    var proofUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val scope = rememberCoroutineScope()
    val pickProof = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { proofUri = it }

    LaunchedEffect(Unit) {
        try {
            data = memberRepository.registration()
            userId = data?.obj("user")?.str("id")?.toIntOrNull()
                ?: memberRepository.profileBundle().obj("user")?.str("id")?.toIntOrNull()
        } catch (e: Exception) {
            error = e.message
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registration fee") },
                navigationIcon = {
                    OutlinedButton(onClick = onBack, modifier = Modifier.padding(start = 8.dp)) { Text("Back") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Text("Amount due: ₹${data?.str("registration_fee").orEmpty()}", style = MaterialTheme.typography.headlineSmall)
            if (userId != null) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            downloading = true
                            error = null
                            try {
                                openMemberDocument(
                                    context = context,
                                    memberRepository = memberRepository,
                                    type = "membership-application",
                                    id = userId!!,
                                    fileName = "PCDT-Membership-Application.pdf",
                                )
                            } catch (e: Exception) {
                                error = e.message
                            } finally {
                                downloading = false
                            }
                        }
                    },
                    enabled = !downloading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (downloading) CircularProgressIndicator() else Text("Download Form")
                }
            }
            Button(
                onClick = {
                    scope.launch {
                        busy = true
                        error = null
                        try {
                            val order = memberRepository.registrationOrder()
                            razorpayHelper.pay(
                                order = order,
                                onSuccess = { o, p, s ->
                                    scope.launch {
                                        try {
                                            memberRepository.registrationVerify(o, p, s)
                                            onDone()
                                        } catch (e: ApiException) {
                                            error = e.message
                                        } finally {
                                            busy = false
                                        }
                                    }
                                },
                                onError = {
                                    error = it
                                    busy = false
                                },
                            )
                        } catch (e: ApiException) {
                            error = e.message
                            busy = false
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (busy) CircularProgressIndicator() else Text("Pay with Razorpay")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = utr, onValueChange = { utr = it }, label = { Text("UPI UTR / Bank ref") }, modifier = Modifier.fillMaxWidth())
            OutlinedButton(onClick = { pickProof.launch("image/*") }) {
                Text(if (proofUri == null) "Attach proof (optional)" else "Proof selected")
            }
            OutlinedButton(
                onClick = {
                    scope.launch {
                        busy = true
                        error = null
                        try {
                            memberRepository.registrationManual("upi_manual", utr, proofUri)
                            onDone()
                        } catch (e: ApiException) {
                            error = e.message
                        } finally {
                            busy = false
                        }
                    }
                },
                enabled = !busy && utr.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Submit manual payment") }
        }
    }
}
