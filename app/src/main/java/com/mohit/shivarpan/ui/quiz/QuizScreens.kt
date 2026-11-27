package com.mohit.shivarpan.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.data.Quiz
import com.mohit.shivarpan.data.QuizResult
import com.mohit.shivarpan.ui.components.BodyText
import com.mohit.shivarpan.ui.components.EmptyState
import com.mohit.shivarpan.ui.components.GhostButton
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.LoadView
import com.mohit.shivarpan.ui.components.PrimaryButton
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SectionTitle
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.nav.Routes
import com.mohit.shivarpan.ui.theme.Dv
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

private data class QuizListData(val quizzes: List<Quiz>, val results: List<QuizResult>)

@Composable
fun QuizzesScreen(nav: NavHostController) {
    val loader = rememberLoader(Unit) {
        coroutineScope {
            val q = async { Graph.content.quizzes() }
            val r = async {
                val uid = Graph.session.value.uid
                if (uid == null) emptyList() else runCatching { Graph.user.quizResults(uid) }.getOrDefault(emptyList())
            }
            QuizListData(q.await(), r.await())
        }
    }

    ScreenFrame(stringResource(R.string.quiz_title), onBack = { nav.popBackStack() }) {
        LoadView(loader) { data ->
            if (data.quizzes.isEmpty()) {
                EmptyState(stringResource(R.string.quiz_empty), symbol = "🧠")
            } else {
                val best = data.results.groupBy { it.quizId }.mapValues { (_, list) -> list.maxOf { it.score } }
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
                    verticalArrangement = Arrangement.spacedBy(Dv.Gap)
                ) {
                    data.quizzes.forEach { quiz ->
                        GlassCard(Modifier.fillMaxWidth(), onClick = { nav.navigate(Routes.quiz(quiz.id)) }) {
                            Text(quiz.title, style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                            if (quiz.topic.isNotBlank()) SoftText(quiz.topic)
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 6.dp)) {
                                Text(
                                    stringResource(R.string.quiz_questions_count, quiz.questions.size),
                                    style = MaterialTheme.typography.labelMedium, color = Dv.Cyan
                                )
                                best[quiz.id]?.let {
                                    Text(
                                        stringResource(R.string.quiz_best, it, quiz.questions.size),
                                        style = MaterialTheme.typography.labelMedium, color = Dv.Gold
                                    )
                                }
                            }
                        }
                    }

                    if (data.results.isNotEmpty()) {
                        SectionTitle(stringResource(R.string.quiz_history))
                        data.results.take(10).forEach { r ->
                            GlassCard(Modifier.fillMaxWidth()) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(r.title, style = MaterialTheme.typography.bodyLarge, color = Dv.TextHi, modifier = Modifier.weight(1f))
                                    Text("${r.score}/${r.total}", style = MaterialTheme.typography.titleMedium, color = Dv.Gold)
                                }
                                SoftText(r.dateKey)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizPlayScreen(quizId: String, onBack: () -> Unit) {
    val loader = rememberLoader(quizId) { Graph.content.quiz(quizId) }
    ScreenFrame(stringResource(R.string.quiz_title), onBack) {
        LoadView(loader) { quiz: Quiz? ->
            if (quiz == null || quiz.questions.isEmpty()) {
                EmptyState(stringResource(R.string.quiz_missing))
            } else {
                QuizBody(quiz, onBack)
            }
        }
    }
}

@Composable
private fun QuizBody(quiz: Quiz, onBack: () -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var picked by rememberSaveable { mutableIntStateOf(-1) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }
    val total = quiz.questions.size

    // नतीजा एक ही बार सहेजा जाता है
    LaunchedEffect(finished) {
        if (finished) runCatching { Graph.user.saveQuizResult(quiz.id, quiz.title, score, total) }
    }

    if (finished) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
            verticalArrangement = Arrangement.spacedBy(Dv.Gap),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))
            Text(if (score * 2 >= total) "🎉" else "🙏", style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(R.string.quiz_done), style = MaterialTheme.typography.headlineMedium, color = Dv.TextHi)
            Text("$score / $total", style = MaterialTheme.typography.headlineLarge, color = Dv.Gold)
            SoftText(stringResource(R.string.quiz_saved))
            Spacer(Modifier.height(12.dp))
            PrimaryButton(stringResource(R.string.quiz_again), onClick = {
                index = 0; picked = -1; score = 0; finished = false
            })
            GhostButton(stringResource(R.string.back), onBack)
        }
        return
    }

    val q = quiz.questions[index]
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
        verticalArrangement = Arrangement.spacedBy(Dv.Gap)
    ) {
        Text(quiz.title, style = MaterialTheme.typography.titleMedium, color = Dv.Cyan)
        LinearProgressIndicator(
            progress = { (index + (if (picked >= 0) 1 else 0)).toFloat() / total },
            modifier = Modifier.fillMaxWidth(),
            color = Dv.Cyan,
            trackColor = Dv.Surface
        )
        SoftText(stringResource(R.string.quiz_progress, index + 1, total))
        Text(q.text, style = MaterialTheme.typography.titleLarge, color = Dv.TextHi)

        q.options.forEachIndexed { i, option ->
            val answered = picked >= 0
            val color = when {
                !answered -> Dv.TextHi
                i == q.correct -> Dv.Ok
                i == picked -> Dv.Danger
                else -> Dv.TextLo
            }
            val mark = when {
                !answered -> ""
                i == q.correct -> "✓  "
                i == picked -> "✗  "
                else -> ""
            }
            GlassCard(
                Modifier.fillMaxWidth(),
                highlight = answered && i == q.correct,
                onClick = {
                    if (picked < 0) {
                        picked = i
                        if (i == q.correct) score++
                    }
                }
            ) {
                Text(mark + option, style = MaterialTheme.typography.bodyLarge, color = color)
            }
        }

        if (picked >= 0) {
            Text(
                if (picked == q.correct) stringResource(R.string.quiz_correct) else stringResource(R.string.quiz_wrong),
                style = MaterialTheme.typography.titleMedium,
                color = if (picked == q.correct) Dv.Ok else Dv.Danger
            )
            if (q.explanation.isNotBlank()) BodyText(q.explanation)
            PrimaryButton(
                stringResource(if (index + 1 < total) R.string.quiz_next else R.string.quiz_result),
                onClick = {
                    if (index + 1 < total) {
                        index++
                        picked = -1
                    } else {
                        finished = true
                    }
                }
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}
