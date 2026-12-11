package com.sumoward.grocerylist.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RemoveDone
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.filled.Soap
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sumoward.grocerylist.data.GroceryItem
import com.sumoward.grocerylist.domain.Categories
import com.sumoward.grocerylist.domain.Recurrence
import com.sumoward.grocerylist.domain.RepeatOption
import com.sumoward.grocerylist.domain.Store
import com.sumoward.grocerylist.domain.autocomplete
import java.text.DateFormat
import java.util.Date

private enum class Tab(val label: String) { LIST("List"), FORGETTING("Forgetting?"), ITEMS("Items") }

private val GroceryGreen = Color(0xFF2E7D32)

private val LightColors = lightColorScheme(
    primary = GroceryGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0B3D12),
    secondary = Color(0xFF558B2F),
    secondaryContainer = Color(0xFFDCEDC8),
    tertiary = Color(0xFFEF6C00),
    surface = Color(0xFFFAFDF7),
    background = Color(0xFFFAFDF7),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF00390A),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFFAED581),
    secondaryContainer = Color(0xFF33691E),
    tertiary = Color(0xFFFFB74D),
    surface = Color(0xFF111411),
    background = Color(0xFF111411),
)

@Composable
fun GroceryTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val scheme = when {
        android.os.Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

private fun aisleIcon(category: String): ImageVector = when (category) {
    Categories.FRUIT_VEG -> Icons.Default.Spa
    Categories.BAKERY -> Icons.Default.BakeryDining
    Categories.DAIRY -> Icons.Default.Egg
    Categories.MEAT_FISH -> Icons.Default.SetMeal
    Categories.PANTRY -> Icons.Default.Kitchen
    Categories.FROZEN -> Icons.Default.Inventory2
    Categories.DRINKS -> Icons.Default.LocalDrink
    Categories.HOUSEHOLD -> Icons.Default.CleaningServices
    Categories.TOILETRIES -> Icons.Default.Soap
    Categories.BABY_PET -> Icons.Default.Pets
    else -> Icons.Default.ShoppingBasket
}

private fun plural(count: Int, noun: String) = "$count $noun${if (count == 1) "" else "s"}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroceryApp(viewModel: GroceryViewModel) {
    GroceryTheme {
        val state by viewModel.state.collectAsStateWithLifecycle()
        val context = LocalContext.current
        var tab by rememberSaveable { mutableStateOf(Tab.LIST) }
        var editing by remember { mutableStateOf<GroceryItem?>(null) }
        var menu by remember { mutableStateOf(false) }
        val snackbar = remember { SnackbarHostState() }

        LaunchedEffect(Unit) {
            viewModel.messages.collect { message ->
                val result = snackbar.showSnackbar(
                    message.text,
                    actionLabel = message.actionLabel,
                    duration = if (message.actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) message.onAction?.invoke()
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    title = {
                        Text(
                            if (tab == Tab.LIST) "Shopping list" else tab.label,
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                    actions = {
                        IconButton(onClick = { shareToWhatsApp(context, viewModel.shareText()) }) {
                            Icon(Icons.Default.Send, "Send list to WhatsApp")
                        }
                        Box {
                            IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "More") }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem(
                                    text = { Text("Share via…") },
                                    leadingIcon = { Icon(Icons.Default.Share, null) },
                                    onClick = { menu = false; shareAnywhere(context, viewModel.shareText()) },
                                )
                                if (state.inBasket.isNotEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("Untick everything") },
                                        leadingIcon = { Icon(Icons.Default.RemoveDone, null) },
                                        onClick = { menu = false; viewModel.uncheckAll() },
                                    )
                                }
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
                if (tab == Tab.LIST && state.inBasket.isNotEmpty()) {
                    ExtendedFloatingActionButton(
                        onClick = viewModel::finishShopping,
                        icon = { Icon(Icons.Default.ShoppingCartCheckout, null) },
                        text = { Text("Done shopping (${state.inBasket.size})") },
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbar) },
        ) { padding ->
            Column(Modifier.padding(padding).fillMaxSize()) {
                if (!state.loaded) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else {
                    when (tab) {
                        Tab.LIST -> ListScreen(state, viewModel, onEdit = { editing = it })
                        Tab.FORGETTING -> ForgettingScreen(state, viewModel)
                        Tab.ITEMS -> ItemsScreen(state, onEdit = { editing = it })
                    }
                }
            }
        }

        val pendingImport by viewModel.pendingImport.collectAsStateWithLifecycle()
        if (pendingImport.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = viewModel::cancelImport,
                title = { Text("Add ${plural(pendingImport.size, "shared item")}?") },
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
                takenNames = remember(state.items, item.id) {
                    state.items.filter { it.id != item.id }.mapTo(HashSet()) { it.name.lowercase() }
                },
                onDismiss = { editing = null },
                onSave = { viewModel.update(it); editing = null },
                onDelete = { viewModel.delete(it); editing = null },
            )
        }
    }
}

@Composable
private fun AddItemBar(items: List<GroceryItem>, onAdd: (String) -> Unit, onPick: (GroceryItem) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val submit = { if (text.isNotBlank()) { onAdd(text); text = "" } }
    val matches = remember(items, text) { autocomplete(items, text) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Add items, e.g. milk, 2 bread") },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                trailingIcon = if (text.isNotEmpty()) {
                    { IconButton(onClick = { text = "" }) { Icon(Icons.Default.Clear, "Clear") } }
                } else null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
            )
            Spacer(Modifier.width(8.dp))
            FilledTonalIconButton(onClick = submit, modifier = Modifier.size(52.dp)) { Icon(Icons.Default.Add, "Add") }
        }
        if (matches.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                items(matches, key = { it.id }) { item ->
                    SuggestionChip(
                        onClick = { onPick(item); text = "" },
                        label = { Text(item.name) },
                        icon = { Icon(aisleIcon(item.category), null, Modifier.size(18.dp)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ShoppingProgress(inBasket: Int, total: Int) {
    if (total == 0) return
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        Text(
            if (inBasket == total) "Everything's in the basket" else "$inBasket of $total in the basket",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.padding(top = 4.dp))
        LinearProgressIndicator(
            progress = { inBasket.toFloat() / total },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private const val HEADER = "header"
private const val ROW = "row"

private fun LazyListScope.categoryHeader(title: String, icon: ImageVector? = null, count: Int? = null) {
    item(key = "header-$title", contentType = HEADER) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.animateItem().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
        ) {
            if (icon != null) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                title + (count?.let { " ($it)" } ?: ""),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ListScreen(state: UiState, viewModel: GroceryViewModel, onEdit: (GroceryItem) -> Unit) {
    AddItemBar(state.items, onAdd = { viewModel.add(it) }, onPick = { viewModel.addItem(it) })
    if (state.onListCount == 0) {
        EmptyHint("Your list is empty.\nAdd items above, or check the Forgetting? tab for ideas.")
        return
    }
    ShoppingProgress(state.inBasket.size, state.onListCount)
    LazyColumn(contentPadding = PaddingValues(bottom = 96.dp)) {
        state.toBuy.forEach { (category, items) ->
            categoryHeader(category, aisleIcon(category), items.size)
            items(items, key = { it.id }, contentType = { ROW }) { item ->
                ListRow(
                    item,
                    modifier = Modifier.animateItem(),
                    onChecked = { viewModel.setInBasket(item, it) },
                    onEdit = onEdit,
                    onRemove = { viewModel.removeFromList(item) },
                )
            }
        }
        if (state.inBasket.isNotEmpty()) {
            categoryHeader("In the basket", Icons.Default.ShoppingBasket, state.inBasket.size)
            items(state.inBasket, key = { it.id }, contentType = { ROW }) { item ->
                ListRow(
                    item,
                    modifier = Modifier.animateItem(),
                    onChecked = { viewModel.setInBasket(item, it) },
                    onEdit = onEdit,
                    onRemove = { viewModel.removeFromList(item) },
                )
            }
        }
    }
}

@Composable
private fun ListRow(
    item: GroceryItem,
    modifier: Modifier,
    onChecked: (Boolean) -> Unit,
    onEdit: (GroceryItem) -> Unit,
    onRemove: () -> Unit,
) {
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    ListItem(
        modifier = modifier.clickable { onChecked(!item.inBasket) },
        leadingContent = { Checkbox(checked = item.inBasket, onCheckedChange = onChecked) },
        headlineContent = {
            Text(
                item.name,
                textDecoration = if (item.inBasket) TextDecoration.LineThrough else null,
                color = if (item.inBasket) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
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
            categoryHeader("Probably running low", Icons.Default.Lightbulb)
            items(state.suggestions, key = { "s-${it.item.id}" }, contentType = { ROW }) { suggestion ->
                ListItem(
                    modifier = Modifier.animateItem(),
                    headlineContent = { Text(suggestion.item.name) },
                    supportingContent = { Text(suggestion.reason) },
                    trailingContent = { AddOrOnList(onList = false) { viewModel.addItem(suggestion.item) } },
                )
            }
        }
        item(contentType = "intro") {
            Text(
                "Run down the checklist before you go. Tap + for anything you're out of.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
            )
        }
        state.staples.forEach { (category, items) ->
            categoryHeader(category, aisleIcon(category))
            items(items, key = { "st-${it.id}" }, contentType = { ROW }) { item ->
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
    var query by rememberSaveable { mutableStateOf("") }
    val q = query.trim().lowercase()
    val repeating = remember(state.repeating, q) { state.repeating.filter { q.isEmpty() || it.name.lowercase().contains(q) } }
    val others = remember(state.others, q) { state.others.filter { q.isEmpty() || it.name.lowercase().contains(q) } }
    val dateFormat = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }
    OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("Search ${plural(state.items.size, "item")}") },
        leadingIcon = { Icon(Icons.Default.Search, null) },
        trailingIcon = if (query.isNotEmpty()) {
            { IconButton(onClick = { query = "" }) { Icon(Icons.Default.Clear, "Clear search") } }
        } else null,
        singleLine = true,
        shape = MaterialTheme.shapes.large,
    )
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        if (q.isEmpty()) {
            item(contentType = "intro") {
                Text(
                    "Set items to repeat and they'll be added to your list automatically. Tap an item to edit.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
        categoryHeader("Repeating", Icons.Default.Repeat, repeating.size)
        if (repeating.isEmpty() && q.isEmpty()) {
            item(contentType = "intro") { Text("None yet. Try milk every week or bin bags every 2 weeks.", Modifier.padding(horizontal = 16.dp)) }
        }
        items(repeating, key = { "r-${it.id}" }, contentType = { ROW }) { item ->
            val next = Recurrence.nextDueAt(item)
            ListItem(
                modifier = Modifier.clickable { onEdit(item) },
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
        categoryHeader("All items", Icons.Default.Checklist, others.size)
        items(others, key = { "o-${it.id}" }, contentType = { ROW }) { item ->
            ListItem(
                modifier = Modifier.clickable { onEdit(item) },
                leadingContent = { Icon(aisleIcon(item.category), null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                headlineContent = { Text(item.name) },
                supportingContent = {
                    Text(item.category + (item.lastBoughtAt?.let { " · last bought ${dateFormat.format(Date(it))}" } ?: ""))
                },
            )
            HorizontalDivider()
        }
        if (q.isNotEmpty() && repeating.isEmpty() && others.isEmpty()) {
            item(contentType = "intro") {
                Text("No items match \"$query\".", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.ShoppingBasket, null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                modifier = Modifier.size(72.dp),
            )
            Spacer(Modifier.padding(top = 12.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
