package com.example.webservicecontacts.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.webservicecontacts.model.User
import com.example.webservicecontacts.network.RetrofitInstance

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailsScreen(userId: Int, onBack: () -> Unit) {
    val state = loadContacts(userId, "Unable to load this contact.") {
        RetrofitInstance.api.getUser(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contact Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                ContactRequest.Loading -> CircularProgressIndicator()
                is ContactRequest.Error -> Text(state.message, Modifier.padding(24.dp))
                is ContactRequest.Success -> ContactDetails(state.data)
            }
        }
    }
}

@Composable
private fun ContactDetails(user: User) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(user.name, style = MaterialTheme.typography.headlineMedium)
        DetailRow("ID", user.id.toString())
        DetailRow("Username", user.username)
        DetailRow("Email", user.email)
        Text("Phone", fontWeight = FontWeight.Bold)
        TextButton(onClick = {
            // Keep the service's extension on screen and put the main number in the dialer.
            val number = user.phone.substringBefore(" x").filter { it.isDigit() || it == '+' }
            val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))
            try {
                if (intent.resolveActivity(context.packageManager) == null) {
                    throw ActivityNotFoundException()
                }
                context.startActivity(intent)
            } catch (error: ActivityNotFoundException) {
                Toast.makeText(context, "No dialer is available.", Toast.LENGTH_SHORT).show()
            }
        }) {
            Text(user.phone)
        }
        DetailRow("Website", user.website)

        HorizontalDivider()
        Text("Address", style = MaterialTheme.typography.titleMedium)
        DetailRow("Street", user.address.street)
        DetailRow("Suite", user.address.suite)
        DetailRow("City", user.address.city)
        DetailRow("Zip code", user.address.zipcode)
        DetailRow("Latitude", user.address.geo.lat)
        DetailRow("Longitude", user.address.geo.lng)

        HorizontalDivider()
        Text("Company", style = MaterialTheme.typography.titleMedium)
        DetailRow("Name", user.company.name)
        DetailRow("Catch phrase", user.company.catchPhrase)
        DetailRow("Business", user.company.bs)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Text(value)
    }
}
