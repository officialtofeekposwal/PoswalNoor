package com.poswal.noor.feature.quran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.NoteRules

/** Write, change or delete the note of one ayah. A blank text deletes the note. */
@Composable
fun NoteDialog(ref: AyahRef, initial: String, onSave: (String) -> Unit, onDelete: (() -> Unit)?, onClose: () -> Unit) {
    var text by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onClose,
        modifier = Modifier.testTag("note_dialog"),
        title = { Text(stringResource(R.string.note_title, ref.surah, ref.ayah)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(NoteRules.MAX_LENGTH) },
                    modifier = Modifier.fillMaxWidth().testTag("note_input"),
                    label = { Text(stringResource(R.string.note_hint)) },
                    supportingText = { Text("${text.length}/${NoteRules.MAX_LENGTH}") }
                )
                if (onDelete != null) {
                    TextButton(onClick = onDelete, modifier = Modifier.testTag("note_delete")) {
                        Text(stringResource(R.string.note_delete))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }, modifier = Modifier.testTag("note_save")) { Text(stringResource(R.string.note_save)) }
        },
        dismissButton = {
            TextButton(onClick = onClose, modifier = Modifier.testTag("note_cancel")) { Text(stringResource(R.string.note_cancel)) }
        }
    )
}
