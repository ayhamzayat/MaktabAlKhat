package sy.kazie.pos.pin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import sy.kazie.pos.ui.components.BigButton
import sy.kazie.pos.ui.components.BigOutline
import sy.kazie.pos.ui.components.ScreenTitle
import sy.kazie.pos.ui.components.SectionGap
import sy.kazie.pos.ui.theme.Plum

@Composable
fun PinScreen(
    ui: PinUi,
    onInput: (String) -> Unit,
    onAttempt: () -> Unit,
    onSetPin: (String) -> Unit,
    onClearPin: () -> Unit,
    onUnlock: () -> Unit,
    onBack: () -> Unit,
) {
    var entered by remember { mutableStateOf("") }

    LaunchedEffect(ui.unlock) {
        if (ui.unlock) onUnlock()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ScreenTitle(if (ui.stored == null || ui.stored.isEmpty()) "قفل التطبيق بالرمز" else "إدخال رمز القفل")
        SectionGap()
        if (ui.stored == null || ui.stored.isEmpty()) {
            Text("لا يوجد رمز قفل حالياً. يمكن تعيين رمز مكوّن من 4 خانات لفتح التطبيق.")
            SectionGap()
            OutlinedTextField(
                value = entered,
                onValueChange = { entered = it; onInput(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("الرمز الجديد (4 أرقام)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                maxLength = 4,
            )
            SectionGap()
            BigButton("تعيين الرمز", { if (entered.length == 4) onSetPin(entered) },
                enabled = entered.length == 4, container = sy.kazie.pos.ui.theme.Indigo)
            SectionGap()
            BigOutline("متابعة بدون رمز", onUnlock)
        } else {
            Text("أدخل رمز القفل مكوّن من 4 خانات.")
            SectionGap()
            if (ui.error.isNotEmpty()) {
                Text(text = ui.error, color = Plum)
                SectionGap()
            }
            OutlinedTextField(
                value = entered,
                onValueChange = { entered = it; onInput(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("الرمز") },
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                maxLength = 4,
            )
            SectionGap()
            BigButton("فتح", onAttempt, enabled = entered.length == 4, container = sy.kazie.pos.ui.theme.Indigo)
            SectionGap()
            BigButton("تغيير الرمز", { if (entered.length == 4) onSetPin(entered) }, container = Plum)
            SectionGap()
            BigButton("مسح الرمز والبيانات المحلية", onClearPin, container = Plum)
            SectionGap()
            Text("استعادة الرمز require مسح بيانات التطبيق من إعدادات الجهاز.", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
        }
        SectionGap()
        BigOutline("رجوع", onBack)
    }
}

