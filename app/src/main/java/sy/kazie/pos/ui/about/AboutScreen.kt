package sy.kazie.pos.about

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
import androidx.compose.ui.unit.dp
import sy.kazie.pos.ui.components.BigButton
import sy.kazie.pos.ui.components.BigOutline
import sy.kazie.pos.ui.components.ScreenTitle
import sy.kazie.pos.ui.components.SectionGap
import sy.kazie.pos.ui.theme.Indigo
import sy.kazie.pos.ui.theme.Plum

@Composable
fun AboutScreen(
    terms: String,
    onSaveTerms: (String) -> Unit,
    onBack: () -> Unit,
) {
    var text by remember(terms) { mutableStateOf(terms) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ScreenTitle("عن التطبيق")
        SectionGap()
        Text(text = "kazie — نقطة بيع واتصالات مع محاسبة محلية على الجهاز.")
        Text(text = "الإصدار 1.0.0 — جميع البيانات تُخزّن على هذا الجهاز فقط.")
        SectionGap()
        Text("شروط الاستخدام (يكتبها صاحب المكتب)", color = Plum)
        OutlinedTextField(
            value = text,
            onValueChange = { text = it; onTermsChange(it) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("نص الشروط") },
        )
        SectionGap()
        BigButton("حفظ الشروط", { onSaveTerms(text) }, container = Indigo)
        SectionGap()
        BigOutline("رجوع", onBack)
    }
}

