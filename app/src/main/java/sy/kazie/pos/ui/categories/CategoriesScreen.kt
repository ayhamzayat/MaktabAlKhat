package sy.kazie.pos.categories

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import sy.kazie.pos.data.local.DenominationEntity
import sy.kazie.pos.domain.Operator
import sy.kazie.pos.ui.components.BigButton
import sy.kazie.pos.ui.components.ScreenTitle
import sy.kazie.pos.ui.components.SectionGap
import sy.kazie.pos.ui.theme.Indigo
import sy.kazie.pos.ui.theme.Plum

@Composable
fun CategoriesScreen(
    syriatel: List<DenominationEntity>,
    mtn: List<DenominationEntity>,
    onUpdate: (Long, Double, Boolean) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ScreenTitle("فئات التعبئة والأسعار")
        SectionGap()
        section("سيرياتيل", Operator.SYRIATEL.name, syriatel, onUpdate)
        SectionGap()
        section("MTN", Operator.MTN.name, mtn, onUpdate)
        SectionGap()
        BigOutline("رجوع", onBack)
    }
}

@Composable
private fun section(title: String, op: String, items: List<DenominationEntity>,
                    onUpdate: (Long, Double, Boolean) -> Unit) {
    Text(text = title, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
    SectionGap()
    if (items.isEmpty()) {
        Text("لا توجد فئات.")
        SectionGap()
        return
    }
    items.forEach { d ->
        key(d.id) {
            var price by remember(d.id) { mutableStateOf(d.price.toString()) }
            var active by remember(d.id) { mutableStateOf(d.active) }
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(text = "قيمة ${d.face} — سعر ${d.price}")
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("السعر الجديد (ل.س)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                SectionGap()
                Switch(checked = active, onCheckedChange = { active = it },
                    label = { Text("مفعّل") })
                SectionGap()
                val p = price.toDoubleOrNull() ?: d.price
                BigButton("تحديث", { onUpdate(d.id, p, active) },
                    modifier = Modifier.fillMaxWidth(), container = Indigo)
                SectionGap()
            }
        }
    }
}

