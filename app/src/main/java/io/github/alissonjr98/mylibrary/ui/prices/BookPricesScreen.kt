package io.github.alissonjr98.mylibrary.ui.prices

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.alissonjr98.mylibrary.domain.model.PriceRecord
import io.github.alissonjr98.mylibrary.domain.model.StoreType
import io.github.alissonjr98.mylibrary.domain.pricing.PriceComparator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookPricesScreen(
    state: BookPricesUiState,
    onAddPrice: (StoreType, String, String, String) -> Unit,
    onUpdateTargetPrice: (String) -> Unit,
    onDeletePrice: (PriceRecord) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var targetDraft by remember(state.book?.targetPriceCents) {
        mutableStateOf(state.book?.targetPriceCents?.let { "%.2f".format(it / 100.0) }.orEmpty())
    }

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Preços") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Registrar preço")
            }
        }
    ) { innerPadding ->
        val book = state.book ?: return@Scaffold

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(book.title, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Buscar nas lojas (Camada 1)", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { openUrl(PriceComparator.buildStoreSearchUrl(StoreType.AMAZON, book)) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Amazon") }
                    OutlinedButton(
                        onClick = { openUrl(PriceComparator.buildStoreSearchUrl(StoreType.SHOPEE, book)) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Shopee") }
                    OutlinedButton(
                        onClick = { openUrl(PriceComparator.buildStoreSearchUrl(StoreType.MERCADO_LIVRE, book)) },
                        modifier = Modifier.weight(1f)
                    ) { Text("M. Livre") }
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = targetDraft,
                        onValueChange = { targetDraft = it },
                        label = { Text("Preço-alvo (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Button(onClick = { onUpdateTargetPrice(targetDraft) }) {
                        Text("Salvar")
                    }
                }
            }

            state.summary?.let { summary ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Mais barato (com frete): ${storeLabel(summary.cheapest.store)}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = PriceComparator.formatBrl(summary.cheapest.totalCents),
                                style = MaterialTheme.typography.headlineSmall
                            )
                            if (summary.savingsVsHighestCents > 0L) {
                                Text(
                                    text = "Economia de ${PriceComparator.formatBrl(summary.savingsVsHighestCents)} (${"%.0f".format(summary.savingsPercent)}%) frente ao maior preço.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Preços manuais podem estar desatualizados. Confira a data de cada registro.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(state.records, key = { it.id }) { record ->
                val dateFmt = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(storeLabel(record.store), style = MaterialTheme.typography.titleMedium)
                                if (record.isEbook) {
                                    AssistChip(onClick = {}, label = { Text("E-book") })
                                }
                            }
                            Text(
                                text = "Total: ${PriceComparator.formatBrl(record.totalCents)} (frete: ${PriceComparator.formatBrl(record.shippingCents)})",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Registrado em ${dateFmt.format(Date(record.recordedAt))} • ${record.source.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!record.url.isNullOrBlank()) {
                            IconButton(onClick = { openUrl(record.url) }) {
                                Icon(Icons.Default.OpenInBrowser, contentDescription = "Abrir link")
                            }
                        }
                        IconButton(onClick = { onDeletePrice(record) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Excluir preço")
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddPriceDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { store, price, shipping, url ->
                onAddPrice(store, price, shipping, url)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPriceDialog(
    onDismiss: () -> Unit,
    onConfirm: (StoreType, String, String, String) -> Unit
) {
    var store by remember { mutableStateOf(StoreType.AMAZON) }
    var expanded by remember { mutableStateOf(false) }
    var price by remember { mutableStateOf("") }
    var shipping by remember { mutableStateOf("0") }
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar preço observado") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = storeLabel(store),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Loja") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        StoreType.entries.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(storeLabel(s)) },
                                onClick = {
                                    store = s
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Valor (R$) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = shipping,
                    onValueChange = { shipping = it },
                    label = { Text("Frete (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Link (opcional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(store, price, shipping, url) }) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

private fun storeLabel(store: StoreType): String = when (store) {
    StoreType.AMAZON -> "Amazon"
    StoreType.SHOPEE -> "Shopee"
    StoreType.MERCADO_LIVRE -> "Mercado Livre"
    StoreType.PLAY_BOOKS -> "Play Livros"
    StoreType.OTHER -> "Outra"
}
