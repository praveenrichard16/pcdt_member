package com.wmpcreative.pcdt_member.ui.loans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.wmpcreative.pcdt_member.data.api.LoanApplyRequest
import com.wmpcreative.pcdt_member.data.repo.MemberRepository
import com.wmpcreative.pcdt_member.ui.payments.RazorpayHelper
import com.wmpcreative.pcdt_member.ui.util.arr
import com.wmpcreative.pcdt_member.ui.util.asObjList
import com.wmpcreative.pcdt_member.ui.util.int
import com.wmpcreative.pcdt_member.ui.util.obj
import com.wmpcreative.pcdt_member.ui.util.str
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject

@Composable
fun LoansScreen(
    memberRepository: MemberRepository,
    razorpayHelper: RazorpayHelper,
    onNeedRegistration: () -> Unit,
) {
    var data by remember { mutableStateOf<JsonObject?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var showApply by remember { mutableStateOf(false) }
    var applyForm by remember { mutableStateOf<JsonObject?>(null) }
    var amount by remember { mutableStateOf("5000") }
    var tenure by remember { mutableStateOf("12") }
    var purpose by remember { mutableStateOf("Livelihood") }
    var details by remember { mutableStateOf("Working capital") }
    var gName by remember { mutableStateOf("") }
    var gPhone by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            loading = true
            error = null
            try {
                data = memberRepository.loansIndex()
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

    val loans = data?.arr("loans").orEmpty()

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Button(
                onClick = {
                    scope.launch {
                        try {
                            applyForm = memberRepository.loanApplyForm()
                            val products = applyForm?.arr("products").orEmpty()
                            if (products.isNotEmpty()) {
                                amount = products.first().str("min_amount").ifBlank { "5000" }
                            }
                            showApply = true
                        } catch (e: ApiException) {
                            if (e.statusCode == 402) onNeedRegistration() else error = e.message
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Apply for loan") }
        }
        items(loans) { loan ->
            Card(Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = {
                        Text(loan.str("loan_number").ifBlank { loan.str("application_number") })
                    },
                    supportingContent = { Text("${loan.str("status")} · ₹${loan.str("applied_amount")}") },
                    trailingContent = {
                        TextButton(onClick = {
                            scope.launch {
                                try {
                                    val id = loan.int("id") ?: return@launch
                                    val detail = memberRepository.loanShow(id)
                                    val loanObj = detail.obj("loan")
                                    val repayments = loanObj?.get("repayments").asObjList()
                                    val due = repayments.firstOrNull {
                                        it.str("status") in setOf("due", "overdue", "partial", "upcoming")
                                    }
                                    if (due == null) {
                                        error = "No payable EMI"
                                        return@launch
                                    }
                                    val repaymentId = due.int("id") ?: return@launch
                                    val order = memberRepository.emiOrder(id, repaymentId)
                                    razorpayHelper.pay(
                                        order,
                                        onSuccess = { o, p, s ->
                                            scope.launch {
                                                try {
                                                    memberRepository.emiVerify(id, o, p, s)
                                                    load()
                                                } catch (e: ApiException) {
                                                    error = e.message
                                                }
                                            }
                                        },
                                        onError = { error = it },
                                    )
                                } catch (e: ApiException) {
                                    if (e.statusCode == 402) onNeedRegistration() else error = e.message
                                }
                            }
                        }) { Text("Pay EMI") }
                    },
                )
            }
        }
    }

    if (showApply && applyForm != null) {
        val product = applyForm!!.arr("products").firstOrNull()
        AlertDialog(
            onDismissRequest = { showApply = false },
            title = { Text("Apply — ${product?.str("name").orEmpty()}") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(amount, { amount = it }, label = { Text("Amount") })
                    OutlinedTextField(tenure, { tenure = it }, label = { Text("Tenure months") })
                    OutlinedTextField(purpose, { purpose = it }, label = { Text("Purpose") })
                    OutlinedTextField(details, { details = it }, label = { Text("Details") })
                    OutlinedTextField(gName, { gName = it }, label = { Text("Guarantor name") })
                    OutlinedTextField(gPhone, { gPhone = it }, label = { Text("Guarantor phone") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try {
                            val pid = product?.int("id") ?: return@launch
                            memberRepository.loanApply(
                                LoanApplyRequest(
                                    loanProductId = pid,
                                    appliedAmount = amount.toDouble(),
                                    tenureMonths = tenure.toInt(),
                                    purposeCategory = purpose,
                                    purposeDetails = details,
                                    guarantorMemberName = gName,
                                    guarantorPhone = gPhone,
                                ),
                            )
                            showApply = false
                            load()
                        } catch (e: ApiException) {
                            error = e.message
                            showApply = false
                        }
                    }
                }) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showApply = false }) { Text("Cancel") } },
        )
    }
}
