package com.sorachat.app.components

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp

// Native Compose Markdown subset; no WebView. Fenced code and LaTeX are kept readable as literal blocks.
@Composable fun MarkdownText(markdown:String){
 val annotated=buildAnnotatedString {
  markdown.lines().forEachIndexed { index,line ->
   val heading=line.startsWith("#")
   val clean=if(heading) line.trimStart('#',' ') else line
   val bullet=clean.startsWith("- ") || clean.startsWith("* ")
   val content=if(bullet) "• "+clean.drop(2) else clean
   val start=length
   append(content)
   if(heading) addStyle(SpanStyle(fontWeight=FontWeight.Bold,fontSize=if(line.startsWith("# "))22.sp else 18.sp),start,length)
   if(content.startsWith("```")) addStyle(SpanStyle(color=Color(0xFF66C8FF)),start,length)
   if(index<markdown.lines().lastIndex) append("\n")
  }
 }
 SelectionContainer { Text(annotated,color=Color.White,lineHeight=23.sp) }
}
