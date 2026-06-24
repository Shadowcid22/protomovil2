package com.example.desarrolloappmobili.ui.screens

import android.R.attr.onClick
import android.widget.Button
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.R
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import com.example.desarrolloappmobili.ui.theme.Azul
import com.example.desarrolloappmobili.ui.theme.AzulLogo
import com.example.desarrolloappmobili.ui.theme.AzulProfundo
import com.example.desarrolloappmobili.ui.theme.BlancoEstelar
import com.example.desarrolloappmobili.ui.theme.Cielito
import com.example.desarrolloappmobili.ui.theme.Negro_Hater
@Composable
fun BackgroundWrapper(content: @Composable ColumnScope.() -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Negro_Hater,Cielito )
                )
            ),
    ) {
        content()
    }
}

@Composable
fun AppLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.logo2),
        contentDescription = "App Logo",
        modifier = modifier
            .size(200.dp)
            .clip(CircleShape)
    )
}
@Composable
fun ButtonClass(modifier: Modifier = Modifier, Texto: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AzulLogo,
            contentColor = Amarriloo
        ),
        border = BorderStroke(1.5.dp, Amarriloo),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
    ) {
        Text(
            text = Texto,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ButtonClass2(modifier: Modifier = Modifier, Texto: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Amarriloo,
            contentColor = AzulProfundo
        ),
        border = BorderStroke(1.5.dp, AzulLogo),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
    ) {
        Text(
            text = Texto,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}