package io.github.alissonjr98.mylibrary.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    book: Book?,
    todayIso: String,
    onUpdateStatus: (ReadingStatus, String?, String?) -> Unit,
    onUpdateRating: (Int) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onUpdateCurrentPage: (String) -> Unit,
    onToggleOwned: () -> Unit,
    onEditClick: (Long) -> Unit,
    onPricesClick: (Long) -> Unit,
    onDeleteClick: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var pendingStatus by remember { mutableStateOf<ReadingStatus?>(null) }
    var startDateInput by remember { mutableStateOf("") }
    var finishDateInput by remember { mutableStateOf("") }
    var notesDraft by remember { mutableStateOf("") }
    var pageDraft by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(book?.id, book?.notes, book?.currentPage) {
        book?.let {
            notesDraft = it.notes.orEmpty()
            pageDraft = it.currentPage?.toString().orEmpty()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes do livro") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (book != null) {
                        IconButton(onClick = { onEditClick(book.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar livro")
                        }
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Excluir livro")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (book == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Livro não encontrado.")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                if (!book.coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = book.coverUrl,
                        contentDescription = "Capa de ${book.title}",
                        modifier = Modifier.size(width = 110.dp, height = 165.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.size(width = 110.dp, height = 165.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Book, contentDescription = null, modifier = Modifier.size(48.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(book.title, style = MaterialTheme.typography.titleLarge)
                    book.subtitle?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (book.authors.isNotEmpty()) {
                        Text(book.authors.joinToString(", "), style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(book.genre.displayNamePt, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    val meta = listOfNotNull(
                        book.publisher,
                        book.publishedYear?.toString(),
                        book.pageCount?.let { "$it págs." }
                    ).joinToString(" • ")
                    if (meta.isNotBlank()) {
                        Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    val isbn = book.isbn13 ?: book.isbn10
                    if (!isbn.isNullOrBlank()) {
                        Text("ISBN: $isbn", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onToggleOwned, modifier = Modifier.weight(1f)) {
                    Text(if (book.owned) "Na estante" else "Mover p/ estante")
                }
                Button(onClick = { onPricesClick(book.id) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.AttachMoney, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Preços")
                }
            }

            HorizontalDivider()

            Text("Status de leitura", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReadingStatus.entries.forEach { status ->
                    FilterChip(
                        selected = book.readingStatus == status,
                        onClick = {
                            startDateInput = book.startDate ?: if (status != ReadingStatus.WANT_TO_READ) todayIso else ""
                            finishDateInput = book.finishDate ?: if (status == ReadingStatus.READ) todayIso else ""
                            pendingStatus = status
                        },
                        label = {
                            Text(
                                when (status) {
                                    ReadingStatus.WANT_TO_READ -> "Quero ler"
                                    ReadingStatus.READING -> "Lendo"
                                    ReadingStatus.READ -> "Lido"
                                }
                            )
                        }
                    )
                }
            }

            if (!book.startDate.isNullOrBlank() || !book.finishDate.isNullOrBlank()) {
                Text(
                    text = "Início: ${book.startDate ?: "-"}   |   Término: ${book.finishDate ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = pageDraft,
                    onValueChange = { pageDraft = it },
                    label = { Text("Página atual") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedButton(onClick = { onUpdateCurrentPage(pageDraft) }) {
                    Text("Salvar página")
                }
            }

            Text("Avaliação", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (star in 1..5) {
                    IconButton(onClick = { onUpdateRating(if (book.rating == star) 0 else star) }) {
                        Icon(
                            imageVector = if (star <= book.rating) Icons.Default.Star else Icons.Outlined.StarBorder,
                            contentDescription = "$star estrelas",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (!book.synopsis.isNullOrBlank()) {
                HorizontalDivider()
                Text("Sinopse", style = MaterialTheme.typography.titleMedium)
                Text(book.synopsis, style = MaterialTheme.typography.bodyMedium)
            }

            HorizontalDivider()
            Text("Anotações pessoais", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = notesDraft,
                onValueChange = { notesDraft = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                placeholder = { Text("Escreva suas impressões, citações ou lembretes…") }
            )
            OutlinedButton(
                onClick = { onUpdateNotes(notesDraft) },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Salvar anotações")
            }
        }
    }

    pendingStatus?.let { status ->
        AlertDialog(
            onDismissRequest = { pendingStatus = null },
            title = { Text("Confirmar datas de leitura") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startDateInput,
                        onValueChange = { startDateInput = it },
                        label = { Text("Data de início (AAAA-MM-DD)") },
                        singleLine = true
                    )
                    if (status == ReadingStatus.READ) {
                        OutlinedTextField(
                            value = finishDateInput,
                            onValueChange = { finishDateInput = it },
                            label = { Text("Data de término (AAAA-MM-DD)") },
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateStatus(status, startDateInput, if (status == ReadingStatus.READ) finishDateInput else null)
                    pendingStatus = null
                }) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingStatus = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Excluir livro") },
            text = { Text("Tem certeza que deseja excluir este livro e seu histórico de preços?") },
            confirmButton = {
                Button(onClick = {
                    confirmDelete = false
                    onDeleteClick()
                }) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
