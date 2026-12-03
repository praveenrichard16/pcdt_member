package com.wmpcreative.pcdt_member.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wmpcreative.pcdt_member.data.api.ApiException
import com.wmpcreative.pcdt_member.data.api.UserDto
import com.wmpcreative.pcdt_member.data.repo.MemberRepository
import com.wmpcreative.pcdt_member.ui.docs.openMemberDocument
import com.wmpcreative.pcdt_member.ui.util.obj
import com.wmpcreative.pcdt_member.ui.util.str
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

private val schemeOptions = listOf(
    "cottage_industry_loan" to "Cottage / small business loan",
    "women_self_help_loan" to "Women self-help loan",
    "girl_student_scholarship" to "Girl student scholarship",
    "agricultural_loan" to "Agricultural loan",
    "crop_loan" to "Crop loan",
    "skill_training" to "Skill training",
)

private val attachedDocOptions = listOf(
    "aadhaar" to "Aadhaar card",
    "ration_card" to "Ration card",
    "bank_passbook" to "Bank passbook",
    "photos" to "2 passport photos",
)

@Composable
fun ProfileScreen(
    memberRepository: MemberRepository,
    onUserUpdated: (UserDto) -> Unit,
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var membershipType by remember { mutableStateOf("individual") }
    var husbandOrFather by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Female") }
    var education by remember { mutableStateOf("") }
    var marital by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    var income by remember { mutableStateOf("") }
    var aadhaar by remember { mutableStateOf("") }
    var rationCard by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var taluk by remember { mutableStateOf("") }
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
    var declarationPlace by remember { mutableStateOf("Kaveripattinam") }
    var schemes by remember { mutableStateOf(setOf<String>()) }
    var attachedDocs by remember { mutableStateOf(setOf<String>()) }
    var userId by remember { mutableStateOf<Int?>(null) }
    var hasApplication by remember { mutableStateOf(false) }
    var hasPhotoOnFile by remember { mutableStateOf(false) }
    var photo by remember { mutableStateOf<Uri?>(null) }
    var aadhaarDoc by remember { mutableStateOf<Uri?>(null) }
    var bankDoc by remember { mutableStateOf<Uri?>(null) }
    var rationDoc by remember { mutableStateOf<Uri?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { photo = it }
    val pickAadhaar = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { aadhaarDoc = it }
    val pickBank = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { bankDoc = it }
    val pickRation = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { rationDoc = it }

    LaunchedEffect(Unit) {
        try {
            val bundle = memberRepository.profileBundle()
            val userObj = bundle.obj("user")
            val profile = userObj?.obj("profile")
            userId = userObj?.str("id")?.toIntOrNull()
            name = userObj?.str("name").orEmpty()
            phone = userObj?.str("phone").orEmpty()
            email = userObj?.str("email").orEmpty()
            membershipType = profile?.str("membership_type")?.ifBlank { "individual" } ?: "individual"
            husbandOrFather = profile?.str("husband_or_father_name").orEmpty()
            dob = profile?.str("dob").orEmpty()
            gender = profile?.str("gender")?.ifBlank { "Female" } ?: "Female"
            education = profile?.str("education_qualification").orEmpty()
            marital = profile?.str("marital_status").orEmpty()
            occupation = profile?.str("occupation").orEmpty()
            income = profile?.str("monthly_family_income").orEmpty()
            rationCard = profile?.str("ration_card_number").orEmpty()
            address = profile?.str("address_line").orEmpty()
            village = profile?.str("village_or_ward").orEmpty()
            taluk = profile?.str("taluk_or_block").orEmpty()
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
            declarationPlace = profile?.str("declaration_place")?.ifBlank { "Kaveripattinam" } ?: "Kaveripattinam"
            hasApplication = !profile?.str("application_number").isNullOrBlank() ||
                !profile?.str("application_submitted_at").isNullOrBlank()
            hasPhotoOnFile = profile?.str("has_photo") == "true" || !profile?.str("photo_url").isNullOrBlank()
            schemes = profile?.get("interested_schemes").asStringSet()
            attachedDocs = profile?.get("attached_documents").asStringSet()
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
        Text("Membership Application", style = MaterialTheme.typography.titleLarge)
        Text(
            "Fields match the PCDT NGO Membership Application Form.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

        OutlinedTextField(name, { name = it }, label = { Text("Full name *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { phone = it }, label = { Text("Mobile *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())

        Text("Member type *", style = MaterialTheme.typography.labelLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = membershipType == "individual", onClick = { membershipType = "individual" })
            Text("Individual")
            RadioButton(selected = membershipType == "women_group", onClick = { membershipType = "women_group" })
            Text("Women group")
        }

        OutlinedTextField(husbandOrFather, { husbandOrFather = it }, label = { Text("Father / Husband *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(dob, { dob = it }, label = { Text("DOB YYYY-MM-DD *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(gender, { gender = it }, label = { Text("Gender *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(education, { education = it }, label = { Text("Education *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(marital, { marital = it }, label = { Text("Marital status") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(occupation, { occupation = it }, label = { Text("Occupation *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(income, { income = it }, label = { Text("Monthly income") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(aadhaar, { aadhaar = it }, label = { Text("Aadhaar (12 digits) *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(rationCard, { rationCard = it }, label = { Text("Ration card no.") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(address, { address = it }, label = { Text("Permanent address *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(village, { village = it }, label = { Text("Village / Ward *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(taluk, { taluk = it }, label = { Text("Taluk / Block") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(district, { district = it }, label = { Text("District *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state, { state = it }, label = { Text("State *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(pincode, { pincode = it }, label = { Text("PIN *") }, modifier = Modifier.fillMaxWidth())

        Text("Welfare schemes *", style = MaterialTheme.typography.labelLarge)
        schemeOptions.forEach { (key, label) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = key in schemes,
                        role = Role.Checkbox,
                        onValueChange = {
                            schemes = if (it) schemes + key else schemes - key
                        },
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = key in schemes, onCheckedChange = null)
                Text(label)
            }
        }

        OutlinedTextField(bankAccountName, { bankAccountName = it }, label = { Text("Account holder *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(bankAccount, { bankAccount = it }, label = { Text("Account number *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(bankName, { bankName = it }, label = { Text("Bank name *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(ifsc, { ifsc = it }, label = { Text("IFSC *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(nominee, { nominee = it }, label = { Text("Nominee *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(nomineeRel, { nomineeRel = it }, label = { Text("Nominee relation *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(nomineePhone, { nomineePhone = it }, label = { Text("Nominee phone *") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(declarationPlace, { declarationPlace = it }, label = { Text("Declaration place *") }, modifier = Modifier.fillMaxWidth())

        Text("Documents attached", style = MaterialTheme.typography.labelLarge)
        attachedDocOptions.forEach { (key, label) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = key in attachedDocs,
                        role = Role.Checkbox,
                        onValueChange = {
                            attachedDocs = if (it) attachedDocs + key else attachedDocs - key
                        },
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = key in attachedDocs, onCheckedChange = null)
                Text(label)
            }
        }

        OutlinedButton(onClick = { pickPhoto.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
            Text(
                when {
                    photo != null -> "Photo selected ✓"
                    hasPhotoOnFile -> "Replace passport photo"
                    else -> "Passport photo * (required)"
                },
            )
        }
        OutlinedButton(onClick = { pickAadhaar.launch("*/*") }, modifier = Modifier.fillMaxWidth()) {
            Text(if (aadhaarDoc == null) "Aadhaar copy" else "Aadhaar copy ✓")
        }
        OutlinedButton(onClick = { pickBank.launch("*/*") }, modifier = Modifier.fillMaxWidth()) {
            Text(if (bankDoc == null) "Bank passbook copy" else "Bank passbook ✓")
        }
        OutlinedButton(onClick = { pickRation.launch("*/*") }, modifier = Modifier.fillMaxWidth()) {
            Text(if (rationDoc == null) "Ration card copy" else "Ration card ✓")
        }

        Button(
            onClick = {
                scope.launch {
                    busy = true
                    error = null
                    message = null
                    try {
                        if (schemes.isEmpty()) {
                            error = "Select at least one welfare scheme"
                            return@launch
                        }
                        if (photo == null && !hasPhotoOnFile) {
                            error = "Passport photo is required"
                            return@launch
                        }
                        val fields = linkedMapOf(
                            "name" to name,
                            "phone" to phone,
                            "email" to email,
                            "membership_type" to membershipType,
                            "husband_or_father_name" to husbandOrFather,
                            "dob" to dob,
                            "gender" to gender,
                            "education_qualification" to education,
                            "marital_status" to marital,
                            "occupation" to occupation,
                            "monthly_family_income" to income.ifBlank { "0" },
                            "aadhaar_number" to aadhaar,
                            "ration_card_number" to rationCard,
                            "address_line" to address,
                            "village_or_ward" to village,
                            "taluk_or_block" to taluk,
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
                            "declaration_place" to declarationPlace,
                            "interested_schemes" to schemes.joinToString(","),
                            "attached_documents" to attachedDocs.joinToString(","),
                        )
                        val user = memberRepository.updateProfile(
                            fields = fields,
                            photoUri = photo,
                            aadhaarUri = aadhaarDoc,
                            bankDocUri = bankDoc,
                            rationCardUri = rationDoc,
                        )
                        onUserUpdated(user)
                        userId = user.id
                        hasApplication = true
                        hasPhotoOnFile = user.profile?.hasPhoto == true || photo != null
                        message = "Application saved. You can download the filled form."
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
            if (busy) CircularProgressIndicator() else Text("Save membership application")
        }

        if (hasApplication && userId != null) {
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
    }
}

private fun kotlinx.serialization.json.JsonElement?.asStringSet(): Set<String> {
    return when (this) {
        is JsonArray -> mapNotNull { it.jsonPrimitive.contentOrNull }.toSet()
        is JsonPrimitive -> contentOrNull
            ?.split(',')
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            .orEmpty()
        else -> emptySet()
    }
}
