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
import sy.kazie.pos.ui.components.BigOutline
import sy.kazie.pos.ui.components.ScreenTitle
import sy.kazie.pos.ui.components.SectionGap
import sy.kazie.pos.ui.theme.Indigo
import sy.kazie.pos.ui.theme.Plum

@Composable
fun CustomerDetailScreen(
    vm: CustomerDetailViewModel,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddSaved: () -> Unit,
    onDeleteSaved: (Long) -> Unit,
    onRecordMovement: () -> Unit,
    onBack: () -> Unit,
) {
    val (customer, movements, saved) by vm.ui

    if (customer == null) {
        Text("لم يتم العثور على الزبون")
        return
    }

    val balTxt = if (customer.openingBalance > 0) "مدين بـ ${customer.openingBalance} ل.س"
    else if (customer.openingBalance < 0) "رصيد دائن ${-customer.openingBalance} ل.س"
    else "بدون رصيد"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ScreenTitle(customer.name)
        SectionGap()
        Text(text = "${customer.phone} — $balTxt")
        if (customer.whatsapp != null) {
            Text(text = "واتساب: ${customer.whatsapp}")
        }
        if (customer.note != null) {
            Text(text = "ملاحظة: ${customer.note}")
        }
        SectionGap()
        Text("أرقام محفوظة", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        SectionGap()
        if (saved.isEmpty()) {
            Text("لا توجد أرقام محفوظة.")
        }
        saved.forEach { s ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(text = s.number, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
                val meta = buildList {
                    s.cityCode?.let { add("رمز المدينة: $it") }
                    s.operator?.let { add("الشركة: $it") }
                    s.note?.let { add("ملاحظة: $it") }
                }
                if (meta.isNotEmpty()) Text(text = meta.joinToString(" | "))
            }
            SectionGap()
            BigButton("استخدام هذا الرقم", {}, modifier = Modifier.fillMaxWidth(), enabled = false)
            SectionGap()
            BigButton("حذف الرقم", { onDeleteSaved(s.id) }, modifier = Modifier.fillMaxWidth())
            SectionGap()
        }
        BigButton("إضافة رقم محفوظ", onAddSaved, container = Indigo, modifier = Modifier.fillMaxWidth())
        SectionGap()
        Text("كشف الحساب (حركة الصندوق)", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        SectionGap()
        if (movements.isEmpty()) {
            Text("لا توجد حركات.")
        }
        movements.forEach { m ->
            val sign = if (m.type == "DEPOSIT") "+" else "-"
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(text = "${m.party} — $sign${m.amount} ل.س")
                Text(text = m.note ?: "")
            }
            SectionGap()
        }
        SectionGap()
        BigButton("تسجيل دفعة / قبض", onRecordMovement, container = Plum, modifier = Modifier.fillMaxWidth())
        SectionGap()
        BigButton("تعديل البيانات", onEdit, container = Indigo, modifier = Modifier.fillMaxWidth())
        SectionGap()
        if (!customer.isSystem) {
            BigButton("حذف الزبون", onDelete, container = Plum, modifier = Modifier.fillMaxWidth())
        } else {
            Text("حساب أساسي لا يُحذف", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
        }
        SectionGap()
        BigOutline("رجوع", onBack)
    }
}

