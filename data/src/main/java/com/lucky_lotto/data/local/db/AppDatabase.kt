package com.lucky_lotto.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lucky_lotto.data.local.dao.KeywordDao
import com.lucky_lotto.data.local.dao.LottoRecodeDao
import com.lucky_lotto.data.local.dao.LottoRoundDao
import com.lucky_lotto.data.local.entity.KeywordEntity
import com.lucky_lotto.data.local.entity.LottoRecodeEntity
import com.lucky_lotto.data.local.entity.LottoRoundEntity

@Database(
    entities = [LottoRoundEntity::class, KeywordEntity::class, LottoRecodeEntity::class],
    version = 2
)
abstract class AppDatabase: RoomDatabase() {
    abstract fun lottoRoundDao(): LottoRoundDao
    abstract fun lottoRecodeDao(): LottoRecodeDao
    abstract fun keywordDao(): KeywordDao

    companion object {
        /**
         * v1 → v2: 회차 번호를 고유 키로. 이미 같은 회차가 두 줄이면 먼저 저장된 한 줄만 남긴다.
         * 추첨 기록(lotto_recode) · 키워드(keyword) 표는 건드리지 않는다(0009).
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM lotto_round WHERE id NOT IN (SELECT MIN(id) FROM lotto_round GROUP BY drawNumber)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_lotto_round_drawNumber` ON `lotto_round` (`drawNumber`)")
            }
        }
    }
}
