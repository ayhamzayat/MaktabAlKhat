package sy.kazie.pos.stats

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
fun StatsScreen(
    ui: OpStatResult,
    onFrom: (String) -> Unit,
    onTo: (String) -> Unit,
    onBack: () -> Unit,
) {
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ScreenTitle("إحصائيات فترة")
        SectionGap()
        OutlinedTextField(
            value = from,
            onValueChange = { from = it; onFrom(it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("من تاريخ (مللي ثانية، اختياري)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        SectionGap()
        OutlinedTextField(
            value = to,
            onValueChange = { to = it; onTo(it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("إلى تاريخ (مللي ثانية، اختياري)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        SectionGap()
        Text("إجمالي المبيعات: ${ui.totalSales} ل.س")
        Text("إجمالي العمولة: ${ui.totalCommission} ل.س")
        Text("العمولة المستحقة: ${ui.dueCommission} ل.س", color = Plum)
        Text("عدد التحويلات: ${ui.transferCount}")
        SectionGap()
        Text("حسب الشركة", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        ui.byOperator.forEach { s ->
            Text(text = "${s.operator}: ${s.count} عملية، ${s.amount} ل.س، عمولة ${s.commission}")
        }
        SectionGap()
        Text("حسب النوع", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        ui.byService.forEach { s ->
            Text(text = "${s.service}: ${s.count} عملية، ${s.amount} ل.س")
        }
        SectionGap()
        BigOutline("رجوع", onBack)
    }
}

