package com.sumoward.grocerylist.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sumoward.grocerylist.data.GroceryItem
import com.sumoward.grocerylist.domain.Categories
import com.sumoward.grocerylist.domain.Recurrence
import com.sumoward.grocerylist.domain.RepeatOption
import com.sumoward.grocerylist.domain.Store
import java.text.DateFormat
import java.util.Date

private enum class Tab(val label: String) { LIST("List"), FORGETTING("Forgetting?"), ITEMS("Items") }

@Composable
fun GroceryTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val scheme = if (android.os.Build.VERSION.SDK_INT >= 31) {
        dynamicLightColorScheme(context)
    } else {
        lightColorScheme(primary = Color(0xFF2E7D32), secondary = Color(0xFF558B2F))
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroceryApp(viewModel: GroceryViewModel) {
    GroceryTheme {
        val state by viewModel.state.collectAsStateWithLifecycle()
        val context = LocalContext.current
        var tab by rememberSaveable { mutableStateOf(Tab.LIST) }
        var editing by remember { mutableStateOf<GroceryItem?>(null) }
        var shareMenu by remember { mutableStateOf(false) }
        val snackbar = remember { SnackbarHostState() }

        LaunchedEffect(Unit) { viewModel.messages.collect { snackbar.showSnackbar(it) } }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(if (tab == Tab.LIST) "Shopping list (${state.onList.count { !it.inBasket }})" else tab.label) },
                    actions = {
                        Box {
                            IconButton(onClick = { shareMenu = true }) { Icon(Icons.Default.Share, "Share list") }
                            DropdownMenu(expanded = shareMenu, onDismissRequest = { shareMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("Send to WhatsApp") },
                                    onClick = { shareMenu = false; shareToWhatsApp(context, viewModel.shareText()) },
                                )
                                DropdownMenuItem(
                                    text = { Text("Share via…") },
                                    onClick = { shareMenu = false; shareAnywhere(context, viewModel.shareText()) },
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = tab == Tab.LIST, onClick = { tab = Tab.LIST },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, null) }, label = { Text(Tab.LIST.label) },
                    )
                    NavigationBarItem(
                        selected = tab == Tab.FORGETTING, onClick = { tab = Tab.FORGETTING },
                        icon = { Icon(Icons.Default.Lightbulb, null) }, label = { Text(Tab.FORGETTING.label) },
                    )
                    NavigationBarItem(
                        selected = tab == Tab.ITEMS, onClick = { tab = Tab.ITEMS },
                        icon = { Icon(Icons.Default.Repeat, null) }, label = { Text(Tab.ITEMS.label) },
                    )
                }
            },
            floatingActionButton = {
                if (tab == Tab.LIST && state.onList.any { it.inBasket }) {
                    ExtendedFloatingActionButton(
                        onClick = viewModel::finishShopping,
                        icon = { Icon(Icons.Default.ShoppingCartCheckout, null) },
                        text = { Text("Done shopping") },
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbar) },
        ) { padding ->
            Column(Modifier.padding(padding).fillMaxSize()) {
                when (tab) {
                    Tab.LIST -> ListScreen(state, viewModel, onEdit = { editing = it })
                    Tab.FORGETTING -> ForgettingScreen(state, viewModel)
                    Tab.ITEMS -> ItemsScreen(state, onEdit = { editing = it })
                }
            }
        }

        val pendingImport by viewModel.pendingImport.collectAsStateWithLifecycle()
        if (pendingImport.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = viewModel::cancelImport,
                title = { Text("Add ${pendingImport.size} shared item${if (pendingImport.size == 1) "" else "s"}?") },
                text = {
                    Text(
                        pendingImport.joinToString("\n") { "• " + it.name + if (it.quantity.isNotBlank()) " (${it.quantity})" else "" },
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                    )
                },
                confirmButton = { TextButton(onClick = viewModel::confirmImport) { Text("Add to list") } },
                dismissButton = { TextButton(onClick = viewModel::cancelImport) { Text("Cancel") } },
            )
        }

        editing?.let { item ->
            EditItemDialog(
                item = item,
                takenNames = state.items.filter { it.id != item.id }.map { it.name.lowercase() }.toSet(),
                onDismiss = { editing = null },
                onSave = { viewModel.update(it); editing = null },
                onDelete = { viewModel.delete(it); editing = null },
            )
        }
    }
}

