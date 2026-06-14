package com.salarytracker.pro.data.db

import android.content.Context
import com.salarytracker.pro.security.CryptoManager
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseEncryption @Inject constructor(
    private val context: Context,
    private val cryptoManager: CryptoManager
) {

    fun getSupportFactory(): SupportOpenHelperFactory {
        val passphrase = cryptoManager.getDatabasePassphrase()
        return SupportOpenHelperFactory(passphrase)
    }
}
