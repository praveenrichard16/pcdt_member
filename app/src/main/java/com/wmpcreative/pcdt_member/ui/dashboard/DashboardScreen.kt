package com.wmpcreative.pcdt_member.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.wmpcreative.pcdt_member.data.api.ApiException
import com.wmpcreative.pcdt_member.data.api.UserDto
import com.wmpcreative.pcdt_member.data.repo.MemberRepository
import com.wmpcreative.pcdt_member.ui.docs.openMemberDocument
import com.wmpcreative.pcdt_member.ui.util.arr
import com.wmpcreative.pcdt_member.ui.util.obj
import com.wmpcreative.pcdt_member.ui.util.int
import com.wmpcreative.pcdt_member.ui.util.str
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject

@Composable
fun DashboardScreen(
    user: UserDto?,
    memberRepository: MemberRepository,
    onPayFee: () -> Unit,
) {
    val context = LocalContext.current
    var data by remember { mutableStateOf<JsonObject?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            loading = true
            error = null
            try {
                data = memberRepository.dashboard()
            } catch (e: ApiException) {
                error = e.message
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { load() }

    when {
        loading -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
        }
        error != null -> Column(Modifier.padding(24.dp)) {
            Text(error ?: "", color = MaterialTheme.colorScheme.error)
            Button(onClick = { load() }) { Text("Retry") }
        }
        else -> {
            val balance = data?.str("savings_balance").orEmpty()
            val loans = data?.arr("loans").orEmpty()
            val payments = data?.arr("recent_payments").orEmpty()
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text("Hello, ${user?.name.orEmpty()}", style = MaterialTheme.typography.headlineSmall)
                    Text(user?.memberCode ?: "Membership pending")
                }
                if (user?.hasPaidRegistration != true) {
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Become a Member", style = MaterialTheme.typography.titleMedium)
                                Text("Pay registration fee to unlock savings & loans")
                                Button(onClick = onPayFee, modifier = Modifier.padding(top = 8.dp)) {
                                    Text("Pay fee")
                                }
                            }
                        }
                    }
                }
                item {
                    Card(Modifier.fillMaxWidth()) {
                        ListItem(
                            headlineContent = { Text("Savings balance") },
                            supportingContent = { Text("₹$balance") },
                        )
                    }
                }
                if (user?.hasPaidRegistration == true) {
                    item {
                        Button(
                            onClick = {
                                scope.launch {
                                    try {
                                        openMemberDocument(
                                            context,
                                            memberRepository,
                                            "member-id",
                                            user.id,
                                            "${user.memberCode ?: "member"}.pdf",
                                        )
                                    } catch (e: Exception) {
                                        Toast.makeText(context, e.message ?: "Download failed", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Download Member ID card") }
                    }
                    val receiptId = data?.obj("registration_receipt")?.int("id")
                    if (receiptId != null) {
                        item {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        try {
                                            openMemberDocument(
                                                context,
                                                memberRepository,
                                                "receipt",
                                                receiptId,
                                                "receipt-$receiptId.pdf",
                                            )
                                        } catch (e: Exception) {
                                            Toast.makeText(context, e.message ?: "Download failed", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("Download registration receipt") }
                        }
                    }
                }
                item { Text("Loans", style = MaterialTheme.typography.titleMedium) }
                items(loans.take(5)) { loan ->
                    ListItem(
                        headlineContent = { Text(loan.str("loan_number").ifBlank { loan.str("application_number") }) },
                        supportingContent = { Text("${loan.str("status")} · ₹${loan.str("applied_amount")}") },
                    )
                }
                item { Text("Recent payments", style = MaterialTheme.typography.titleMedium) }
                items(payments) { tx ->
                    ListItem(
                        headlineContent = { Text(tx.str("purpose")) },
                        supportingContent = { Text(tx.str("status")) },
                        trailingContent = { Text("₹${tx.str("amount")}") },
                    )
                }
            }
        }
    }
}
