package com.example.nethackseer.ui.homescreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.nethackseer.ui.components.HackSearchBar
import com.example.nethackseer.ui.components.SearchResultRow
import com.example.nethackseer.ui.theme.*


/**
 * Layout for a button shown multiple times.
 *
 * @param text A string to be displayed.
 * @param onClick A lambda to be executed when the button is clicked.
 * @param modifier Modifier to be applied to the button.
 */
@Composable
private fun ActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Red),
        modifier = modifier.padding(8.dp)
    ) {
        Text(text = text)
    }
}

/**
 * The HomeScreen UI layout for the home screen of the app.
 *
 * @param textFieldState An editable text field
 * @param onNavigateToType A lambda to be executed when the type button is clicked
 * @param onNavigateToDetail A lambda to be executed when the detail button is clicked
 * @param homeViewModel A view model for the home screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    textFieldState: TextFieldState,
    onNavigateToType: (String) -> Unit,
    onNavigateToDetail: (String) -> Unit,
    homeViewModel: HomeViewModel
) {

    val pageOfTheDay by homeViewModel.pageOfTheDay.collectAsState()
    val searchQuery by homeViewModel.searchQuery.collectAsState()
    val searchResults by homeViewModel.searchResults.collectAsState()
    var expanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "NetHackSeer",
                        color = White,
                        style = Typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkRed)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(LightGray),
            verticalArrangement = Arrangement.Top
        ) {
            HackSearchBar(
                query = searchQuery,
                onQueryChange = { newQuery ->
                    homeViewModel.onSearchQueryChange(newQuery)
                    textFieldState.edit { replace(0, length, newQuery) }
                },
                onSearch = { },
                expanded = expanded,
                onExpandedChange = { expanded = it },
                placeholderText = "Search items and monsters...",
                modifier = Modifier.fillMaxWidth()
            ) {
                if (searchResults.isEmpty() && searchQuery.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "No results found for \"$searchQuery\"")
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(searchResults) { item ->
                            SearchResultRow(
                                item = item,
                                onClick = {
                                    expanded = false
                                    onNavigateToDetail(item.name)
                                }
                            )
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth()) {
                ActionButton(
                    "Items",
                    onClick = { onNavigateToType("item") },
                    modifier = Modifier
                        .padding(8.dp)
                        .weight(1f)
                )
                ActionButton(
                    "Monsters",
                    onClick = { onNavigateToType("monster") },
                    modifier = Modifier
                        .padding(8.dp)
                        .weight(1f)
                )
            }
            Row(Modifier.fillMaxWidth()) {
                ActionButton(
                    "Artifacts",
                    onClick = { onNavigateToType("artifact") },
                    modifier = Modifier
                        .padding(8.dp)
                        .weight(1f)
                )
                ActionButton(
                    "Dungeon Features",
                    onClick = { onNavigateToType("dungeon_feature") },
                    modifier = Modifier
                        .padding(8.dp)
                        .weight(1f)
                )
            }
            Row(Modifier.fillMaxWidth()) {
                ActionButton(
                    "Roles",
                    onClick = { onNavigateToType("role") },
                    modifier = Modifier
                        .padding(8.dp)
                        .weight(1f)
                )
                ActionButton(
                    "Properties",
                    onClick = { onNavigateToType("property") },
                    modifier = Modifier
                        .padding(8.dp)
                        .weight(1f)
                )
            }
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = LightRed),
                onClick = {
                    pageOfTheDay?.let { page ->
                        onNavigateToDetail(page.name)
                    }
                }
            ) {
                pageOfTheDay?.let { page ->
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = "${page.type.replaceFirstChar { it.uppercase() }} of the day",
                            color = Black,
                            style = Typography.titleLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(0.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                        Text(
                            text = page.name,
                            color = Black,
                            style = Typography.headlineMedium
                        )
                        Text(
                            text = "Nice",
                            color = Black,
                            style = Typography.bodyLarge
                        )
                    }
                } ?: run {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Loading...")
                    }
                }
            }
        }
    }
}