@Composable
private fun AddItemBar(onAdd: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val submit = { if (text.isNotBlank()) { onAdd(text); text = "" } }
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text("Add an item, e.g. milk") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
        )
        Spacer(Modifier.width(8.dp))
        FilledTonalIconButton(onClick = submit) { Icon(Icons.Default.Add, "Add") }
    }
}

private fun LazyListScope.categoryHeader(title: String) {
    item(key = "header-$title") {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
        )
    }
}

private fun List<GroceryItem>.byCategory(): List<Pair<String, List<GroceryItem>>> =
    groupBy { it.category }.toList().sortedBy { Categories.sortKey(it.first) }

@Composable
private fun ListScreen(state: UiState, viewModel: GroceryViewModel, onEdit: (GroceryItem) -> Unit) {
    AddItemBar(onAdd = { viewModel.add(it) })
    val toBuy = state.onList.filter { !it.inBasket }
    val inBasket = state.onList.filter { it.inBasket }
    if (state.onList.isEmpty()) {
        EmptyHint("Your list is empty.\nAdd items above, or check the Forgetting? tab for ideas.")
        return
    }
    LazyColumn(contentPadding = PaddingValues(bottom = 96.dp)) {
        toBuy.byCategory().forEach { (category, items) ->
            categoryHeader(category)
            items(items, key = { it.id }) { item ->
                ListRow(item, onChecked = { viewModel.setInBasket(item, it) }, onEdit = onEdit, onRemove = { viewModel.removeFromList(item) })
            }
        }
        if (inBasket.isNotEmpty()) {
            categoryHeader("In the basket (${inBasket.size})")
            items(inBasket, key = { it.id }) { item ->
                ListRow(item, onChecked = { viewModel.setInBasket(item, it) }, onEdit = onEdit, onRemove = { viewModel.removeFromList(item) })
            }
        }
    }
}

@Composable
private fun ListRow(item: GroceryItem, onChecked: (Boolean) -> Unit, onEdit: (GroceryItem) -> Unit, onRemove: () -> Unit) {
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    ListItem(
        leadingContent = { Checkbox(checked = item.inBasket, onCheckedChange = onChecked) },
        headlineContent = {
            Text(item.name, textDecoration = if (item.inBasket) TextDecoration.LineThrough else null)
        },
        supportingContent = {
            val details = listOfNotNull(
                item.quantity.takeIf { it.isNotBlank() },
                RepeatOption.labelFor(item.repeatEveryDays).takeIf { item.repeatEveryDays > 0 },
            )
            if (details.isNotEmpty()) Text(details.joinToString(" · "))
        },
        trailingContent = {
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "More options for ${item.name}") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Edit / repeat…") }, leadingIcon = { Icon(Icons.Default.Edit, null) },
                        onClick = { menu = false; onEdit(item) })
                    Store.entries.forEach { store ->
                        DropdownMenuItem(
                            text = { Text("Find on ${store.displayName}") },
                            leadingIcon = { Icon(Icons.Default.Storefront, null) },
                            onClick = { menu = false; openUrl(context, store.searchUrl(item.name)) },
                        )
                    }
                    DropdownMenuItem(text = { Text("Remove from list") }, leadingIcon = { Icon(Icons.Default.Delete, null) },
                        onClick = { menu = false; onRemove() })
                }
            }
        },
    )
}

@Composable
private fun ForgettingScreen(state: UiState, viewModel: GroceryViewModel) {
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        if (state.suggestions.isNotEmpty()) {
            categoryHeader("Probably running low")
            items(state.suggestions, key = { "s-${it.item.id}" }) { suggestion ->
                ListItem(
                    headlineContent = { Text(suggestion.item.name) },
                    supportingContent = { Text(suggestion.reason) },
                    trailingContent = { AddOrOnList(onList = false) { viewModel.addItem(suggestion.item) } },
                )
            }
        }
        item {
            Text(
                "Run down the checklist before you go. Tap + for anything you're out of.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
            )
        }
        state.staples.byCategory().forEach { (category, items) ->
            categoryHeader(category)
            items(items, key = { "st-${it.id}" }) { item ->
                ListItem(
                    headlineContent = { Text(item.name) },
                    trailingContent = { AddOrOnList(onList = item.onList) { viewModel.addItem(item) } },
                )
            }
        }
    }
}

@Composable
private fun AddOrOnList(onList: Boolean, onAdd: () -> Unit) {
    if (onList) {
        Icon(Icons.Default.CheckCircle, "On list", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(12.dp))
    } else {
        FilledTonalIconButton(onClick = onAdd) { Icon(Icons.Default.Add, "Add to list") }
    }
}

