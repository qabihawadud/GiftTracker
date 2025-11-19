package com.gifttracker.apps.znwuk.ui.screen.wishlist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gifttracker.apps.znwuk.data.model.WishlistItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditWishlistScreen(
    item: WishlistItem? = null,
    onSave: (WishlistItem) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var description by remember { mutableStateOf(item?.description ?: "") }
    var targetDate by remember { mutableStateOf(item?.targetDate ?: System.currentTimeMillis()) }
    var imagePath by remember { mutableStateOf(item?.imagePath ?: "") }
    
    BackHandler(enabled = true) { 
        onCancel()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        if (item == null) "Add Wish" else "Edit Wish",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("What do you wish for?") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )
            Text(
                text = "Target Date (Optional)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = targetDate
            )
            DatePicker(state = datePickerState)
            LaunchedEffect(datePickerState.selectedDateMillis) {
                datePickerState.selectedDateMillis?.let {
                    targetDate = it
                }
            }
            
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                onClick = {
                    val itemToSave = WishlistItem(
                        id = item?.id ?: 0,
                        description = description,
                        targetDate = datePickerState.selectedDateMillis,
                        imagePath = imagePath
                    )
                    onSave(itemToSave)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}

