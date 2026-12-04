package com.example.myapplication.data

import android.content.Context
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.TransactionEntity
import com.example.myapplication.data.sms.SmsReader
import com.example.myapplication.data.sms.SmsTransactionParser
import com.example.myapplication.data.sms.TransactionDeduplicator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SmsRepository(private val appContext: Context) {

    private val dao = AppDatabase.get(appContext).transactionDao()

    fun observeAll(): Flow<List<TransactionEntity>> = dao.observeAll()

    suspend fun sync(): Int = withContext(Dispatchers.IO) {
        val entities = mutableListOf<TransactionEntity>()
        val linkKeysBySmsId = mutableMapOf<Long, Set<String>>()
        for (sms in SmsReader.readInbox(appContext)) {
            val parsed = SmsTransactionParser.parse(sms.body) ?: continue
            linkKeysBySmsId[sms.id] = parsed.linkKeys
            entities += TransactionEntity(
                smsId = sms.id,
                bank = sms.address,
                amountMinor = parsed.amountMinor,
                isCredit = parsed.isCredit,
                timestampMillis = sms.timestampMillis,
                category = parsed.category.name
            )
        }
        val unique = TransactionDeduplicator.dedupe(entities, linkKeysBySmsId)
        dao.replaceAll(unique)
        unique.size
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        dao.clear()
    }
}
