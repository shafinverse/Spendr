package com.shafin.spendr.data

import com.shafin.spendr.data.db.BudgetEntity
import com.shafin.spendr.data.db.SpendrDatabase
import com.shafin.spendr.data.db.TransactionEntity

class SpendrRepository(db: SpendrDatabase) {
    private val tx = db.transactionDao()
    private val cat = db.categoryDao()
    private val bud = db.budgetDao()

    fun total(type: String, r: DateRange) = tx.observeTotal(type, r.start, r.end)
    fun transactions(r: DateRange) = tx.observeBetween(r.start, r.end)
    fun recent(limit: Int) = tx.observeRecent(limit)
    fun categoryTotals(type: String, r: DateRange) = tx.observeCategoryTotals(type, r.start, r.end)

    fun allCategories() = cat.observeAll()
    fun categories(type: String) = cat.observeByType(type)

    suspend fun add(t: TransactionEntity) = tx.insert(t)
    suspend fun delete(t: TransactionEntity) = tx.delete(t)
    suspend fun restore(t: TransactionEntity) = tx.insert(t)

    fun budgets(month: String) = bud.observeMonth(month)
    suspend fun setBudget(b: BudgetEntity) = bud.upsert(b)
}
