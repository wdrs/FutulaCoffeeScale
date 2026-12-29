package com.tomatishe.futulacoffeescale

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Entity(tableName = "weight_history")
data class WeightRecordDbEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    @ColumnInfo(name = "brew_date") val brewDate: Long,
    @ColumnInfo(name = "weight_unit") val weightUnit: String,
    @ColumnInfo(name = "dose_record") val doseRecord: Float,
    @ColumnInfo(name = "weight_record") val weightRecord: Float,
    @ColumnInfo(name = "weight_log") val weightLog: String,
    @ColumnInfo(name = "flow_rate") val flowRate: Float,
    @ColumnInfo(name = "flow_rate_avg") val flowRateAvg: Float,
    @ColumnInfo(name = "flow_rate_log") val flowRateLog: String,
    @ColumnInfo(name = "time_string") val timeString: String,
    @ColumnInfo(name = "brew_ratio_string") val brewRatioString: String,
)

@Entity(
    tableName = "weight_history_extra",
    foreignKeys = [
        ForeignKey(
            entity = WeightRecordDbEntity::class,
            parentColumns = ["id"],
            childColumns = ["weight_id"]
        )
    ]
)
data class WeightRecordDbEntityExtra(
    @PrimaryKey(autoGenerate = true) val id: Long,
    @ColumnInfo(name = "weight_id") val weightId: Long,
    @ColumnInfo(name = "coffee_bean") val coffeeBean: String?,
    @ColumnInfo(name = "coffee_grinder") val coffeeGrinder: String?,
    @ColumnInfo(name = "coffee_grinder_level") val coffeeGrinderLevel: String?,
    @ColumnInfo(name = "gadget_name") val gadgetName: String?,
    @ColumnInfo(name = "water_temp") val waterTemp: String?,
    @ColumnInfo(name = "extra_info") val extraInfo: String?,
    @ColumnInfo(name = "coffee_roaster") val coffeeRoaster: String?,
    @ColumnInfo(name = "rating") val rating: Int?,
)

data class WeightRecordInfoTuple(
    val id: Long,
    @ColumnInfo(name = "brew_date") val brewDate: Long,
    @ColumnInfo(name = "weight_unit") val weightUnit: String,
    @ColumnInfo(name = "dose_record") val doseRecord: Float,
    @ColumnInfo(name = "weight_record") val weightRecord: Float,
    @ColumnInfo(name = "weight_log") val weightLog: String,
    @ColumnInfo(name = "flow_rate") val flowRate: Float,
    @ColumnInfo(name = "flow_rate_avg") val flowRateAvg: Float,
    @ColumnInfo(name = "flow_rate_log") val flowRateLog: String,
    @ColumnInfo(name = "time_string") val timeString: String,
    @ColumnInfo(name = "brew_ratio_string") val brewRatioString: String,
)

data class WeightRecordInfoTupleExtra(
    val id: Long,
    @ColumnInfo(name = "weight_id") val weightId: Long,
    @ColumnInfo(name = "coffee_bean") val coffeeBean: String?,
    @ColumnInfo(name = "coffee_grinder") val coffeeGrinder: String?,
    @ColumnInfo(name = "coffee_grinder_level") val coffeeGrinderLevel: String?,
    @ColumnInfo(name = "gadget_name") val gadgetName: String?,
    @ColumnInfo(name = "water_temp") val waterTemp: String?,
    @ColumnInfo(name = "extra_info") val extraInfo: String?,
    @ColumnInfo(name = "coffee_roaster") val coffeeRoaster: String?,
    @ColumnInfo(name = "rating") val rating: Int?,
)

data class RatedBrewTuple(
    val id: Long,
    @ColumnInfo(name = "brew_date") val brewDate: Long,
    @ColumnInfo(name = "weight_unit") val weightUnit: String,
    @ColumnInfo(name = "dose_record") val doseRecord: Float,
    @ColumnInfo(name = "weight_record") val weightRecord: Float,
    @ColumnInfo(name = "time_string") val timeString: String,
    val rating: Int,
    @ColumnInfo(name = "coffee_bean") val coffeeBean: String?,
)

