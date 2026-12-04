package sy.kazie.pos.ui.debts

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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import sy.kazie.pos.ui.components.BigButton
import sy.kazie.pos.ui.components.ScreenTitle
import sy.kazie.pos.ui.components.SectionGap
import sy.kazie.pos.ui.theme.Plum

@Composable
fun DebtsScreen(
    ui: List<DebtRow>,
    onReceipt: (Long, Long) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ScreenTitle("قائمة الديون")
        SectionGap()
        if (ui.isEmpty()) {
            Text("لا يوجد زبائن عليهم أرصدة مستحقة.")
            SectionGap()
        }
        ui.forEach { row ->
            key(row.id) {
                var amount by remember(row.id) { mutableStateOf("") }
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${row.name} — ${row.phone}",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                    )
                    val balTxt = if (row.overLimit) "رصيد: ${row.balance} ل.س (تجاوز حد الدين)"
                    else "رصيد: ${row.balance} ل.س"
                    Text(text = balTxt, color = if (row.overLimit) Plum else null)
                }
                SectionGap()
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { it.isDigit() } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("مبلغ القبض (ل.س)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                SectionGap()
                val amt = amount.toLongOrNull() ?: 0L
                BigButton("قبض", { if (amt > 0) onReceipt(row.id, amt) },
                    modifier = Modifier.fillMaxWidth(), enabled = amt > 0)
                SectionGap()
            }
        }
        BigOutline("رجوع", onBack)
    }
}

