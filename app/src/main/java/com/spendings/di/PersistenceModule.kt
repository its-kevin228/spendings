package com.spendings.di

import android.content.Context
import androidx.room.Room
import com.spendings.data.local.SpendingsDatabase
import com.spendings.data.local.dao.ExpenseDao
import com.spendings.data.local.dao.SavingsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PersistenceModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SpendingsDatabase {
        return Room.databaseBuilder(
            context,
            SpendingsDatabase::class.java,
            "spendings.db",
        ).build()
    }

    @Provides
    fun provideExpenseDao(database: SpendingsDatabase): ExpenseDao = database.expenseDao()

    @Provides
    fun provideSavingsDao(database: SpendingsDatabase): SavingsDao = database.savingsDao()
}