data class BrewCountByPeriod(
    val period: String,
    @ColumnInfo(name = "brew_count") val brewCount: Int
)

data class WeightRecordInfoTupleBeans(
    @ColumnInfo(name = "coffee_bean") val coffeeBean: String?,
)

data class WeightRecordInfoTupleRoasters(
    @ColumnInfo(name = "coffee_roaster") val coffeeRoaster: String?,
)

data class WeightRecordInfoTupleGrinders(
    @ColumnInfo(name = "coffee_grinder") val coffeeGrinder: String?,
)

data class WeightRecordInfoTupleGrindLevels(
    @ColumnInfo(name = "coffee_grinder_level") val coffeeGrinderLevel: String?,
)

data class WeightRecordInfoTupleGadgets(
    @ColumnInfo(name = "gadget_name") val gadgetName: String?,
)

data class WeightRecordInfoTupleWaterTemps(
    @ColumnInfo(name = "water_temp") val waterTemp: String?,
)

data class WeightRecord(
    val brewDate: Long,
    val weightUnit: String,
    val doseRecord: Float,
    val weightRecord: Float,
    val weightLog: String,
    val flowRate: Float,
    val flowRateAvg: Float,
    val flowRateLog: String,
    val timeString: String,
    val brewRatioString: String,
) {

    fun toWeightRecordDbEntity(): WeightRecordDbEntity = WeightRecordDbEntity(
        id = 0,
        brewDate = brewDate,
        weightUnit = weightUnit,
        doseRecord = doseRecord,
        weightRecord = weightRecord,
        weightLog = weightLog,
        flowRate = flowRate,
        flowRateAvg = flowRateAvg,
        flowRateLog = flowRateLog,
        timeString = timeString,
        brewRatioString = brewRatioString,
    )
}

data class WeightRecordExtra(
    val weightId: Long,
    val coffeeBean: String?,
    val coffeeGrinder: String?,
    val coffeeGrinderLevel: String?,
    val gadgetName: String?,
    val waterTemp: String?,
    val extraInfo: String?,
    val coffeeRoaster: String?,
    val rating: Int?,
) {

    fun toWeightRecordDbEntityExtra(): WeightRecordDbEntityExtra = WeightRecordDbEntityExtra(
        id = 0,
        weightId = weightId,
        coffeeBean = coffeeBean,
        coffeeGrinder = coffeeGrinder,
        coffeeGrinderLevel = coffeeGrinderLevel,
        gadgetName = gadgetName,
        waterTemp = waterTemp,
        extraInfo = extraInfo,
        coffeeRoaster = coffeeRoaster,
        rating = rating,
    )
}


@Dao
interface WeightRecordDao {
    @Insert(entity = WeightRecordDbEntity::class)
    fun insertWeightRecordData(weightRecord: WeightRecordDbEntity): Long

    @Query(
        "SELECT id, brew_date, weight_unit, dose_record, weight_record,\n " +
                "weight_log, flow_rate, flow_rate_avg, flow_rate_log,\n" +
                "time_string, brew_ratio_string FROM weight_history \n" +
                "ORDER BY id DESC"
    )
    fun getAllWeightRecordData(): List<WeightRecordInfoTuple>

    @Query(
        "SELECT id, brew_date, weight_unit, dose_record, weight_record,\n " +
                "weight_log, flow_rate, flow_rate_avg, flow_rate_log,\n" +
                "time_string, brew_ratio_string FROM weight_history \n" +
                "WHERE id = :wightRecordId"
    )
    fun getOneWeightRecordDataById(wightRecordId: Long): WeightRecordInfoTuple?

