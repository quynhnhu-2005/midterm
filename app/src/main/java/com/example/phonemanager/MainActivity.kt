package com.example.phonemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.phonemanager.AddPhoneScreen
import com.example.phonemanager.LoginScreen
import com.example.phonemanager.PhoneListScreen
import com.example.phonemanager.PhoneViewModel
import com.example.phonemanager.ui.theme.PhoneManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PhoneManagerTheme {
                val nav = rememberNavController()
                val vm: PhoneViewModel = viewModel()
                AppNav(nav, vm)
            }
        }
    }
}

@Composable
private fun AppNav(nav: NavHostController, vm: PhoneViewModel) {
    val loggedIn by vm.loggedIn.collectAsState()
    val loginError by vm.loginError.collectAsState()
    val start = if (loggedIn) "list" else "login"

    NavHost(navController = nav, startDestination = start) {
        composable("login") {
            LoginScreen(
                onLogin = { u, p ->
                    vm.login(u, p)
                    if (vm.loggedIn.value) {
                        nav.navigate("list") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                },
                errorMessage = loginError
            )
        }
        composable("list") {
            PhoneListScreen(
                vm = vm,
                onAdd = { nav.navigate("add") },
                onLogout = {
                    vm.logout()
                    nav.navigate("login") {
                        popUpTo("list") { inclusive = true }
                    }
                }
            )
        }
        composable("add") { AddPhoneScreen(vm = vm, onDone = { nav.popBackStack() }) }
    }
}
