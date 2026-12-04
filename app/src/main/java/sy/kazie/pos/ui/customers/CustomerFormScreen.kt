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
import sy.kazie.pos.domain.CommitEditableCustomer
import sy.kazie.pos.ui.components.BigButton
import sy.kazie.pos.ui.components.BigOutline
import sy.kazie.pos.ui.components.ScreenTitle
import sy.kazie.pos.ui.components.SectionGap
import sy.kazie.pos.ui.theme.Indigo
import sy.kazie.pos.ui.theme.Plum

@Composable
fun CustomerFormScreen(
    customer: CustomerUi?,
    onSave: (CommitEditableCustomer) -> Unit,
    onDelete: (() -> Unit)?,
    onBack: () -> Unit,
) {
    var name by remember(customer?.name ?: "") { mutableStateOf(customer?.name ?: "") }
    var phone by remember(customer?.phone ?: "") { mutableStateOf(customer?.phone ?: "") }
    var whatsapp by remember(customer?.whatsapp ?: "") { mutableStateOf(customer?.whatsapp ?: "") }
    var note by remember(customer?.note ?: "") { mutableStateOf(customer?.note ?: "") }
    var openingText by remember(customer?.openingBalance.toString() ?: "0") {
        mutableStateOf(customer?.openingBalance.toString() ?: "0")
    }
    var limitText by remember(customer?.debtLimit.toString() ?: "0") {
        mutableStateOf(customer?.debtLimit.toString() ?: "0")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ScreenTitle(if (customer == null) "إضافة زبون" else "تعديل زبون")
        SectionGap()
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("اسم الزبون") },
            singleLine = true,
        )
        SectionGap()
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.filter { it.isDigit() } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("الهاتف (09…)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
        )
        SectionGap()
        OutlinedTextField(
            value = whatsapp,
            onValueChange = { whatsapp = it.filter { it.isDigit() } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("واتساب (اختياري)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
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
        OutlinedTextField(
            value = openingText,
            onValueChange = { openingText = it.filter { it.isDigit() } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("رصيد افتتاحي (ل.س)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        SectionGap()
        OutlinedTextField(
            value = limitText,
            onValueChange = { limitText = it.filter { it.isDigit() } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("حد الدين الأقصى (ل.س، 0 لا حد)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        SectionGap()
        val openBal = openingText.toLongOrNull() ?: 0L
        val lim = limitText.toLongOrNull() ?: 0L
        BigButton("حفظ", {
            onSave(
                CommitEditableCustomer(
                    id = customer?.id,
                    name = name,
                    phone = phone,
                    whatsapp = whatsapp.takeIf { it.isNotEmpty() },
                    note = note.takeIf { it.isNotEmpty() },
                    openingBalance = openBal,
                    debtLimit = lim,
                ),
            )
        }, container = Indigo)
        SectionGap()
        if (customer != null && onDelete != null && !customer.isSystem) {
            BigButton("حذف الزبون", onDelete, container = Plum)
            SectionGap()
        }
        BigOutline("رجوع", onBack)
    }
}