    @Query(
        "SELECT wh.id, wh.brew_date, wh.weight_unit, wh.dose_record, wh.weight_record,\n " +
                "wh.weight_log, wh.flow_rate, wh.flow_rate_avg, wh.flow_rate_log,\n" +
                "wh.time_string, wh.brew_ratio_string\n" +
                "FROM weight_history wh\n" +
                "INNER JOIN weight_history_extra whe ON wh.id = whe.weight_id\n" +
                "WHERE LOWER(whe.coffee_bean) LIKE '%' || :searchString || '%'\n" +
                "OR LOWER(whe.coffee_grinder) LIKE '%' || :searchString || '%'\n" +
                "OR LOWER(whe.gadget_name) LIKE '%' || :searchString || '%'\n" +
                "OR LOWER(whe.extra_info) LIKE '%' || :searchString || '%'\n" +
                "OR LOWER(whe.coffee_roaster) LIKE '%' || :searchString || '%'\n" +
                "ORDER BY wh.id DESC"
    )
    fun searchInWeightRecordsMain(searchString: String): List<WeightRecordInfoTuple>

    @Query("DELETE FROM weight_history WHERE id = :wightRecordId")
    fun deleteWeightRecordDataById(wightRecordId: Long)

    @Query(
        "SELECT wh.id, wh.brew_date, wh.weight_unit, wh.dose_record, wh.weight_record, " +
                "wh.time_string, whe.rating, whe.coffee_bean " +
                "FROM weight_history wh " +
                "INNER JOIN weight_history_extra whe ON wh.id = whe.weight_id " +
                "WHERE whe.rating IS NOT NULL AND whe.rating > 0 " +
                "ORDER BY whe.rating DESC, wh.brew_date DESC"
    )
    fun getBrewsSortedByRating(): List<RatedBrewTuple>

    @Query("SELECT COUNT(*) FROM weight_history")
    fun getTotalBrewCount(): Int

    @Query(
        "SELECT strftime('%Y-%m-%d', brew_date/1000, 'unixepoch', 'localtime') as period, " +
                "COUNT(*) as brew_count FROM weight_history " +
                "GROUP BY period ORDER BY period DESC LIMIT 30"
    )
    fun getBrewCountByDay(): List<BrewCountByPeriod>

    // Weeks are identified by the date of their Monday, so a week spanning New Year stays whole
    @Query(
        "SELECT strftime('%Y-%m-%d', brew_date/1000, 'unixepoch', 'localtime', " +
                "'weekday 0', '-6 days') as period, " +
                "COUNT(*) as brew_count FROM weight_history " +
                "GROUP BY period ORDER BY period DESC LIMIT 12"
    )
    fun getBrewCountByWeek(): List<BrewCountByPeriod>

    @Query(
        "SELECT strftime('%Y-%m', brew_date/1000, 'unixepoch', 'localtime') as period, " +
                "COUNT(*) as brew_count FROM weight_history " +
                "GROUP BY period ORDER BY period DESC LIMIT 12"
    )
    fun getBrewCountByMonth(): List<BrewCountByPeriod>
}

@Dao
interface WeightRecordExtraDao {
    @Insert(entity = WeightRecordDbEntityExtra::class)
    fun insertWeightRecordExtraData(weightRecordExtra: WeightRecordDbEntityExtra)

    @Query(
        "SELECT id, weight_id, coffee_bean, coffee_grinder, coffee_grinder_level,\n " +
                "gadget_name, water_temp, extra_info, coffee_roaster, rating\n" +
                "FROM weight_history_extra \n" +
                "ORDER BY id DESC"
    )
    fun getAllWeightRecordExtraData(): List<WeightRecordInfoTupleExtra>

    @Query(
        "SELECT id, weight_id, coffee_bean, coffee_grinder, coffee_grinder_level,\n " +
                "gadget_name, water_temp, extra_info, coffee_roaster, rating\n" +
                "FROM weight_history_extra \n" +
                "WHERE id = :weightExtraRecordId"
    )
    fun getOneWeightRecordExtraDataById(weightExtraRecordId: Long): WeightRecordInfoTupleExtra?

