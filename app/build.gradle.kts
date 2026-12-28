
package br.com.storageai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import java.text.DecimalFormat

data class StorageFile(
    val name: String,
    val size: Long,
    val mimeType: String?,
    val uri: android.net.Uri
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                StorageAIApp()
            }
        }
    }
}

@Composable
fun StorageAIApp() {
    var files by remember { mutableStateOf<List<StorageFile>>(emptyList()) }
    var selectedFiles by remember { mutableStateOf(setOf<String>()) }
    var folderName by remember { mutableStateOf("Nenhuma pasta selecionada") }

    val context = androidx.compose.ui.platform.LocalContext.current

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            val flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION

            context.contentResolver.takePersistableUriPermission(uri, flags)

            val folder = DocumentFile.fromTreeUri(context, uri)
            folderName = folder?.name ?: "Pasta selecionada"

            files = scanFolder(folder)
            selectedFiles = emptySet()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Storage AI") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = "Gerenciamento inteligente",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(folderName)

            Button(
                onClick = { folderPicker.launch(null) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Selecionar pasta")
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Arquivos encontrados")
                    Text(
                        "${files.size}",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text("Selecionados: ${selectedFiles.size}")
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = {
                        selectedFiles = files.map { it.uri.toString() }.toSet()
                    }
                ) {
                    Text("Selecionar todos")
                }

                TextButton(
                    onClick = { selectedFiles = emptySet() }
                ) {
                    Text("Limpar seleção")
                }
            }

            LazyColumn {
                items(files) { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedFiles.contains(file.uri.toString()),
                            onCheckedChange = { checked ->
                                selectedFiles = if (checked) {
                                    selectedFiles + file.uri.toString()
                                } else {
                                    selectedFiles - file.uri.toString()
                                }
                            }
                        )

                        Column(Modifier.weight(1f)) {
                            Text(file.name)
                            Text(
                                "${formatSize(file.size)} • ${file.mimeType ?: "Arquivo"}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

fun scanFolder(folder: DocumentFile?): List<StorageFile> {
    if (folder == null || !folder.isDirectory) return emptyList()

    val result = mutableListOf<StorageFile>()

    fun scan(directory: DocumentFile) {
        directory.listFiles().forEach { file ->
            if (file.isDirectory) {
                scan(file)
            } else if (file.isFile) {
                result.add(
                    StorageFile(
                        name = file.name ?: "Sem nome",
                        size = file.length(),
                        mimeType = file.type,
                        uri = file.uri
                    )
                )
            }
        }
    }

    scan(folder)
    return result
}

fun formatSize(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"

    val kb = bytes / 1024.0
    if (kb < 1024) return "${DecimalFormat("#.##").format(kb)} KB"

    val mb = kb / 1024.0
    if (mb < 1024) return "${DecimalFormat("#.##").format(mb)} MB"

    val gb = mb / 1024.0
    return "${DecimalFormat("#.##").format(gb)} GB"
}
