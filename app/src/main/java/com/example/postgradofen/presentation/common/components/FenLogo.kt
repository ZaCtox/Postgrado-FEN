package com.example.postgradofen.presentation.common.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.postgradofen.presentation.theme.FenColors
import com.example.postgradofen.R

@Composable
fun FenLogo(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Usar imagen del logo según el tema
        Image(
            painter = painterResource(
                id = if (isDarkTheme) R.drawable.fen1 else R.drawable.fen2
            ),
            contentDescription = "Logo FEN",
            modifier = Modifier.size(120.dp),
            contentScale = ContentScale.Fit
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Sección derecha - Texto descriptivo
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "FACULTAD",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = FenColors.OrangeVibrant,
                textAlign = TextAlign.Start
            )
            Text(
                text = "ECONOMÍA Y NEGOCIOS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = FenColors.OrangeVibrant,
                textAlign = TextAlign.Start
            )
            Text(
                text = "UTALCA",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) 
                    FenColors.PurpleLight 
                else 
                    FenColors.PurpleDark,
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
fun FenLogoCompact(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Usar imagen del logo compacto según el tema
        Image(
            painter = painterResource(
                id = if (isDarkTheme) R.drawable.fen1 else R.drawable.fen2
            ),
            contentDescription = "Logo FEN",
            modifier = Modifier.size(60.dp),
            contentScale = ContentScale.Fit
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // Texto compacto
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "FACULTAD ECONOMÍA Y NEGOCIOS",
                fontSize = 8.sp,
                fontWeight = FontWeight.Medium,
                color = FenColors.OrangeVibrant,
                textAlign = TextAlign.Start
            )
            Text(
                text = "UTALCA",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) 
                    FenColors.PurpleLight 
                else 
                    FenColors.PurpleDark,
                textAlign = TextAlign.Start
            )
        }
    }
}
