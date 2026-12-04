package sy.kazie.pos.data.local

import androidx.room.Database
import androidx.room.Migration
import androidx.room.RoomDatabase
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        OperationEntity::class,
        CommissionBatchEntity::class,
        CustomerEntity::class,
        CustomerSavedNumberEntity::class,
        CashMovementEntity::class,
        DenominationEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun operations(): OperationDao
    abstract fun batches(): CommissionBatchDao
    abstract fun customers(): CustomerDao
    abstract fun savedNumbers(): SavedNumberDao
    abstract fun cashMovements(): CashMovementDao
    abstract fun denominations(): DenominationDao

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS customers (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    phone TEXT NOT NULL DEFAULT '',
                    whatsapp TEXT,
                    note TEXT,
                    openingBalance INTEGER NOT NULL DEFAULT 0,
                    debtLimit INTEGER NOT NULL DEFAULT 0,
                    createdAt INTEGER NOT NULL DEFAULT 0,
                    kind TEXT NOT NULL DEFAULT 'CUSTOMER',
                    isSystem INTEGER NOT NULL DEFAULT 0,
                    isActive INTEGER NOT NULL DEFAULT 1
                )
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS index_customers_phone ON customers (phone)
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS customer_saved_numbers (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    customerId INTEGER NOT NULL,
                    number TEXT NOT NULL,
                    cityCode TEXT,
                    operator TEXT,
                    note TEXT,
                    FOREIGN KEY (customerId) REFERENCES customers (id) ON DELETE CASCADE
                )
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_customer_saved_numbers_customerId ON customer_saved_numbers (customerId)
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS cash_movements (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    createdAt INTEGER NOT NULL,
                    type TEXT NOT NULL,
                    amount INTEGER NOT NULL,
                    party TEXT NOT NULL,
                    cash INTEGER NOT NULL,
                    note TEXT,
                    linkedCustomerId INTEGER,
                    linkedOperationId INTEGER
                )
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS denominations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    operator TEXT NOT NULL,
                    face INTEGER NOT NULL,
                    price REAL NOT NULL,
                    active INTEGER NOT NULL DEFAULT 1,
                    updatedAt INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent(),
            )
            database.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS index_denominations_operator_face ON denominations (operator, face)
                """.trimIndent(),
            )
        }
    }
}

