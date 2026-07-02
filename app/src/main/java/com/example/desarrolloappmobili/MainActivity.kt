package com.example.desarrolloappmobili

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.desarrolloappmobili.data.SessionManager
import com.example.desarrolloappmobili.data.UserSession
import com.example.desarrolloappmobili.ui.screens.*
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
    CompanyRegister,
    CompanySettings,
    CompanyNotifications,
    CompanyPublishOffer,
    CompanyEditOffer,
    CompanyViewOffers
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
        LoginScreen.StudentRegister -> StudentRegister(
            onBack = { currentScreen = LoginScreen.StudentLogin },
            onRegisterSuccess = { currentScreen = LoginScreen.StudentLogin }
        )
        LoginScreen.CompanyLogin -> CompanyLoginPage(
            onBack = { currentScreen = LoginScreen.Selection },
            onLoginsuccess = { currentScreen = LoginScreen.CompanyHome }
            ,onRegisterClick = { currentScreen = LoginScreen.CompanyRegister }
        )
        LoginScreen.CompanyRegister -> CompanyRegister(
            onBack = { currentScreen = LoginScreen.CompanyLogin },
            onRegisterSuccess = { currentScreen = LoginScreen.CompanyLogin }
        )

        LoginScreen.StudentHome -> StudentHomePage(
            onLogout = { 
                SessionManager.cerrarSesion()
                currentScreen = LoginScreen.Selection 
            },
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
            onLogout = { 
                UserSession.cerrarSesion()
                currentScreen = LoginScreen.Selection 
            },
            onSettingsClick = { currentScreen = LoginScreen.CompanySettings },
            onNotificationsClick = { currentScreen = LoginScreen.CompanyNotifications },
            onPublishOfferClick = { currentScreen = LoginScreen.CompanyPublishOffer },
            onEditOfferClick = { currentScreen = LoginScreen.CompanyEditOffer },
            onViewOffersClick = { currentScreen = LoginScreen.CompanyViewOffers }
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

        LoginScreen.CompanyEditOffer -> CompanyEditOfferPage(
            onBack = { currentScreen = LoginScreen.CompanyHome },
            onEditSuccess = { currentScreen = LoginScreen.CompanyHome }
        )

        LoginScreen.CompanyViewOffers -> CompanyViewOffersPage(
            onBack = { currentScreen = LoginScreen.CompanyHome }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AplicationPreview() {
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