    @Query(
        "UPDATE weight_history_extra\n" +
                "SET weight_id = :weightId, coffee_bean = :coffeeBean,\n" +
                "coffee_grinder = :coffeeGrinder, coffee_grinder_level = :coffeeGrinderLevel,\n" +
                "gadget_name = :gadgetName, water_temp = :waterTemp, extra_info = :extraInfo,\n" +
                "coffee_roaster = :coffeeRoaster, rating = :rating WHERE id = :weightExtraRecordId"
    )
    fun updateWeightRecordExtraDataById(
        weightExtraRecordId: Long,
        weightId: Long,
        coffeeBean: String?,
        coffeeGrinder: String?,
        coffeeGrinderLevel: String?,
        gadgetName: String?,
        waterTemp: String?,
        extraInfo: String?,
        coffeeRoaster: String?,
        rating: Int?,
    )

    @Query(
        "SELECT id, weight_id, coffee_bean, coffee_grinder, coffee_grinder_level,\n " +
                "gadget_name, water_temp, extra_info, coffee_roaster, rating\n" +
                "FROM weight_history_extra \n" +
                "WHERE weight_id = :weightRecordId"
    )
    fun getOneWeightRecordExtraDataByWeightId(weightRecordId: Long): WeightRecordInfoTupleExtra?

    @Query(
        "SELECT id, weight_id, coffee_bean, coffee_grinder, coffee_grinder_level,\n " +
                "gadget_name, water_temp, extra_info, coffee_roaster, rating\n" +
                "FROM weight_history_extra \n" +
                "WHERE LOWER(coffee_bean) LIKE '%' || :searchString || '%'\n" +
                "OR LOWER(coffee_grinder) LIKE '%' || :searchString || '%'\n" +
                "OR LOWER(gadget_name) LIKE '%' || :searchString || '%'\n" +
                "OR LOWER(extra_info) LIKE '%' || :searchString || '%'\n" +
                "OR LOWER(coffee_roaster) LIKE '%' || :searchString || '%'\n" +
                "ORDER BY id DESC"
    )
    fun searchInWeightRecords(searchString: String): List<WeightRecordInfoTupleExtra>

    @Query(
        "SELECT DISTINCT coffee_bean FROM weight_history_extra WHERE length(coffee_bean)>0 ORDER BY coffee_bean"
    )
    fun getDistinctCoffeeBeans(): List<WeightRecordInfoTupleBeans>

    @Query(
        "SELECT DISTINCT coffee_roaster FROM weight_history_extra WHERE length(coffee_roaster)>0 ORDER BY coffee_roaster"
    )
    fun getDistinctCoffeeRoasters(): List<WeightRecordInfoTupleRoasters>

    @Query(
        "SELECT DISTINCT coffee_grinder FROM weight_history_extra WHERE length(coffee_grinder)>0 ORDER BY coffee_grinder"
    )
    fun getDistinctGrinders(): List<WeightRecordInfoTupleGrinders>

    @Query(
        "SELECT DISTINCT coffee_grinder_level FROM weight_history_extra WHERE length(coffee_grinder_level)>0 ORDER BY coffee_grinder_level"
    )
    fun getDistinctGrinderLevels(): List<WeightRecordInfoTupleGrindLevels>

    @Query(
        "SELECT DISTINCT gadget_name FROM weight_history_extra WHERE length(gadget_name)>0 ORDER BY gadget_name"
    )
    fun getDistinctGadgets(): List<WeightRecordInfoTupleGadgets>

    @Query(
        "SELECT DISTINCT water_temp FROM weight_history_extra WHERE length(water_temp)>0 ORDER BY water_temp"
    )
    fun getDistinctWaterTemps(): List<WeightRecordInfoTupleWaterTemps>

    @Query("DELETE FROM weight_history_extra WHERE id = :weightExtraRecordId")
    fun deleteWeightRecordExtraDataById(weightExtraRecordId: Long)

