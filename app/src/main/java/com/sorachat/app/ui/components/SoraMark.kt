package com.sorachat.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sorachat.app.R
import androidx.compose.ui.res.stringResource

@Composable
fun SoraMark(size: Int) {
    androidx.compose.foundation.Image(
        painter = painterResource(id = R.drawable.sora_logo),
        contentDescription = stringResource(R.string.logo),
        modifier = Modifier.size(size.dp),
        contentScale = ContentScale.Fit
    )
}
