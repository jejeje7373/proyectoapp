package com.example.myapplication.view.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.Pista

@Composable
fun FormatSelectionDialog(
    pista: Pista,
    onDismiss: () -> Unit,
    onConfirmDownload: (formato: String, calidad: String) -> Unit
) {
    val formatos = listOf("mp3" to "MP3 (Alta Calidad)", "wav" to "WAV (Sin pérdida)", "flac" to "FLAC (Audiófilo)", "m4a" to "M4A (Liviano)")
    var formatoSeleccionado by remember { mutableStateOf("mp3") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Descargar: ${pista.titulo}",
                color = Color.White,
                fontFamily = com.example.myapplication.Mona12Font,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column {
                Text(
                    text = "Selecciona el formato de audio para guardar en el celular:",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                formatos.forEach { (key, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { formatoSeleccionado = key }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (formatoSeleccionado == key),
                            onClick = { formatoSeleccionado = key },
                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF1DB954))
                        )
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val calidad = if (formatoSeleccionado == "wav" || formatoSeleccionado == "flac") "lossless" else "high"
                    onConfirmDownload(formatoSeleccionado, calidad)
                }
            ) {
                Text("DESCARGAR AL CELULAR", color = Color(0xFF1DB954), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCELAR", color = Color.Gray)
            }
        },
        containerColor = Color(0xFF1E1E1E),
        shape = RoundedCornerShape(16.dp)
    )
}
