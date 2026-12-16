package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {
    @Query("SELECT * FROM cards WHERE isDemo = :isDemo ORDER BY sortOrder ASC, id ASC")
    fun observeCards(isDemo: Boolean): Flow<List<CardEntity>>

    @Query("SELECT COUNT(*) FROM cards WHERE isDemo = :isDemo")
    suspend fun countCards(isDemo: Boolean): Int

    @Query("SELECT * FROM cards WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: CardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<CardEntity>)

    @Update
    suspend fun update(card: CardEntity)

    @Query("DELETE FROM cards WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM cards WHERE isDemo = 1 AND designPreset LIKE 'ID_%'")
    suspend fun countDemoWithRealArt(): Int

    @Query("DELETE FROM cards WHERE isDemo = 1")
    suspend fun clearDemoCards()

    @Query("DELETE FROM cards WHERE isDemo = 0")
    suspend fun clearUserCards()
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE isDemo = :isDemo ORDER BY timestampMillis DESC, id DESC")
    fun observeTransactions(isDemo: Boolean): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions WHERE isDemo = :isDemo")
    suspend fun countTransactions(isDemo: Boolean): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tx: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(txs: List<TransactionEntity>)

    @Update
    suspend fun update(tx: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM transactions WHERE isDemo = 0")
    suspend fun clearUserTransactions()
}

@Dao
interface BillDao {
    @Query("SELECT * FROM bills WHERE isDemo = :isDemo ORDER BY isOverdue DESC, isPaidThisMonth ASC, dueDay ASC")
    fun observeBills(isDemo: Boolean): Flow<List<BillEntity>>

    @Query("SELECT COUNT(*) FROM bills WHERE isDemo = :isDemo")
    suspend fun countBills(isDemo: Boolean): Int

    @Query("SELECT * FROM bills WHERE name = :name AND isDemo = :isDemo LIMIT 1")
    suspend fun findByName(name: String, isDemo: Boolean): BillEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bill: BillEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bills: List<BillEntity>)

    @Update
    suspend fun update(bill: BillEntity)

    @Query("DELETE FROM bills WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM bills WHERE isDemo = 1 AND iconKey = 'pln'")
    suspend fun countDemoWithBrandLogos(): Int

    @Query("DELETE FROM bills WHERE isDemo = 1")
    suspend fun clearDemoBills()

    @Query("DELETE FROM bills WHERE isDemo = 0")
    suspend fun clearUserBills()
}

@Dao
interface AssetDao {
    @Query("SELECT * FROM assets WHERE isDemo = :isDemo ORDER BY value DESC")
    fun observeAssets(isDemo: Boolean): Flow<List<AssetEntity>>

    @Query("SELECT COUNT(*) FROM assets WHERE isDemo = :isDemo")
    suspend fun countAssets(isDemo: Boolean): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(asset: AssetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(assets: List<AssetEntity>)

    @Update
    suspend fun update(asset: AssetEntity)

    @Query("DELETE FROM assets WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM assets WHERE isDemo = 0")
    suspend fun clearUserAssets()
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE isDemo = :isDemo ORDER BY isCompleted ASC, id ASC")
    fun observeGoals(isDemo: Boolean): Flow<List<GoalEntity>>

    @Query("SELECT COUNT(*) FROM goals WHERE isDemo = :isDemo")
    suspend fun countGoals(isDemo: Boolean): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: GoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(goals: List<GoalEntity>)

    @Update
    suspend fun update(goal: GoalEntity)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM goals WHERE isDemo = 0")
    suspend fun clearUserGoals()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY id ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface BillInsightDao {
    @Query("SELECT * FROM bill_insights WHERE isDemo = :isDemo AND isDismissed = 0 ORDER BY id ASC")
    fun observeActive(isDemo: Boolean): Flow<List<BillInsightEntity>>

    @Query("SELECT COUNT(*) FROM bill_insights WHERE isDemo = :isDemo")
    suspend fun count(isDemo: Boolean): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<BillInsightEntity>)

    @Query("UPDATE bill_insights SET isDismissed = 1 WHERE id = :id")
    suspend fun dismiss(id: Long)

    @Query("UPDATE bill_insights SET isDismissed = 0 WHERE isDemo = 1")
    suspend fun resetDemoInsights()
}
