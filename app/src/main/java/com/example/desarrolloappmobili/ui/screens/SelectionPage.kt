package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SelectionPage(onStudentClick: () -> Unit, onCompanyClick: () -> Unit) {
    BackgroundWrapper {
        Spacer(modifier = Modifier.height(150.dp))
        AppLogo()
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            "Practicas Profesionales",
            fontSize = 33.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(40.dp))

        Button(
            modifier = Modifier
                .padding(vertical = 10.dp)
                .size(300.dp, 70.dp),
            onClick = onStudentClick
        ) {
            Text("Soy Estudiante", fontSize = 22.sp)
        }

        Text(
            "o",
            fontSize = 20.sp,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Button(
            modifier = Modifier
                .padding(vertical = 10.dp)
                .size(300.dp, 70.dp),
            onClick = onCompanyClick
        ) {
            Text("Soy Empresario", fontSize = 22.sp)
        }
    }
}