package io.github.alissonjr98.mylibrary.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.alissonjr98.mylibrary.data.backup.BackupSerializer
import io.github.alissonjr98.mylibrary.data.preferences.AppSettings
import io.github.alissonjr98.mylibrary.data.preferences.AppSettingsPreferences
import io.github.alissonjr98.mylibrary.data.preferences.ThemeMode
import io.github.alissonjr98.mylibrary.data.preferences.UpdatePreferences
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.PriceRecord
import io.github.alissonjr98.mylibrary.domain.model.PriceSource
import io.github.alissonjr98.mylibrary.domain.model.ReadingGoal
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus
import io.github.alissonjr98.mylibrary.domain.model.StoreType
import io.github.alissonjr98.mylibrary.domain.repository.BookRepository
import io.github.alissonjr98.mylibrary.domain.repository.PriceRepository
import io.github.alissonjr98.mylibrary.domain.repository.ReadingGoalRepository
import io.github.alissonjr98.mylibrary.domain.updater.AppUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appSettingsPreferences: AppSettingsPreferences,
    private val updatePreferences: UpdatePreferences,
    private val bookRepository: BookRepository,
    private val priceRepository: PriceRepository,
    private val goalRepository: ReadingGoalRepository,
    val appUpdater: AppUpdater
) : ViewModel() {

    val settings: StateFlow<AppSettings> = appSettingsPreferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private val _wifiOnly = MutableStateFlow(false)
    val wifiOnly: StateFlow<Boolean> = _wifiOnly.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            _wifiOnly.value = updatePreferences.isWifiOnly()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { appSettingsPreferences.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { appSettingsPreferences.setDynamicColor(enabled) }
    }

    fun setWifiOnly(enabled: Boolean) {
        _wifiOnly.value = enabled
        viewModelScope.launch { updatePreferences.setWifiOnly(enabled) }
    }

    fun checkUpdatesNow() {
        viewModelScope.launch { appUpdater.checkForUpdates(force = true) }
    }

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun exportJsonToUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val books = bookRepository.getAllBooksOnce()
                    val prices = priceRepository.getAllPricesOnce()
                    val goals = goalRepository.getAllGoalsOnce()
                    val json = BackupSerializer.exportJson(books, prices, goals)
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Não foi possível abrir o destino.")
                    books.size
                }
            }
            _statusMessage.value = result.fold(
                onSuccess = { "Backup JSON exportado ($it livros)." },
                onFailure = { "Erro ao exportar JSON: ${it.localizedMessage}" }
            )
        }
    }

    fun importJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.use {
                        it.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Não foi possível ler o arquivo.")

                    val payload = BackupSerializer.parseJson(raw).getOrThrow()
                    val idMap = mutableMapOf<Long, Long>()
                    payload.books.forEach { dto ->
                        val newId = bookRepository.saveBook(
                            Book(
                                title = dto.title,
                                subtitle = dto.subtitle,
                                authors = dto.authors,
                                genre = runCatching { BookGenre.valueOf(dto.genre) }.getOrDefault(BookGenre.OTHER),
                                isbn10 = dto.isbn10,
                                isbn13 = dto.isbn13,
                                publisher = dto.publisher,
                                publishedYear = dto.publishedYear,
                                pageCount = dto.pageCount,
                                language = dto.language,
                                synopsis = dto.synopsis,
                                coverUrl = dto.coverUrl,
                                externalApiId = dto.externalApiId,
                                owned = dto.owned,
                                readingStatus = runCatching { ReadingStatus.valueOf(dto.readingStatus) }
                                    .getOrDefault(ReadingStatus.WANT_TO_READ),
                                targetPriceCents = dto.targetPriceCents,
                                startDate = dto.startDate,
                                finishDate = dto.finishDate,
                                rating = dto.rating,
                                notes = dto.notes,
                                currentPage = dto.currentPage
                            )
                        )
                        idMap[dto.id] = newId
                    }
                    payload.prices.forEach { p ->
                        val mappedBookId = idMap[p.bookId] ?: return@forEach
                        priceRepository.addPrice(
                            PriceRecord(
                                bookId = mappedBookId,
                                store = runCatching { StoreType.valueOf(p.store) }.getOrDefault(StoreType.OTHER),
                                priceCents = p.priceCents,
                                shippingCents = p.shippingCents,
                                url = p.url,
                                recordedAt = p.recordedAt,
                                source = runCatching { PriceSource.valueOf(p.source) }.getOrDefault(PriceSource.MANUAL),
                                isEbook = p.isEbook
                            )
                        )
                    }
                    payload.goals.forEach { g ->
                        goalRepository.setGoal(ReadingGoal(g.year, g.targetBooks))
                    }
                    payload.books.size
                }
            }
            _statusMessage.value = result.fold(
                onSuccess = { "Backup importado com sucesso ($it livros)." },
                onFailure = { "Arquivo JSON inválido: ${it.localizedMessage}" }
            )
        }
    }

    fun exportCsvToUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val books = bookRepository.getAllBooksOnce()
                    val csv = BackupSerializer.exportCsv(books)
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Não foi possível gravar o CSV.")
                    books.size
                }
            }
            _statusMessage.value = result.fold(
                onSuccess = { "CSV exportado ($it livros)." },
                onFailure = { "Erro ao exportar CSV: ${it.localizedMessage}" }
            )
        }
    }

    fun importGoodreadsCsv(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.use {
                        it.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Não foi possível ler o CSV.")
                    val books = BackupSerializer.parseGoodreadsCsv(raw).getOrThrow()
                    books.forEach { bookRepository.saveBook(it) }
                    books.size
                }
            }
            _statusMessage.value = result.fold(
                onSuccess = { "Goodreads importado ($it livros)." },
                onFailure = { "Erro ao importar Goodreads: ${it.localizedMessage}" }
            )
        }
    }
}
