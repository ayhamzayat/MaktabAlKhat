package sy.kazie.pos.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import sy.kazie.pos.ui.components.BigButton
import sy.kazie.pos.ui.components.OperationGrid
import sy.kazie.pos.ui.components.OperationGridItem
import sy.kazie.pos.ui.components.ScreenTitle
import sy.kazie.pos.ui.components.SectionGap
import sy.kazie.pos.ui.theme.KazieDeep
import sy.kazie.pos.ui.theme.KazieGold
import sy.kazie.pos.ui.theme.KazieGreen

@Composable
fun HomeScreen(
    demo: Boolean,
    due: Long,
    onNew: () -> Unit,
    onCustomers: () -> Unit,
    onDebts: () -> Unit,
    onCash: () -> Unit,
    onStats: () -> Unit,
    onClosing: () -> Unit,
    onBackup: () -> Unit,
    onAbout: () -> Unit,
    onLog: () -> Unit,
    onCommission: () -> Unit,
    onSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = androidx.compose.material3.RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
            ) {
                Text(
                    text = "kazie",
                    style = MaterialTheme.typography.headlineLarge,
                    color = KazieDeep,
                )
                SectionGap()
                Text(
                    text = "نقاط البيع والاتصالات — محاسبة محلية",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KazieDeep,
                )
                SectionGap()
                if (demo) {
                    AssistChip(onClick = {}, label = { Text("وضع تجريبي: يعرض الكود دون تنفيذه") })
                    SectionGap()
                }
                Text("عمولة مستحقة: $due ل.س", style = MaterialTheme.typography.titleLarge, color = KazieGold)
            }
        }
        SectionGap()
        SectionGap()
        Text("العمليات السريعة", style = MaterialTheme.typography.titleMedium, color = KazieDeep)
        SectionGap()
        OperationGrid(
            items = listOf(
                OperationGridItem("وحدات سيرياتيل", KazieGreen, onNew),
                OperationGridItem("وحدات MTN", KazieGreen, onNew),
                OperationGridItem("كاش سيرياتيل", KazieGold, onNew),
                OperationGridItem("كاش MTN", KazieGold, onNew),
                OperationGridItem("فاتورة سيرياتيل", KazieDeep, onNew),
                OperationGridItem("فاتورة MTN", KazieDeep, onNew),
                OperationGridItem("إيداع / دفعة للصندوق", KazieGreen, onCash),
                OperationGridItem("الزبائن والديون", KazieDeep, onCustomers),
                OperationGridItem("قائمة الديون", KazieDeep, onDebts),
                OperationGridItem("السجل", KazieDeep, onLog),
                OperationGridItem("التقارير", KazieDeep, onStats),
                OperationGridItem("النسخ الاحتياطي", KazieDeep, onBackup),
            ),
            onItemClick = { },
        )
        SectionGap()
        SectionGap()
        BigButton("إرسال العمولة المستحقة", onCommission, container = KazieGold)
        SectionGap()
        BigButton("تدوير الحسابات", onClosing, container = KazieDeep)
        SectionGap()
        BigButton("عن التطبيق والشروط", onAbout, container = KazieDeep)
        SectionGap()
        BigButton("الإعدادات والأكواد", onSettings, container = KazieDeep)
    }
}
