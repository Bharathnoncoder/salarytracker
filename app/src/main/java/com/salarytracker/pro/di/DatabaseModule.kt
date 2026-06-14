package com.salarytracker.pro.di

import android.content.Context
import androidx.room.Room
import com.salarytracker.pro.data.db.AppDatabase
import com.salarytracker.pro.data.db.DatabaseEncryption
import com.salarytracker.pro.data.db.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        encryption: DatabaseEncryption
    ): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .openHelperFactory(encryption.getSupportFactory())
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides fun provideSalaryDao(db: AppDatabase): SalaryDao = db.salaryDao()
    @Provides fun provideExpenseDao(db: AppDatabase): ExpenseDao = db.expenseDao()
    @Provides fun provideSavingsDao(db: AppDatabase): SavingsDao = db.savingsDao()
    @Provides fun provideLoanDao(db: AppDatabase): LoanDao = db.loanDao()
    @Provides fun provideInvestmentDao(db: AppDatabase): InvestmentDao = db.investmentDao()
    @Provides fun provideBudgetDao(db: AppDatabase): BudgetDao = db.budgetDao()
    @Provides fun provideBankTransactionDao(db: AppDatabase): BankTransactionDao = db.bankTransactionDao()
    @Provides fun provideSalaryCycleDao(db: AppDatabase): SalaryCycleDao = db.salaryCycleDao()
}
