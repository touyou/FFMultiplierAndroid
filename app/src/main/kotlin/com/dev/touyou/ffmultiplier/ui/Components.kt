package com.dev.touyou.ffmultiplier.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat

const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.dev.touyou.ffmultiplier"

fun shareText(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "$text $PLAY_STORE_URL")
    }
    context.startActivity(Intent.createChooser(send, null))
}

/** 塗りの大きいボタン。prominent でないものは枠の薄い色で控えめにする。 */
@Composable
fun FFButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = FFColor.green,
    prominent: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = if (prominent) {
            // ダークの ff_green は明るいので白文字だと読めない。onPrimary はダークで黒になる
            ButtonDefaults.buttonColors(containerColor = tint, contentColor = MaterialTheme.colorScheme.onPrimary)
        } else {
            // 半透明のままだとダークの明るい背景(ff_white)に溶けるので、ff_white_background の上で不透明にする
            ButtonDefaults.buttonColors(
                containerColor = tint.copy(alpha = 0.18f).compositeOver(FFColor.whiteBackground),
                contentColor = tint,
            )
        },
        contentPadding = ButtonDefaults.ContentPadding,
    ) {
        Text(text, fontFamily = FFFont.jostBold, fontSize = 17.sp, modifier = Modifier.padding(vertical = 6.dp))
    }
}

data class ScoreLine(val rank: Int, val score: Int, val title: String)

/** ローカル / オンラインのランキング一覧。空なら "No Data"。 */
@Composable
fun ScoreList(rows: List<ScoreLine>, modifier: Modifier = Modifier) {
    if (rows.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No Data", fontFamily = FFFont.jostBold, fontSize = 20.sp, color = FFColor.white)
        }
        return
    }
    val numberFormat = remember { NumberFormat.getIntegerInstance() }
    LazyColumn(modifier.fillMaxSize()) {
        itemsIndexed(rows) { index, line ->
            if (index > 0) HorizontalDivider(color = FFColor.white.copy(alpha = 0.15f))
            ScoreRow(line, numberFormat)
        }
    }
}

@Composable
private fun ScoreRow(line: ScoreLine, numberFormat: NumberFormat) {
    val faint = FFColor.white.copy(alpha = 0.6f)
    val tabularNumbers = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            numberFormat.format(line.rank),
            fontFamily = FFFont.jostMedium,
            fontSize = 14.sp,
            color = faint,
            textAlign = TextAlign.End,
            style = tabularNumbers,
            modifier = Modifier.alignByBaseline().widthIn(min = 28.dp),
        )
        Text(
            line.title,
            fontFamily = FFFont.jostMedium,
            fontSize = 17.sp,
            color = FFColor.white,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.alignByBaseline().weight(1f),
        )
        Row(
            modifier = Modifier.alignByBaseline(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                numberFormat.format(line.score),
                fontFamily = FFFont.jostBold,
                fontSize = 22.sp,
                color = FFColor.white,
                style = tabularNumbers,
                modifier = Modifier.alignByBaseline(),
            )
            Text("pt", fontFamily = FFFont.jostMedium, fontSize = 12.sp, color = faint, modifier = Modifier.alignByBaseline())
        }
    }
}

/** ランキング用の名前入力。OK で normalizedName 前の生文字列を返す。 */
@Composable
fun NameDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("register name") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("please set your username")
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    placeholder = { Text("user name") },
                )
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(name) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

