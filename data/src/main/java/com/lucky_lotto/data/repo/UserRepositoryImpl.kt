package com.lucky_lotto.data.repo

import com.lucky_lotto.data.datastore.UserDataStore
import com.lucky_lotto.data.local.dao.KeywordDao
import com.lucky_lotto.data.local.entity.KeywordEntity
import com.lucky_lotto.domain.lotto.GosuCondition
import com.lucky_lotto.domain.lotto.ReviewRule
import com.lucky_lotto.domain.model.Keyword
import com.lucky_lotto.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val keywordDao: KeywordDao,
    private val userDataStore: UserDataStore,
) : UserRepository {
    override fun keywords(): Flow<List<Keyword>> = keywordDao.observeAll().map { list -> list.map { it.toDomain() } }

    /** 처음 써 보는 키워드만 저장한다 */
    override suspend fun addKeyword(title: String) {
        val t = title.trim()
        if (t.isNotEmpty() && keywordDao.count(t) == 0) keywordDao.insert(KeywordEntity(id = 0, title = t))
    }

    override suspend fun deleteKeyword(id: Int) = keywordDao.delete(id)

    override val gosuCondition: Flow<GosuCondition> = userDataStore.gosuCondition.map { GosuCondition.decode(it) }
    override suspend fun saveGosuCondition(condition: GosuCondition) = userDataStore.setGosuCondition(condition.encode())

    override val cameraAsked: Flow<Boolean> = userDataStore.cameraAsked
    override suspend fun setCameraAsked() = userDataStore.setCameraAsked()

    override suspend fun lastRecommendDay(): String = userDataStore.lastRecommendDay.first()
    override suspend fun setLastRecommendDay(day: String) = userDataStore.setLastRecommendDay(day)

    override suspend fun addDraw() = userDataStore.addDraw()
    override suspend fun isReviewDue(): Boolean = ReviewRule.isDue(userDataStore.drawCount.first(), userDataStore.reviewAsked.first())
    override suspend fun setReviewAsked() = userDataStore.setReviewAsked()

    override suspend fun lastAdShownAt(): Long = userDataStore.lastAdShownAt.first()
    override suspend fun setLastAdShownAt(millis: Long) = userDataStore.setLastAdShownAt(millis)
}
