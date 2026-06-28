package com.example.desarrolloappmobili

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.desarrolloappmobili.ui.screens.StudentLoginPage
import com.example.desarrolloappmobili.ui.screens.CompanyHomePage
import com.example.desarrolloappmobili.ui.screens.CompanyLoginPage
import com.example.desarrolloappmobili.ui.screens.CompanyNotificationsPage
import com.example.desarrolloappmobili.ui.screens.CompanyPublishOfferPage
import com.example.desarrolloappmobili.ui.screens.CompanySettingsPage
import com.example.desarrolloappmobili.ui.screens.SelectionPage
import com.example.desarrolloappmobili.ui.screens.StudentHomePage
import com.example.desarrolloappmobili.ui.screens.StudentNotificationsPage
import com.example.desarrolloappmobili.ui.screens.StudentRegisterPage
import com.example.desarrolloappmobili.ui.screens.StudentSettingsPage
import com.example.desarrolloappmobili.ui.theme.DesarrolloAppMobilITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DesarrolloAppMobilITheme {
                AppNavigation()
            }
        }
    }
}

enum class LoginScreen {
    Selection,
    StudentLogin,
    CompanyLogin,
    StudentHome,
    CompanyHome,
    StudentSettings,
    StudentNotifications,
    StudentRegister,
    CompanySettings,
    CompanyNotifications,
    CompanyPublishOffer
}

@Composable
fun AppNavigation() {
    var currentScreen by remember { mutableStateOf(LoginScreen.Selection) }

    when (currentScreen) {
        LoginScreen.Selection -> SelectionPage(
            onStudentClick = { currentScreen = LoginScreen.StudentLogin },
            onCompanyClick = { currentScreen = LoginScreen.CompanyLogin }
        )
        LoginScreen.StudentLogin -> StudentLoginPage(
            onBack = { currentScreen = LoginScreen.Selection },
            onLoginSuccess = { currentScreen = LoginScreen.StudentHome },
            onRegisterClick = { currentScreen = LoginScreen.StudentRegister }
        )
        LoginScreen.StudentRegister -> StudentRegisterPage(
            onBack = { currentScreen = LoginScreen.StudentLogin },
            onRegisterSuccess = { currentScreen = LoginScreen.StudentLogin }
        )
        LoginScreen.CompanyLogin -> CompanyLoginPage(
            onBack = { currentScreen = LoginScreen.Selection },
            onLoginsuccess = { currentScreen = LoginScreen.CompanyHome }
        )

        LoginScreen.StudentHome -> StudentHomePage(
            onLogout = { currentScreen = LoginScreen.Selection },
            onSettingsClick = { currentScreen = LoginScreen.StudentSettings },
            onNotificationsClick = { currentScreen = LoginScreen.StudentNotifications }
        )

        LoginScreen.StudentSettings -> StudentSettingsPage(
            onBack = { currentScreen = LoginScreen.StudentHome }
        )

        LoginScreen.StudentNotifications -> StudentNotificationsPage(
            onBack = { currentScreen = LoginScreen.StudentHome }
        )

        LoginScreen.CompanyHome -> CompanyHomePage(
            onLogout = { currentScreen = LoginScreen.Selection },
            onSettingsClick = { currentScreen = LoginScreen.CompanySettings },
            onNotificationsClick = { currentScreen = LoginScreen.CompanyNotifications },
            onPublishOfferClick = { currentScreen = LoginScreen.CompanyPublishOffer }
        )

        LoginScreen.CompanySettings -> CompanySettingsPage(
            onBack = { currentScreen = LoginScreen.CompanyHome }
        )

        LoginScreen.CompanyNotifications -> CompanyNotificationsPage(
            onBack = { currentScreen = LoginScreen.CompanyHome }
        )

        LoginScreen.CompanyPublishOffer -> CompanyPublishOfferPage(
            onBack = { currentScreen = LoginScreen.CompanyHome },
            onPublishSuccess = { currentScreen = LoginScreen.CompanyHome }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    DesarrolloAppMobilITheme {
        AppNavigation()
    }
}

@Preview(showBackground = true)
@Composable
fun StudentLoginpagePreview(){
    DesarrolloAppMobilITheme {
        StudentLoginPage(onBack = {}, onLoginSuccess = {}, onRegisterClick = {})
    }
}
