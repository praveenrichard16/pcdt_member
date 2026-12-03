package com.wmpcreative.pcdt_member.ui.savings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wmpcreative.pcdt_member.data.api.ApiException
import com.wmpcreative.pcdt_member.data.repo.MemberRepository
import com.wmpcreative.pcdt_member.ui.payments.RazorpayHelper
import com.wmpcreative.pcdt_member.ui.util.arr
import com.wmpcreative.pcdt_member.ui.util.int
import com.wmpcreative.pcdt_member.ui.util.str
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject

@Composable
fun SavingsScreen(
    memberRepository: MemberRepository,
    razorpayHelper: RazorpayHelper,
    onNeedRegistration: () -> Unit,
) {
    var data by remember { mutableStateOf<JsonObject?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var enrollPlan by remember { mutableStateOf<JsonObject?>(null) }
    var enrollAmount by remember { mutableStateOf("") }
    var depositAccount by remember { mutableStateOf<JsonObject?>(null) }
    var depositAmount by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            loading = true
            error = null
            try {
                data = memberRepository.savingsIndex()
            } catch (e: ApiException) {
                if (e.statusCode == 402 || e.code == "registration_unpaid") onNeedRegistration()
                else error = e.message
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { load() }

    if (loading) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
        }
        return
    }
    if (error != null) {
        Column(Modifier.padding(24.dp)) {
            Text(error ?: "", color = MaterialTheme.colorScheme.error)
            Button(onClick = { load() }) { Text("Retry") }
        }
        return
    }

    val accounts = data?.arr("accounts").orEmpty()
    val plans = data?.arr("plans").orEmpty()

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("My passbooks", style = MaterialTheme.typography.titleLarge) }
        items(accounts) { acc ->
            Card(Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text(acc.str("account_number")) },
                    supportingContent = { Text("Balance ₹${acc.str("current_balance")} · ${acc.str("status")}") },
                    trailingContent = {
                        TextButton(onClick = {
                            depositAccount = acc
                            depositAmount = acc.str("installment_amount").ifBlank { "100" }
                        }) { Text("Deposit") }
                    },
                )
            }
        }
        item { Text("Open a plan", style = MaterialTheme.typography.titleLarge) }
        items(plans) { plan ->
            ListItem(
                headlineContent = { Text(plan.str("name")) },
                supportingContent = { Text("Min ₹${plan.str("min_installment_amount")} · ${plan.str("tenure_months")} mo") },
                trailingContent = {
                    TextButton(onClick = {
                        enrollPlan = plan
                        enrollAmount = plan.str("min_installment_amount").ifBlank { "100" }
                    }) { Text("Enroll") }
                },
            )
        }
    }

    enrollPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { enrollPlan = null },
            title = { Text("Enroll ${plan.str("name")}") },
            text = {
                OutlinedTextField(enrollAmount, { enrollAmount = it }, label = { Text("Installment") })
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try {
                            memberRepository.savingsEnroll(plan.int("id") ?: return@launch, enrollAmount.toDouble())
                            enrollPlan = null
                            load()
                        } catch (e: ApiException) {
                            if (e.statusCode == 402) onNeedRegistration() else error = e.message
                            enrollPlan = null
                        }
                    }
                }) { Text("Open") }
            },
            dismissButton = { TextButton(onClick = { enrollPlan = null }) { Text("Cancel") } },
        )
    }

    depositAccount?.let { acc ->
        AlertDialog(
            onDismissRequest = { depositAccount = null },
            title = { Text("Deposit ${acc.str("account_number")}") },
            text = {
                OutlinedTextField(depositAmount, { depositAmount = it }, label = { Text("Amount") })
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try {
                            val id = acc.int("id") ?: return@launch
                            val order = memberRepository.savingsOrder(id, depositAmount.toDouble())
                            razorpayHelper.pay(
                                order,
                                onSuccess = { o, p, s ->
                                    scope.launch {
                                        try {
                                            memberRepository.savingsVerify(id, o, p, s)
                                            depositAccount = null
                                            load()
                                        } catch (e: ApiException) {
                                            error = e.message
                                            depositAccount = null
                                        }
                                    }
                                },
                                onError = {
                                    error = it
                                    depositAccount = null
                                },
                            )
                        } catch (e: ApiException) {
                            if (e.statusCode == 402) onNeedRegistration() else error = e.message
                            depositAccount = null
                        }
                    }
                }) { Text("Pay") }
            },
            dismissButton = { TextButton(onClick = { depositAccount = null }) { Text("Cancel") } },
        )
    }
}
