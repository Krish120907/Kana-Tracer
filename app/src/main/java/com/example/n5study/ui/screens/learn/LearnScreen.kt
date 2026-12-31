package com.example.n5study.ui.screens.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Learn: syllabus with the exam format, then Kana, Vocabulary, Kanji and
 * Grammar sections with search. Completion ticks arrive with reviews (phase 5).
 */
@Composable
fun LearnScreen(onTraceKana: (Int) -> Unit, vm: LearnViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    // Completion tick once an item has been answered correctly at least once.
    val tick: (String) -> String = { id -> if ((state.snapshot?.levelOf(id) ?: 0) > 0) "✓ " else "" }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Learn", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.sections.forEach { section ->
                FilterChip(
                    selected = state.section == section,
                    onClick = { vm.select(section) },
                    label = { Text(section.label) },
                )
            }
        }

        if (state.section == LearnSection.SYLLABUS) {
            Syllabus()
            return@Column
        }

        OutlinedTextField(
            value = state.query,
            onValueChange = vm::setQuery,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Search ${state.section.label.lowercase()}") },
        )

        when (state.loading) {
            true -> Text("Loading content…")
            false -> when (state.section) {
                LearnSection.KANA -> LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(LearnFilters.kana(state.kana, state.query)) { item ->
                        val index = state.kana.indexOf(item)
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("${tick(item.id)}${item.kana}  ${item.romaji}", style = MaterialTheme.typography.titleMedium)
                                OutlinedButton(onClick = { onTraceKana(index) }) { Text("Trace") }
                            }
                        }
                    }
                }
                LearnSection.VOCABULARY -> LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(LearnFilters.vocab(state.vocab, state.query)) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${tick(item.id)}${item.kanji.ifBlank { item.kana }} 【${item.kana}】", style = MaterialTheme.typography.titleMedium)
                                Text("${item.romaji} — ${item.meaning}", style = MaterialTheme.typography.bodyMedium)
                                Text(item.topic, style = MaterialTheme.typography.bodySmall)
                                item.example?.let { ex ->
                                    Text(ex.ja, style = MaterialTheme.typography.bodySmall)
                                    Text(ex.en, style = MaterialTheme.typography.bodySmall)
                                }
                                item.example?.ja?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                                item.example?.en?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                }
                LearnSection.KANJI -> LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(LearnFilters.kanji(state.kanjiList, state.query)) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${tick(item.id)}${item.character}  ${item.meanings.joinToString("; ")}", style = MaterialTheme.typography.titleMedium)
                                Text("On: ${item.onyomi.joinToString("、")}  Kun: ${item.kunyomi.joinToString("、")}", style = MaterialTheme.typography.bodySmall)
                                item.exampleWords.firstOrNull()?.let { Text("${it.word} 【${it.kana}】 ${it.meaning}", style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                }
                LearnSection.GRAMMAR -> LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(LearnFilters.grammar(state.grammar, state.query)) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${tick(item.id)}${item.pattern} — ${item.tags.joinToString("/")}", style = MaterialTheme.typography.titleMedium)
                                Text(item.meaning)
                                Text(item.formation, style = MaterialTheme.typography.bodySmall)
                                item.examples.forEach { ex ->
                                    Text(ex.ja)
                                    Text(ex.en, style = MaterialTheme.typography.bodySmall)
                                }
                                if (item.commonMistake.isNotEmpty()) {
                                    Text("Common mistake: ${item.commonMistake}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    if (state.grammar.isEmpty()) {
                        item {
                            Text(
                                "Grammar content is pending a licence-cleared source decision (the original list site is offline). Nothing is shown rather than inventing patterns.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                LearnSection.SYLLABUS -> Syllabus()
            }
        }
    }
}

@Composable
private fun Syllabus() {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("JLPT N5 syllabus (study guide)", style = MaterialTheme.typography.titleLarge)
                    Text("Vocabulary: 20 minutes — kanji reading, orthography, word in context, paraphrase.")
                    Text("Grammar and reading: 40 minutes — grammar form, sentence order, text grammar, short and mid-size passages, information retrieval.")
                    Text("Listening: 30 minutes — task comprehension, key points, what to say, quick response.")
                    Text("Passing is a rough estimate: 80/180 overall, 38/120 language and reading, 19/60 listening.")
                    Text("Word, kanji and grammar lists are unofficial study guides.")
                }
            }
        }
    }
}
