package io.github.alissonjr98.mylibrary.ui.bookform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookFormScreen(
    state: BookFormUiState,
    onUpdate: ((BookFormUiState) -> BookFormUiState) -> Unit,
    onSave: (Boolean) -> Unit,
    onDismissDuplicate: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var genreExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(state.savedSuccessfully) {
        if (state.savedSuccessfully) onNavigateBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.id == 0L) "Novo livro" else "Editar livro") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            OutlinedTextField(
                value = state.title,
                onValueChange = { v -> onUpdate { it.copy(title = v) } },
                label = { Text("Título *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = state.subtitle,
                onValueChange = { v -> onUpdate { it.copy(subtitle = v) } },
                label = { Text("Subtítulo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = state.authorsText,
                onValueChange = { v -> onUpdate { it.copy(authorsText = v) } },
                label = { Text("Autores (separados por vírgula)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            ExposedDropdownMenuBox(
                expanded = genreExpanded,
                onExpandedChange = { genreExpanded = it }
            ) {
                OutlinedTextField(
                    value = state.genre.displayNamePt,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gênero") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genreExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = genreExpanded,
                    onDismissRequest = { genreExpanded = false }
                ) {
                    BookGenre.entries.forEach { genre ->
                        DropdownMenuItem(
                            text = { Text(genre.displayNamePt) },
                            onClick = {
                                onUpdate { it.copy(genre = genre) }
                                genreExpanded = false
                            }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = statusExpanded,
                onExpandedChange = { statusExpanded = it }
            ) {
                OutlinedTextField(
                    value = when (state.readingStatus) {
                        ReadingStatus.WANT_TO_READ -> "Quero ler"
                        ReadingStatus.READING -> "Lendo"
                        ReadingStatus.READ -> "Lido"
                    },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Status de leitura") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = statusExpanded,
                    onDismissRequest = { statusExpanded = false }
                ) {
                    ReadingStatus.entries.forEach { status ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    when (status) {
                                        ReadingStatus.WANT_TO_READ -> "Quero ler"
                                        ReadingStatus.READING -> "Lendo"
                                        ReadingStatus.READ -> "Lido"
                                    }
                                )
                            },
                            onClick = {
                                onUpdate { it.copy(readingStatus = status) }
                                statusExpanded = false
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(if (state.owned) "Na minha estante (Possuo)" else "Lista de desejos (Quero comprar)")
                Switch(
                    checked = state.owned,
                    onCheckedChange = { checked -> onUpdate { it.copy(owned = checked) } }
                )
            }

            if (!state.owned) {
                OutlinedTextField(
                    value = state.targetPriceText,
                    onValueChange = { v -> onUpdate { it.copy(targetPriceText = v) } },
                    label = { Text("Preço-alvo (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = state.isbn,
                onValueChange = { v -> onUpdate { it.copy(isbn = v) } },
                label = { Text("ISBN-10 ou ISBN-13") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = state.publishedYear,
                    onValueChange = { v -> onUpdate { it.copy(publishedYear = v) } },
                    label = { Text("Ano") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.pageCount,
                    onValueChange = { v -> onUpdate { it.copy(pageCount = v) } },
                    label = { Text("Páginas") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = state.publisher,
                onValueChange = { v -> onUpdate { it.copy(publisher = v) } },
                label = { Text("Editora") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = state.synopsis,
                onValueChange = { v -> onUpdate { it.copy(synopsis = v) } },
                label = { Text("Sinopse") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            OutlinedTextField(
                value = state.notes,
                onValueChange = { v -> onUpdate { it.copy(notes = v) } },
                label = { Text("Anotações pessoais") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { onSave(false) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Salvar livro")
            }
        }
    }

    state.duplicateFound?.let { dup ->
        AlertDialog(
            onDismissRequest = onDismissDuplicate,
            title = { Text("Livro duplicado encontrado") },
            text = { Text("Já existe \"${dup.title}\" no seu catálogo. Deseja salvar mesmo assim?") },
            confirmButton = {
                TextButton(onClick = { onSave(true) }) {
                    Text("Salvar mesmo assim")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDuplicate) {
                    Text("Cancelar")
                }
            }
        )
    }
}
