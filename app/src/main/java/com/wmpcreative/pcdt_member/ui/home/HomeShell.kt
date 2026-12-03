package com.wmpcreative.pcdt_member.ui.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.wmpcreative.pcdt_member.data.api.UserDto
import com.wmpcreative.pcdt_member.data.repo.MemberRepository
import com.wmpcreative.pcdt_member.ui.dashboard.DashboardScreen
import com.wmpcreative.pcdt_member.ui.loans.LoansScreen
import com.wmpcreative.pcdt_member.ui.payments.RazorpayHelper
import com.wmpcreative.pcdt_member.ui.profile.ProfileScreen
import com.wmpcreative.pcdt_member.ui.savings.SavingsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeShell(
    user: UserDto?,
    memberRepository: MemberRepository,
    razorpayHelper: RazorpayHelper,
    onPayFee: () -> Unit,
    onUserUpdated: (UserDto) -> Unit,
    onLogout: () -> Unit,
) {
    var index by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(user?.memberCode ?: user?.name ?: "PCDT Member") },
                actions = {
                    if (user?.hasPaidRegistration != true) {
                        TextButton(onClick = onPayFee) { Text("Pay fee") }
                    }
                    IconButton(onClick = onLogout) {
                        Text("Out")
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = index == 0,
                    onClick = { index = 0 },
                    icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
                    label = { Text("Home") },
                )
                NavigationBarItem(
                    selected = index == 1,
                    onClick = { index = 1 },
                    icon = { Icon(Icons.Outlined.Savings, contentDescription = null) },
                    label = { Text("Savings") },
                )
                NavigationBarItem(
                    selected = index == 2,
                    onClick = { index = 2 },
                    icon = { Icon(Icons.Outlined.AccountBalance, contentDescription = null) },
                    label = { Text("Loans") },
                )
                NavigationBarItem(
                    selected = index == 3,
                    onClick = { index = 3 },
                    icon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                    label = { Text("Profile") },
                )
            }
        },
    ) { padding ->
        androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
            when (index) {
                0 -> DashboardScreen(user, memberRepository, onPayFee)
                1 -> SavingsScreen(memberRepository, razorpayHelper, onNeedRegistration = onPayFee)
                2 -> LoansScreen(memberRepository, razorpayHelper, onNeedRegistration = onPayFee)
                3 -> ProfileScreen(memberRepository, onUserUpdated)
            }
        }
    }
}
