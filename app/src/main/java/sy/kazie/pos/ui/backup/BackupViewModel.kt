package sy.kazie.pos.backup

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import sy.kazie.pos.data.local.AppDatabase

class BackupViewModel(private val context: Context, private val db: AppDatabase) : ViewModel() {

    private val dbFile = context.databasePath("alkhat.db")
    private val _message = MutableStateFlow("")
    val message = _message.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), "")

    private val _reminder = MutableStateFlow(false)
    val reminder = _reminder.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), false)

    fun checkReminder() {
        val pref = context.getSharedPreferences("alkhat_pref", Context.MODE_PRIVATE)
        val last = pref.getLong("last_backup", 0)
        _reminder.value = last == 0L || System.currentTimeMillis() - last > 7L * 24 * 60 * 60 * 1000
    }

    fun markBackedUp() {
        context.getSharedPreferences("alkhat_pref", Context.MODE_PRIVATE)
            .edit().putLong("last_backup", System.currentTimeMillis()).apply()
        _reminder.value = false
    }

    fun exportTo(uri: Uri) = viewModelScope.launch {
        try {
            withContext(Dispatchers.Default) {
                context.contentResolver.openOutputStream(uri, "w")?.use { out ->
                    FileInputStream(dbFile).use { in -> in.copyTo(out) }
                }
            }
            _message.value = "تم تصدير نسخة الاحتياط إلى الملف المختار."
            markBackedUp()
        } catch (e: IOException) {
            _message.value = "فشل التصدير: ${e.message}"
        }
    }

    fun importFrom(uri: Uri) = viewModelScope.launch {
        try {
            withContext(Dispatchers.Default) {
                context.contentResolver.openInputStream(uri)?.use { in ->
                    FileOutputStream(dbFile).use { out -> in.copyTo(out) }
                }
            }
            _message.value = "تم الاستيراد واستبدال البيانات الحالية. يرجى إعادة تشغيل التطبيق."
        } catch (e: IOException) {
            _message.value = "فشل الاستيراد: ${e.message}"
        }
    }

    fun defaultExportFile(): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        return File(dir, "alkhat_backup_${System.currentTimeMillis()}.db")
    }
}

