package com.wmpcreative.pcdt_member.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wmpcreative.pcdt_member.data.api.ApiException
import com.wmpcreative.pcdt_member.data.api.UserDto
import com.wmpcreative.pcdt_member.data.repo.MemberRepository
import com.wmpcreative.pcdt_member.ui.util.obj
import com.wmpcreative.pcdt_member.ui.util.str
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    memberRepository: MemberRepository,
    onUserUpdated: (UserDto) -> Unit,
) {
    var occupation by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("Tamil Nadu") }
    var pincode by remember { mutableStateOf("") }
    var bankAccountName by remember { mutableStateOf("") }
    var bankAccount by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("") }
    var ifsc by remember { mutableStateOf("") }
    var nominee by remember { mutableStateOf("") }
    var nomineeRel by remember { mutableStateOf("") }
    var nomineePhone by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf<Uri?>(null) }
    var aadhaar by remember { mutableStateOf<Uri?>(null) }
    var bankDoc by remember { mutableStateOf<Uri?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { photo = it }
    val pickAadhaar = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { aadhaar = it }
    val pickBank = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { bankDoc = it }

    LaunchedEffect(Unit) {
        try {
            val bundle = memberRepository.profileBundle()
            val userObj = bundle.obj("user")
            val profile = userObj?.obj("profile")
            occupation = profile?.str("occupation").orEmpty()
            address = profile?.str("address_line").orEmpty()
            village = profile?.str("village_or_ward").orEmpty()
            district = profile?.str("district").orEmpty()
            state = profile?.str("state")?.ifBlank { "Tamil Nadu" } ?: "Tamil Nadu"
            pincode = profile?.str("pincode").orEmpty()
            bankAccountName = profile?.str("bank_account_name").orEmpty()
            bankAccount = profile?.str("bank_account_number").orEmpty()
            bankName = profile?.str("bank_name").orEmpty()
            ifsc = profile?.str("ifsc_code").orEmpty()
            nominee = profile?.str("nominee_name").orEmpty()
            nomineeRel = profile?.str("nominee_relation").orEmpty()
            nomineePhone = profile?.str("nominee_phone").orEmpty()
            loaded = true
        } catch (e: Exception) {
            error = e.message
            loaded = true
        }
    }

    if (!loaded) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        OutlinedTextField(occupation, { occupation = it }, label = { Text("Occupation") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(address, { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(village, { village = it }, label = { Text("Village / Ward") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(district, { district = it }, label = { Text("District") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state, { state = it }, label = { Text("State") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(pincode, { pincode = it }, label = { Text("Pincode") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(bankAccountName, { bankAccountName = it }, label = { Text("Account holder") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(bankAccount, { bankAccount = it }, label = { Text("Account number") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(bankName, { bankName = it }, label = { Text("Bank name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(ifsc, { ifsc = it }, label = { Text("IFSC") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(nominee, { nominee = it }, label = { Text("Nominee") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(nomineeRel, { nomineeRel = it }, label = { Text("Nominee relation") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(nomineePhone, { nomineePhone = it }, label = { Text("Nominee phone") }, modifier = Modifier.fillMaxWidth())
        OutlinedButton(onClick = { pickPhoto.launch("image/*") }) { Text(if (photo == null) "Photo" else "Photo ✓") }
        OutlinedButton(onClick = { pickAadhaar.launch("*/*") }) { Text(if (aadhaar == null) "Aadhaar doc" else "Aadhaar ✓") }
        OutlinedButton(onClick = { pickBank.launch("*/*") }) { Text(if (bankDoc == null) "Bank doc" else "Bank ✓") }
        Button(
            onClick = {
                scope.launch {
                    busy = true
                    error = null
                    message = null
                    try {
                        val user = memberRepository.updateProfile(
                            fields = mapOf(
                                "occupation" to occupation,
                                "address_line" to address,
                                "village_or_ward" to village,
                                "district" to district,
                                "state" to state,
                                "pincode" to pincode,
                                "bank_account_name" to bankAccountName,
                                "bank_account_number" to bankAccount,
                                "bank_name" to bankName,
                                "ifsc_code" to ifsc,
                                "nominee_name" to nominee,
                                "nominee_relation" to nomineeRel,
                                "nominee_phone" to nomineePhone,
                            ),
                            photoUri = photo,
                            aadhaarUri = aadhaar,
                            bankDocUri = bankDoc,
                        )
                        onUserUpdated(user)
                        message = "Profile updated"
                    } catch (e: ApiException) {
                        error = e.message
                    } finally {
                        busy = false
                    }
                }
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (busy) CircularProgressIndicator() else Text("Save profile & KYC")
        }
    }
}
