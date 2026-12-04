package sy.kazie.pos

import android.content.Context
import androidx.room.Room
import sy.kazie.pos.data.local.AppDatabase
import sy.kazie.pos.data.local.SecretStore
import sy.kazie.pos.data.local.SettingsStore
import sy.kazie.pos.data.telephony.SimRepository
import sy.kazie.pos.data.telephony.UssdExecutor

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext

    val db: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "alkhat.db",
    ).addMigrations(AppDatabase.MIGRATION_1_2)
      .fallbackToDestructiveMigration()
      .build()

    val settings = SettingsStore(context.applicationContext)
    val secrets = SecretStore(context.applicationContext)
    val sims = SimRepository(context.applicationContext)
    val ussd = UssdExecutor(context.applicationContext)
}

