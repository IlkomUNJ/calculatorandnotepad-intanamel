package com.example.composecalculator.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.*

data class Note(val title: String, val content: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotepadScreen() {
    val clipboard = LocalClipboardManager.current
    var text by remember { mutableStateOf("") }
    var fontSize by remember { mutableStateOf(16f) }
    var fontWeight by remember { mutableStateOf(FontWeight.Normal) }
    var fontStyle by remember { mutableStateOf(FontStyle.Normal) }
    var savedNotes by remember { mutableStateOf(listOf<Note>()) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showOpenDialog by remember { mutableStateOf(false) }

    if (showSaveDialog) {
        var noteTitle by remember { mutableStateOf("Catatan ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())}") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Simpan Catatan") },
            text = {
                OutlinedTextField(
                    value = noteTitle,
                    onValueChange = { noteTitle = it },
                    label = { Text("Judul Catatan") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (noteTitle.isNotBlank()) {
                            // Tambahkan catatan baru ke dalam List 'savedNotes'
                            savedNotes = savedNotes + Note(title = noteTitle, content = text)
                            showSaveDialog = false
                        }
                    }
                ) { Text("Simpan") }
            },
            dismissButton = {
                Button(onClick = { showSaveDialog = false }) { Text("Batal") }
            }
        )
    }

    if (showOpenDialog) {
        Dialog(onDismissRequest = { showOpenDialog = false }) {
            Card(modifier = Modifier.fillMaxWidth().height(400.dp).padding(16.dp)) {
                Column {
                    Text("Pilih Catatan", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(savedNotes) { note ->
                            ListItem(
                                headlineContent = { Text(note.title) },
                                modifier = Modifier.clickable {
                                    // Saat diklik, muat konten catatan ke area teks
                                    text = note.content
                                    showOpenDialog = false
                                }
                            )
                        }
                    }
                    Button(onClick = { showOpenDialog = false }, modifier = Modifier.align(Alignment.End).padding(16.dp)) {
                        Text("Tutup")
                    }
                }
            }
        }
    }


    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Baris tombol atas
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { text = "" }) { Icon(Icons.Default.Create, "New") }
            IconButton(onClick = { showOpenDialog = true }) { Icon(Icons.Default.FolderOpen, "Open") }
            IconButton(onClick = { showSaveDialog = true }) { Icon(Icons.Default.Save, "Save") }
            IconButton(onClick = {
                clipboard.setText(AnnotatedString(text))
                text = ""
            }) { Icon(Icons.Default.ContentCut, "Cut") }
            IconButton(onClick = { clipboard.setText(AnnotatedString(text)) }) { Icon(Icons.Default.ContentCopy, "Copy") }
            IconButton(onClick = { text += clipboard.getText()?.text ?: "" }) { Icon(Icons.Default.ContentPaste, "Paste") }
        }

        SelectionContainer {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth().weight(1f),
                textStyle = TextStyle(fontSize = fontSize.sp, fontWeight = fontWeight, fontStyle = fontStyle),
                placeholder = { Text("Mulai mengetik di sini...") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { fontSize += 2f }) { Text("A+") }
            Button(onClick = { if (fontSize > 6f) fontSize -= 2f }) { Text("A-") }
            Button(onClick = { fontWeight = FontWeight.Bold; fontStyle = FontStyle.Normal }) { Text("Bold") }
            Button(onClick = { fontWeight = FontWeight.Normal; fontStyle = FontStyle.Italic }) { Text("Italic") }
            Button(onClick = { fontWeight = FontWeight.Normal; fontStyle = FontStyle.Normal }) { Text("Normal") }
        }
    }
}
