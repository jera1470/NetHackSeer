package com.example.nethackseer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.nethackseer.ui.theme.Black
import com.example.nethackseer.ui.theme.Red
import com.example.nethackseer.ui.theme.Typography
import com.example.nethackseer.ui.utils.cleanNetHackName
import com.example.nethackseer.ui.utils.getDisplayChar
import com.example.nethackseer.ui.utils.getNetHackColor
import com.example.nethackseer.ui.utils.getSymbolDisplayName

data class SearchResultItem(
    val name: String,
    val category: String, // "monster", "item", or "property"
    val symbol: String,
    val color: String
)

/**
 * Reusable NetHack search bar for multiple entities.
 *
 * @param query Text query inputted to search field
 * @param onQueryChange Callback invoked when the search query text changes
 * @param onSearch Callback invoked when the user submits a search action
 * @param modifier Normal modifier for all composables
 * @param expanded Controls whether search bar is collapsed or expanded overlay
 * @param onExpandedChange Callback invoked when expanded state changes
 * @param placeholderText Placeholder text shown when query is empty
 * @param content Slot for rendering live search results inside expanded overlay
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HackneySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    onExpandedChange: (Boolean) -> Unit = {},
    placeholderText: String = "Search",
    content: @Composable ColumnScope.() -> Unit = {}
) {
    val searchBarState = rememberSearchBarState(
        initialValue = if (expanded) SearchBarValue.Expanded else SearchBarValue.Collapsed
    )
    val textFieldState = rememberTextFieldState(initialText = query)

    LaunchedEffect(expanded) {
        if (expanded && searchBarState.currentValue != SearchBarValue.Expanded) {
            searchBarState.animateToExpanded()
        } else if (!expanded && searchBarState.currentValue != SearchBarValue.Collapsed) {
            searchBarState.animateToCollapsed()
        }
    }

    LaunchedEffect(searchBarState.currentValue) {
        onExpandedChange(searchBarState.currentValue == SearchBarValue.Expanded)
    }

    LaunchedEffect(query) {
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { currentText ->
            if (currentText != query) {
                onQueryChange(currentText)
            }
        }
    }

    val inputField: @Composable () -> Unit = {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            onSearch = onSearch,
            placeholder = { Text(text = placeholderText) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search"
                )
            },
            trailingIcon = {
                if (textFieldState.text.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            textFieldState.clearText()
                            onQueryChange("")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear search"
                        )
                    }
                }
            }
        )
    }

    SearchBar(
        state = searchBarState,
        inputField = inputField,
        modifier = modifier.fillMaxWidth().padding(10.dp)
    )

    ExpandedFullScreenSearchBar(
        state = searchBarState,
        inputField = inputField,
        content = content
    )
}

/**
 * Alias for HackneySearchBar.
 */
@Composable
fun HackSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    onExpandedChange: (Boolean) -> Unit = {},
    placeholderText: String = "Search",
    content: @Composable ColumnScope.() -> Unit = {}
) {
    HackneySearchBar(
        query = query,
        onQueryChange = onQueryChange,
        onSearch = onSearch,
        modifier = modifier,
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        placeholderText = placeholderText,
        content = content
    )
}

/**
 * Reusable component for displaying an individual search result item within a search list or dropdown.
 *
 * @param item The SearchResultItem to render
 * @param onClick Action to do when clicked
 * @param modifier Normal modifier for all composables
 */
@Composable
fun SearchResultRow(
    item: SearchResultItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = cleanNetHackName(item.name),
                    textAlign = TextAlign.Start,
                    style = Typography.bodyLarge
                )
                Text(
                    text = getSymbolDisplayName(item.symbol).replaceFirstChar { it.uppercase() },
                    style = Typography.bodySmall,
                    color = Red.copy(alpha = 0.7f)
                )
            }
            Text(
                text = getDisplayChar(item.symbol),
                color = getNetHackColor(item.color),
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .background(Black)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
