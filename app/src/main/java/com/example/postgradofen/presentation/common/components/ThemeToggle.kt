package com.example.postgradofen.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ThemeToggle(
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isDarkTheme) 
                    Color(0xFF2A2A2A) 
                else 
                    Color(0xFFF5F5F5)
            )
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Botón FEN1 (Oscuro)
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (isDarkTheme) 
                        Color(0xFFFF6B35) 
                    else 
                        Color.Transparent
                )
                .clickable { onThemeChange(true) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.DarkMode,
                contentDescription = "Tema oscuro",
                tint = if (isDarkTheme) Color.White else Color(0xFF666666),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Oscuro",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color.White else Color(0xFF666666)
            )
        }
        
        Spacer(modifier = Modifier.width(4.dp))
        
        // Botón FEN2 (Claro)
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (!isDarkTheme) 
                        Color(0xFF2E1065) 
                    else 
                        Color.Transparent
                )
                .clickable { onThemeChange(false) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LightMode,
                contentDescription = "Tema claro",
                tint = if (!isDarkTheme) Color.White else Color(0xFF666666),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Claro",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (!isDarkTheme) Color.White else Color(0xFF666666)
            )
        }
    }
}

@Composable
fun FontSizeToggle(
    onFontSizeChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Botón A-
        IconButton(
            onClick = { onFontSizeChange(-1) },
            modifier = Modifier.size(32.dp)
        ) {
            Text(
                text = "A-",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.width(4.dp))
        
        // Botón A+
        IconButton(
            onClick = { onFontSizeChange(1) },
            modifier = Modifier.size(32.dp)
        ) {
            Text(
                text = "A+",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
