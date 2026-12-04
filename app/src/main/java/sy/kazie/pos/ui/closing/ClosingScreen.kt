package sy.kazie.pos.closing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
fun ClosingScreen(
    confirm: String,
    onConfirm: (String) -> Unit,
    backup: Boolean,
    onBackup: (Boolean) -> Unit,
    onClose: () -> Unit,
    onBack: () -> Unit,
) {
    var word by remember { mutableStateOf(confirm) }
    var backedUp by remember(backup) { mutableStateOf(backup) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ScreenTitle("تدوير الحسابات")
        SectionGap()
        Text(
            text = "تنبيه: هذه الإجراءة لا تُرجع. يتم حذف جميع حركات الصندوق وتثبيت أرصدة العملاء كافتتاحي.",
            color = Plum,
        )
        Text(text = "تأكد من أخذ نسخة احتياطية من قاعدة البيانات قبل المتابعة.")
        SectionGap()
        Row(Modifier.fillMaxWidth()) {
            Checkbox(checked = backedUp, onCheckedChange = { backedUp = it; onBackup(it) })
            Text(text = "أجرت نسخة احتياطية من قاعدة البيانات")
        }
        SectionGap()
        OutlinedTextField(
            value = word,
            onValueChange = { word = it; onConfirm(it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("اكتب كلمة \"موافق\" للتأكيد") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true,
        )
        SectionGap()
        BigButton("تثبيت الأرصدة وتفريغ الحركات", onClose,
            enabled = word == "موافق" && backedUp, container = Plum)
        SectionGap()
        BigOutline("رجوع", onBack)
    }
}

