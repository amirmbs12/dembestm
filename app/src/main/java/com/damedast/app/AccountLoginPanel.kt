package com.damedast.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AccountLoginPanel() {
    var registerMode by rememberSaveable { mutableStateOf(false) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Text("حساب مهمان", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            Text(
                "برای نگهداری اطلاعات و اشتراک روی چند دستگاه، حساب کاربری بساز.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (registerMode) {
                    OutlinedButton(onClick = { registerMode = false }, modifier = Modifier.weight(1f)) { Text("ورود") }
                    Button(onClick = { registerMode = true }, modifier = Modifier.weight(1f)) { Text("ثبت‌نام") }
                } else {
                    Button(onClick = { registerMode = false }, modifier = Modifier.weight(1f)) { Text("ورود") }
                    OutlinedButton(onClick = { registerMode = true }, modifier = Modifier.weight(1f)) { Text("ثبت‌نام") }
                }
            }
            if (registerMode) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(40) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("نام نمایشی") }
                )
            }
            OutlinedTextField(
                value = phone,
                onValueChange = { value -> phone = value.filter { it.isDigit() || it == '+' || it == ' ' }.take(16) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("شماره موبایل") },
                placeholder = { Text("+98...") }
            )
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.filter(Char::isDigit).take(6) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("کد تأیید پیامکی") }
            )
            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ارسال کد و ادامه؛ به‌زودی")
            }
            Text(
                "ورود واقعی هنوز فعال نیست. برای ارسال پیامک، تأیید شماره و ساخت حساب، اتصال امن به سرور و سرویس پیامکی لازم است. این فرم فعلاً اطلاعاتی ارسال یا ذخیره نمی‌کند.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                lineHeight = 17.sp
            )
        }
    }
}
