package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.ui.theme.Amarriloo

@Composable
fun SelectionPage(onStudentClick: () -> Unit, onCompanyClick: () -> Unit, onInstitutionClick: () -> Unit) {
    BackgroundWrapper {
        Spacer(modifier = Modifier.height(150.dp))
        AppLogo()
        Spacer(modifier = Modifier.height(20.dp))
        
        Text(
            text = "Prácticas profesionales para enseñanza media",
            fontSize = 33.sp,
            fontWeight = FontWeight.Bold,
            color = Amarriloo,
            textAlign = TextAlign.Center,
            lineHeight = 35.sp,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(40.dp))

        ButtonClass(
            modifier = Modifier.align(CenterHorizontally),
            onClick = onStudentClick, 
            Texto = "Soy Estudiante"
        )

        Spacer(modifier = Modifier.height(10.dp))

        ButtonClass(
            modifier = Modifier.align(CenterHorizontally),
            Texto = "Soy Empresario",
            onClick = onCompanyClick
        )

        Spacer(modifier = Modifier.height(10.dp))

        ButtonClass(
            modifier = Modifier.align(CenterHorizontally).width(175.dp),
            Texto = "Soy Institución Educativa",
            onClick = onInstitutionClick
        )
    }
}