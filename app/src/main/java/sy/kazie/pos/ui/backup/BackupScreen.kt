package sy.kazie.pos.backup

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import sy.kazie.pos.ui.components.BigButton
import sy.kazie.pos.ui.components.BigOutline
import sy.kazie.pos.ui.components.ScreenTitle
import sy.kazie.pos.ui.components.SectionGap
import sy.kazie.pos.ui.theme.Plum

@Composable
fun BackupScreen(
    vm: BackupViewModel,
    onBack: () -> Unit,
) {
    val message by vm.message
    val reminder by vm.reminder

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/x-sqlite3"),
    ) { uri: android.net.Uri? -> if (uri != null) vm.exportTo(uri) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: android.net.Uri? -> if (uri != null) vm.importFrom(uri) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ScreenTitle("النسخ الاحتياطي")
        SectionGap()
        Text(text = "جميع البيانات محفوظة على هذا الجهاز فقط. مسؤولية النسخ الاحتياطي تقع عليك.")
        SectionGap()
        if (reminder) {
            Text(text = "تمرّ أكثر من 7 أيام منذ آخر نسخة احتياطية. يرجى تصدير نسخة الآن.", color = Plum)
            SectionGap()
        }
        BigButton("تصدير قاعدة البيانات إلى ملف", {
            exportLauncher.launch(Intent.createChooser(null, "اختر ملف وجهة التصدير").putExtra(
                android.content.Intent.EXTRA_TITLE,
                "alkhat_backup.db",
            ))
        })
        SectionGap()
        BigButton("استيراد من ملف (يستبدل البيانات الحالية)", {
            importLauncher.launch(arrayOf("*/*"))
        }, container = Plum)
        SectionGap()
        BigButton("سجّل أن النسخة تم أخذها", { vm.markBackedUp() }, container = sy.kazie.pos.ui.theme.Indigo)
        SectionGap()
        if (message.isNotEmpty()) {
            Text(text = message, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
            SectionGap()
        }
        BigOutline("رجوع", onBack)
    }
}

