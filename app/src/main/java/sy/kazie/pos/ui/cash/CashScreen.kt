package sy.kazie.pos.ui.cash

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonGroup
import androidx.compose.material3.Switch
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
import sy.kazie.pos.ui.components.ScreenTitle
import sy.kazie.pos.ui.components.SectionGap
import sy.kazie.pos.ui.theme.Plum

@Composable
fun CashScreen(
    ui: CashUi,
    customers: List<sy.kazie.pos.data.local.CustomerEntity>,
    onRecord: (String, Long, String, Boolean, String?, Long?) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit,
) {
    var type by remember { mutableStateOf("DEPOSIT") }
    var amount by remember { mutableStateOf("") }
    var party by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var cash by remember { mutableStateOf(true) }
    var linkedCustomer by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ScreenTitle("حركة الصندوق")
        SectionGap()
        val balTxt = if (ui.boxBalance >= 0) "رصيد الصندوق الحالي: ${ui.boxBalance} ل.س"
        else "رصيد الصندوق الحالي: ${-ui.boxBalance} ل.س (سالب)"
        Text(text = balTxt, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        SectionGap()
        SegmentedButtonGroup(
            selectedValue = type,
            onValueChangeRequest = { type = it },
            modifier = Modifier.fillMaxWidth(),
        ) {
            SegmentedButton(
                value = "DEPOSIT",
                onClick = {},
                label = { Text("إيداع") },
            )
            SegmentedButton(
                value = "WITHDRAWAL",
                onClick = {},
                label = { Text("دفعة") },
            )
        }
        SectionGap()
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { it.isDigit() } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("المبلغ (ل.س)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        SectionGap()
        OutlinedTextField(
            value = party,
            onValueChange = { party = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("الجهة (زبون / مورد / صندوق)") },
            singleLine = true,
        )
        SectionGap()
        if (customers.isNotEmpty()) {
            Text("الزبون المرتبط (اختياري)", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
            customers.forEach { c ->
                val balTxt2 = if (c.openingBalance >= 0) "${c.openingBalance} ل.س" else "${-c.openingBalance} ل.س"
                BigButton(
                    text = "${c.name} (رصيد $balTxt2)",
                    onClick = { linkedCustomer = c.id },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !c.isSystem || c.name == sy.kazie.pos.domain.SystemAccounts.GENERAL_CUSTOMER,
                )
                SectionGap()
            }
        }
        Switch(
            checked = cash,
            onCheckedChange = { cash = it },
            label = { Text("نقدي") },
        )
        SectionGap()
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("ملاحظة") },
            singleLine = true,
        )
        SectionGap()
        val amt = amount.toLongOrNull() ?: 0L
        BigButton(
            text = if (type == "DEPOSIT") "تسجيل إيداع" else "تسجيل دفعة",
            onClick = { if (amt > 0 && party.isNotBlank()) onRecord(type, amt, party, cash, note, linkedCustomer) },
            enabled = amt > 0 && party.isNotBlank(),
            container = sy.kazie.pos.ui.theme.Indigo,
        )
        SectionGap()
        if (ui.movements.isEmpty()) {
            Text("لا توجد حركات صندوق.")
        }
        ui.movements.forEach { m ->
            val sign = if (m.type == "DEPOSIT") "+" else "-"
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(text = "${m.party} — $sign${m.amount} ل.س")
                Text(text = m.note ?: "")
            }
            SectionGap()
            BigButton("إلغاء الحركة (تصحيح)", { onDelete(m.id) }, modifier = Modifier.fillMaxWidth())
            SectionGap()
        }
        BigOutline("رجوع", onBack)
    }
}

