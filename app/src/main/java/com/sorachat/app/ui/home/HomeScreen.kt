package com.sorachat.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseUser
import com.sorachat.app.model.Conversation
import com.sorachat.app.ui.history.ConversationRow
import com.sorachat.app.ui.theme.Blue
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel
import com.sorachat.app.ui.theme.TextPrimary
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R
import com.sorachat.app.ui.theme.Border

@Composable
fun HomeScreen(user: FirebaseUser, items: List<Conversation>, loading: Boolean, onNew: () -> Unit, onOpen: (Conversation) -> Unit, onHistory: () -> Unit, onError: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(22.dp))
        Text(stringResource(R.string.home_title), color = TextPrimary, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).border(1.dp, Border, RoundedCornerShape(18.dp)).clickable { onNew() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.write_to_sora), color = Muted, modifier = Modifier.weight(1f), fontSize = 14.sp)
            Box(Modifier.size(38.dp).background(Blue, CircleShape), Alignment.Center) { Icon(Icons.Default.Send, null, tint = Color.White) }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionTile(stringResource(R.string.ask_question), Icons.Default.ChatBubbleOutline, Modifier.weight(1f), onNew)
            ActionTile(stringResource(R.string.analyze_file), Icons.Default.AttachFile, Modifier.weight(1f), onNew)
            ActionTile(stringResource(R.string.understand_image), Icons.Default.Image, Modifier.weight(1f), onNew)
        }
        Spacer(Modifier.height(26.dp))
        Row(verticalAlignment = Alignment.CenterVertically) { Text(stringResource(R.string.recent), color = TextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); TextButton(onClick = onHistory) { Text(stringResource(R.string.see_all), color = Cyan) } }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Blue)
        items.take(4).forEach { ConversationRow(it, onClick = { onOpen(it) }) }
        if (items.isEmpty() && !loading) Text(stringResource(R.string.no_recent), color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun ActionTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Border, RoundedCornerShape(15.dp)).clickable(onClick = onClick).padding(vertical = 17.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(25.dp)); Spacer(Modifier.height(10.dp)); Text(title, color = TextPrimary, fontSize = 11.sp, lineHeight = 14.sp)
    }
}