    @Query("DELETE FROM weight_history_extra WHERE weight_id = :weightRecordId")
    fun deleteWeightRecordExtraDataByWeightId(weightRecordId: Long)
}

@Database(
    version = 4,
    entities = [
        WeightRecordDbEntity::class,
        WeightRecordDbEntityExtra::class,
    ],
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun getWeightRecordDao(): WeightRecordDao
    abstract fun getWeightRecordExtraDao(): WeightRecordExtraDao
}

object Dependencies {

    private lateinit var applicationContext: Context

    fun init(context: Context) {
        applicationContext = context
    }

    private val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `weight_history_extra`" +
                        "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `weight_id` INTEGER NOT NULL," +
                        " `coffee_bean` TEXT, `coffee_grinder` TEXT, `coffee_grinder_level` TEXT," +
                        " `gadget_name` TEXT, `water_temp` TEXT, `extra_info` TEXT," +
                        " FOREIGN KEY(`weight_id`) REFERENCES `weight_history`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION )"
            )
        }
    }

    private val MIGRATION_2_3: Migration = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE `weight_history_extra` ADD COLUMN `coffee_roaster` TEXT"
            )
            db.execSQL(
                "UPDATE `weight_history_extra` SET `coffee_roaster`=''"
            )
        }
    }

    private val MIGRATION_3_4: Migration = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `weight_history_extra` ADD COLUMN `rating` INTEGER")
        }
    }

    private val MIGRATION_1_3: Migration = object : Migration(1, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `weight_history_extra`" +
                        "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `weight_id` INTEGER NOT NULL," +
                        " `coffee_bean` TEXT, `coffee_grinder` TEXT, `coffee_grinder_level` TEXT," +
                        " `gadget_name` TEXT, `water_temp` TEXT, `extra_info` TEXT, `coffee_roaster` TEXT," +
                        " FOREIGN KEY(`weight_id`) REFERENCES `weight_history`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION )"
            )
        }
    }

    val appDatabase: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext, AppDatabase::class.java, "futula_coffee_scale_database.db"
        ).allowMainThreadQueries()
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_1_3, MIGRATION_3_4)
            .build()
    }

    val weightRecordRepository: WeightRecordRepository by lazy {
        WeightRecordRepository(appDatabase.getWeightRecordDao())
    }

    val weightRecordRepositoryExtra: WeightRecordRepositoryExtra by lazy {
        WeightRecordRepositoryExtra(appDatabase.getWeightRecordExtraDao())
    }
}

class WeightRecordRepository(private val weightRecordDao: WeightRecordDao) {

    suspend fun insertWeightRecordData(weightRecordDbEntity: WeightRecordDbEntity): Long {
        return weightRecordDao.insertWeightRecordData(weightRecordDbEntity)
    }

    suspend fun getAllWeightRecordData(): List<WeightRecordInfoTuple> {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordDao.getAllWeightRecordData()
        }
    }

    suspend fun getOneWeightRecordDataById(id: Long): WeightRecordInfoTuple? {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordDao.getOneWeightRecordDataById(id)
        }
    }

    suspend fun searchInWeightRecordsMainByString(searchString: String): List<WeightRecordInfoTuple> {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordDao.searchInWeightRecordsMain(searchString.lowercase())
        }
    }

    suspend fun deleteWeightRecordDataById(id: Long) {
        withContext(Dispatchers.IO) {
            weightRecordDao.deleteWeightRecordDataById(id)
        }
    }

    suspend fun getTotalBrewCount(): Int {
        return withContext(Dispatchers.IO) {
            weightRecordDao.getTotalBrewCount()
        }
    }

    suspend fun getBrewsSortedByRating(): List<RatedBrewTuple> {
        return withContext(Dispatchers.IO) {
            weightRecordDao.getBrewsSortedByRating()
        }
    }

    suspend fun getBrewCountByDay(): List<BrewCountByPeriod> {
        return withContext(Dispatchers.IO) {
            weightRecordDao.getBrewCountByDay()
        }
    }

    suspend fun getBrewCountByWeek(): List<BrewCountByPeriod> {
        return withContext(Dispatchers.IO) {
            weightRecordDao.getBrewCountByWeek()
        }
    }

    suspend fun getBrewCountByMonth(): List<BrewCountByPeriod> {
        return withContext(Dispatchers.IO) {
            weightRecordDao.getBrewCountByMonth()
        }
    }
}