@Composable
private fun ItemsScreen(state: UiState, onEdit: (GroceryItem) -> Unit) {
    val repeating = state.items.filter { it.repeatEveryDays > 0 }
    val others = state.items.filter { it.repeatEveryDays <= 0 }
    val dateFormat = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Text(
                "Set items to repeat and they'll be added to your list automatically. Tap an item to edit.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
            )
        }
        categoryHeader("Repeating (${repeating.size})")
        if (repeating.isEmpty()) {
            item { Text("None yet. Try milk every week or bin bags every 2 weeks.", Modifier.padding(horizontal = 16.dp)) }
        }
        items(repeating, key = { "r-${it.id}" }) { item ->
            val next = Recurrence.nextDueAt(item)
            ListItem(
                modifier = Modifier.clickableRow { onEdit(item) },
                headlineContent = { Text(item.name) },
                supportingContent = {
                    Text(
                        RepeatOption.labelFor(item.repeatEveryDays) + when {
                            item.onList -> " · on the list now"
                            next != null -> " · next added ${dateFormat.format(Date(next))}"
                            else -> ""
                        },
                    )
                },
                leadingContent = { Icon(Icons.Default.Repeat, null, tint = MaterialTheme.colorScheme.primary) },
            )
        }
        categoryHeader("All items (${others.size})")
        items(others, key = { "o-${it.id}" }) { item ->
            ListItem(
                modifier = Modifier.clickableRow { onEdit(item) },
                headlineContent = { Text(item.name) },
                supportingContent = {
                    Text(item.category + (item.lastBoughtAt?.let { " · last bought ${dateFormat.format(Date(it))}" } ?: ""))
                },
            )
            HorizontalDivider()
        }
    }
}

private fun Modifier.clickableRow(onClick: () -> Unit) = this.clickable(onClick = onClick)

@Composable
private fun EditItemDialog(
    item: GroceryItem,
    takenNames: Set<String>,
    onDismiss: () -> Unit,
    onSave: (GroceryItem) -> Unit,
    onDelete: (GroceryItem) -> Unit,
) {
    var name by remember { mutableStateOf(item.name) }
    var quantity by remember { mutableStateOf(item.quantity) }
    var category by remember { mutableStateOf(item.category) }
    var repeatDays by remember { mutableStateOf(item.repeatEveryDays) }
    var customDays by remember { mutableStateOf(if (RepeatOption.entries.any { it.days == item.repeatEveryDays }) "" else item.repeatEveryDays.toString()) }
    var staple by remember { mutableStateOf(item.isStaple) }
    var categoryMenu by remember { mutableStateOf(false) }
    val nameTaken = name.trim() != item.name && name.trim().lowercase() in takenNames

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit item") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    name, { name = it }, label = { Text("Name") }, singleLine = true, isError = nameTaken,
                    supportingText = if (nameTaken) ({ Text("Another item already has this name") }) else null,
                )
                OutlinedTextField(quantity, { quantity = it }, label = { Text("Quantity (optional)") }, singleLine = true)
                Box {
                    AssistChip(onClick = { categoryMenu = true }, label = { Text("Aisle: $category") })
                    DropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                        Categories.all.forEach {
                            DropdownMenuItem(text = { Text(it) }, onClick = { category = it; categoryMenu = false })
                        }
                    }
                }
                Text("Repeat", style = MaterialTheme.typography.titleSmall)
                RepeatOption.entries.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickableRow { repeatDays = option.days; customDays = "" }) {
                        RadioButton(selected = repeatDays == option.days && customDays.isEmpty(), onClick = { repeatDays = option.days; customDays = "" })
                        Text(option.label)
                    }
                }
                OutlinedTextField(
                    customDays,
                    { value ->
                        customDays = value.filter(Char::isDigit).take(3)
                        customDays.toIntOrNull()?.let { repeatDays = it }
                    },
                    label = { Text("Or every N days") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = staple, onCheckedChange = { staple = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Show on Forgetting? checklist")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && !nameTaken,
                onClick = {
                    onSave(
                        item.copy(
                            name = name.trim(),
                            quantity = quantity.trim(),
                            category = category,
                            repeatEveryDays = repeatDays,
                            isStaple = staple,
                        ),
                    )
                },
            ) { Text("Save") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onDelete(item) }) { Text("Delete") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}

@Composable
private fun EmptyHint(text: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
