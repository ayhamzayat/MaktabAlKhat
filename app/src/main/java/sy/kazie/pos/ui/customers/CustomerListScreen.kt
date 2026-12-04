package sy.kazie.pos.ui.customers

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
import sy.kazie.pos.ui.theme.Indigo
import sy.kazie.pos.ui.theme.Plum

@Composable
fun CustomerListScreen(
    ui: List<CustomerUi>,
    onSearch: (String) -> Unit,
    onAdd: () -> Unit,
    onEdit: (CustomerUi) -> Unit,
    onDelete: (Long) -> Unit,
    onCustomerSelected: (Long) -> Unit,
    onBack: () -> Unit,
) {
    var search by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ScreenTitle("الزبائن")
        SectionGap()
        OutlinedTextField(
            value = search,
            onValueChange = {
                search = it
                onSearch(it)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("بحث باسم الزبون أو الهاتف") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true,
        )
        SectionGap()
        if (ui.isEmpty()) {
            Text("لا يوجد زبائن.", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
            SectionGap()
        }
        BigButton("إضافة زبون جديد", onAdd, container = Indigo)
        SectionGap()
        ui.forEach { c ->
            val over = if (c.overLimit) " (تجاوز حد الدين)" else ""
            val balTxt = if (c.balance > 0) "مدين بـ ${c.balance} ل.س"
            else if (c.balance < 0) "رصيد دائن ${-c.balance} ل.س"
            else "بدون رصيد"
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${c.name}${over}",
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                )
                Text(text = "${c.phone} — $balTxt")
            }
            SectionGap()
            BigButton("فتح كشف الحساب", { onCustomerSelected(c.id) }, modifier = Modifier.fillMaxWidth())
            SectionGap()
            BigButton("تعديل", { onEdit(c) }, modifier = Modifier.fillMaxWidth(), container = Plum)
            SectionGap()
            if (!c.isSystem) {
                BigButton("حذف", { onDelete(c.id) }, modifier = Modifier.fillMaxWidth())
            } else {
                Text("حساب أساسي لا يُحذف", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
            }
            SectionGap()
        }
        BigOutline("رجوع", onBack)
    }
}

