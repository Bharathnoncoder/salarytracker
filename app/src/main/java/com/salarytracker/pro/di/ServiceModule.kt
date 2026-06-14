package com.salarytracker.pro.di

import com.salarytracker.pro.data.db.dao.BankTransactionDao
import com.salarytracker.pro.data.db.dao.SalaryCycleDao
import com.salarytracker.pro.data.preferences.AppPreferences
import com.salarytracker.pro.domain.service.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {

    @Provides @Singleton
    fun providePdfParserService(): PdfParserService = PdfParserService()

    @Provides @Singleton
    fun provideDuplicateDetectionService(
        dao: BankTransactionDao
    ): DuplicateDetectionService = DuplicateDetectionService(dao)

    @Provides @Singleton
    fun provideExpenseCategorizationService(): ExpenseCategorizationService =
        ExpenseCategorizationService()

    @Provides @Singleton
    fun provideSalaryDetectionService(): SalaryDetectionService = SalaryDetectionService()

    @Provides @Singleton
    fun provideSalaryCycleService(): SalaryCycleService = SalaryCycleService()

    @Provides @Singleton
    fun provideTransactionImportService(
        pdfParserService: PdfParserService,
        duplicateDetectionService: DuplicateDetectionService,
        categorizationService: ExpenseCategorizationService,
        salaryDetectionService: SalaryDetectionService,
        salaryCycleService: SalaryCycleService,
        bankTransactionDao: BankTransactionDao,
        salaryCycleDao: SalaryCycleDao
    ): TransactionImportService = TransactionImportService(
        pdfParserService,
        duplicateDetectionService,
        categorizationService,
        salaryDetectionService,
        salaryCycleService,
        bankTransactionDao,
        salaryCycleDao
    )
}