class WeightRecordRepositoryExtra(private val weightRecordExtraDao: WeightRecordExtraDao) {

    suspend fun insertWeightRecordExtraData(weightRecordDbEntityExtra: WeightRecordDbEntityExtra) {
        weightRecordExtraDao.insertWeightRecordExtraData(weightRecordDbEntityExtra)
    }

    suspend fun getAllWeightRecordExtraData(): List<WeightRecordInfoTupleExtra> {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordExtraDao.getAllWeightRecordExtraData()
        }
    }

    suspend fun getOneWeightRecordExtraDataById(id: Long): WeightRecordInfoTupleExtra? {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordExtraDao.getOneWeightRecordExtraDataById(id)
        }
    }

    suspend fun updateWeightRecordExtraDataById(
        weightExtraRecordId: Long,
        weightRecordDbEntityExtra: WeightRecordDbEntityExtra
    ) {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordExtraDao.updateWeightRecordExtraDataById(
                weightExtraRecordId,
                weightRecordDbEntityExtra.weightId,
                weightRecordDbEntityExtra.coffeeBean,
                weightRecordDbEntityExtra.coffeeGrinder,
                weightRecordDbEntityExtra.coffeeGrinderLevel,
                weightRecordDbEntityExtra.gadgetName,
                weightRecordDbEntityExtra.waterTemp,
                weightRecordDbEntityExtra.extraInfo,
                weightRecordDbEntityExtra.coffeeRoaster,
                weightRecordDbEntityExtra.rating,
            )
        }
    }

    suspend fun getOneWeightRecordExtraDataByWeightId(id: Long): WeightRecordInfoTupleExtra? {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordExtraDao.getOneWeightRecordExtraDataByWeightId(id)
        }
    }

    suspend fun searchInWeightRecordsByString(searchString: String): List<WeightRecordInfoTupleExtra> {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordExtraDao.searchInWeightRecords(searchString.lowercase())
        }
    }

    suspend fun getDistinctCoffeeBeans(): List<WeightRecordInfoTupleBeans> {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordExtraDao.getDistinctCoffeeBeans()
        }
    }

    suspend fun getDistinctCoffeeRoasters(): List<WeightRecordInfoTupleRoasters> {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordExtraDao.getDistinctCoffeeRoasters()
        }
    }

    suspend fun getDistinctGrinders(): List<WeightRecordInfoTupleGrinders> {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordExtraDao.getDistinctGrinders()
        }
    }

    suspend fun getDistinctGrinderLevels(): List<WeightRecordInfoTupleGrindLevels> {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordExtraDao.getDistinctGrinderLevels()
        }
    }

    suspend fun getDistinctGadgets(): List<WeightRecordInfoTupleGadgets> {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordExtraDao.getDistinctGadgets()
        }
    }

    suspend fun getDistinctWaterTemps(): List<WeightRecordInfoTupleWaterTemps> {
        return withContext(Dispatchers.IO) {
            return@withContext weightRecordExtraDao.getDistinctWaterTemps()
        }
    }

    suspend fun deleteWeightRecordExtraDataById(id: Long) {
        withContext(Dispatchers.IO) {
            weightRecordExtraDao.deleteWeightRecordExtraDataById(id)
        }
    }

    suspend fun deleteWeightRecordExtraDataByWeightId(id: Long) {
        withContext(Dispatchers.IO) {
            weightRecordExtraDao.deleteWeightRecordExtraDataByWeightId(id)
        }
    }
}
