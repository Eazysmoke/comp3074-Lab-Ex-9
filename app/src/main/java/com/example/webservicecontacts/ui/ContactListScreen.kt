package com.example.webservicecontacts.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.webservicecontacts.network.RetrofitInstance

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen(onContactClick: (Int) -> Unit) {
    val state = loadContacts(Unit, "Unable to load contacts. Check your connection.") {
        RetrofitInstance.api.getUsers()
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Contacts") }) }) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                ContactRequest.Loading -> CircularProgressIndicator()
                is ContactRequest.Error -> Text(state.message, Modifier.padding(24.dp))
                is ContactRequest.Success -> LazyColumn(Modifier.fillMaxSize()) {
                    items(state.data, key = { it.id }) { user ->
                        ListItem(
                            headlineContent = { Text("☘ ${user.name}", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text(user.email) },
                            modifier = Modifier.fillMaxWidth().clickable { onContactClick(user.id) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
