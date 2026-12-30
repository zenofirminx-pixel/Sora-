package com.sorachat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.ui.theme.Blue
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel
import com.sorachat.app.ui.theme.TextPrimary
import com.sorachat.app.ui.theme.Border

@Composable
fun Field(value: String, onValue: (String) -> Unit, hint: String, keyboard: KeyboardType = KeyboardType.Text, password: Boolean = false) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).border(1.dp, Border, RoundedCornerShape(14.dp)).padding(horizontal = 15.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicTextField(value, onValue, modifier = Modifier.weight(1f), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = TextPrimary, fontSize = 14.sp), cursorBrush = SolidColor(Blue), keyboardOptions = KeyboardOptions(keyboardType = keyboard), visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None, decorationBox = { inner -> if (value.isEmpty()) Text(hint, color = Muted, fontSize = 14.sp); inner() })
    }
}
