package io.github.alissonjr98.mylibrary.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.alissonjr98.mylibrary.data.local.MyLibraryDatabase
import io.github.alissonjr98.mylibrary.data.local.dao.BookDao
import io.github.alissonjr98.mylibrary.data.local.dao.PriceRecordDao
import io.github.alissonjr98.mylibrary.data.local.dao.ReadingGoalDao
import io.github.alissonjr98.mylibrary.data.repository.BookRepositoryImpl
import io.github.alissonjr98.mylibrary.data.repository.PriceRepositoryImpl
import io.github.alissonjr98.mylibrary.data.repository.ReadingGoalRepositoryImpl
import io.github.alissonjr98.mylibrary.domain.repository.BookRepository
import io.github.alissonjr98.mylibrary.domain.repository.PriceRepository
import io.github.alissonjr98.mylibrary.domain.repository.ReadingGoalRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MyLibraryDatabase =
        Room.databaseBuilder(
            context,
            MyLibraryDatabase::class.java,
            MyLibraryDatabase.DATABASE_NAME
        )
            .addMigrations(*MyLibraryDatabase.MIGRATIONS)
            .build()

    @Provides
    fun provideBookDao(db: MyLibraryDatabase): BookDao = db.bookDao()

    @Provides
    fun providePriceRecordDao(db: MyLibraryDatabase): PriceRecordDao = db.priceRecordDao()

    @Provides
    fun provideReadingGoalDao(db: MyLibraryDatabase): ReadingGoalDao = db.readingGoalDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBookRepository(impl: BookRepositoryImpl): BookRepository

    @Binds
    @Singleton
    abstract fun bindPriceRepository(impl: PriceRepositoryImpl): PriceRepository

    @Binds
    @Singleton
    abstract fun bindReadingGoalRepository(impl: ReadingGoalRepositoryImpl): ReadingGoalRepository
}
