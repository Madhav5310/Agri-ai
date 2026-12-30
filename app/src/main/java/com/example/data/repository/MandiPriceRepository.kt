package com.example.data.repository

import com.example.data.local.MandiPrice
import com.example.data.local.MandiPriceDao
import kotlinx.coroutines.flow.Flow

/**
 * Repository to store and manage local mandi crop prices so farmers can view them offline.
 */
class MandiPriceRepository(private val mandiPriceDao: MandiPriceDao) {

    /**
     * Observe all cached local mandi prices in real-time.
     */
    val allMandiPrices: Flow<List<MandiPrice>> = mandiPriceDao.getAllMandiPrices()

    /**
     * Get a specific mandi price entry by ID offline.
     */
    suspend fun getMandiPriceById(id: String): MandiPrice? {
        return mandiPriceDao.getMandiPriceById(id)
    }

    /**
     * Search local offline mandi prices by crop name, mandi name, or state.
     */
    fun searchMandiPrices(query: String): Flow<List<MandiPrice>> {
        return mandiPriceDao.searchMandiPrices(query)
    }

    /**
     * Filter local offline mandi prices by state.
     */
    fun getMandiPricesByState(state: String): Flow<List<MandiPrice>> {
        return mandiPriceDao.getMandiPricesByState(state)
    }

    /**
     * Insert or update a single local mandi price record for offline viewing.
     */
    suspend fun insertMandiPrice(price: MandiPrice) {
        mandiPriceDao.insertMandiPrice(price)
    }

    /**
     * Bulk insert or update local mandi price records (e.g., when syncing online prices to local DB).
     */
    suspend fun insertMandiPrices(prices: List<MandiPrice>) {
        mandiPriceDao.insertMandiPrices(prices)
    }

    /**
     * Delete a specific local mandi price entry by ID.
     */
    suspend fun deleteMandiPriceById(id: String) {
        mandiPriceDao.deleteMandiPriceById(id)
    }

    /**
     * Clear all cached mandi prices from local Room storage.
     */
    suspend fun clearMandiPrices() {
        mandiPriceDao.clearMandiPrices()
    }
}
