package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.QuizAttemptEntity
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizTopic
import com.example.ui.QuizSessionState
import com.example.ui.components.CategoryBadge
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.theme.QuizCorrect
import com.example.ui.theme.QuizCorrectBg
import com.example.ui.theme.QuizWrong
import com.example.ui.theme.QuizWrongBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuizScreen(
  session: QuizSessionState,
  attempts: List<QuizAttemptEntity>,
  onSelectTopic: (QuizTopic) -> Unit,
  onSelectDifficulty: (QuizDifficulty) -> Unit,
  onStartQuiz: () -> Unit,
  onAnswer: (Int) -> Unit,
  onNext: () -> Unit,
  onExit: () -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  when {
    session.isActive && session.currentQuestion != null -> {
      ActiveQuizView(
        session = session,
        onAnswer = onAnswer,
        onNext = onNext,
        onExit = onExit,
        modifier = modifier,
      )
    }
    session.isComplete -> {
      CompletedQuizView(
        session = session,
        onRetry = onStartQuiz,
        onBackToLobby = onExit,
        modifier = modifier,
      )
    }
    else -> {
      QuizLobbyView(
        selectedTopic = session.topic,
        selectedDifficulty = session.difficulty,
        attempts = attempts,
        onSelectTopic = onSelectTopic,
        onSelectDifficulty = onSelectDifficulty,
        onStartQuiz = onStartQuiz,
        onClearHistory = onClearHistory,
        modifier = modifier,
      )
    }
  }
}

@Composable
private fun QuizLobbyView(
  selectedTopic: QuizTopic,
  selectedDifficulty: QuizDifficulty,
  attempts: List<QuizAttemptEntity>,
  onSelectTopic: (QuizTopic) -> Unit,
  onSelectDifficulty: (QuizDifficulty) -> Unit,
  onStartQuiz: () -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dateFmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
  val avgAccuracy = remember(attempts) {
    if (attempts.isEmpty()) 0 else {
      val totalScore = attempts.sumOf { it.score }
      val totalQ = attempts.sumOf { it.totalQuestions }.coerceAtLeast(1)
      ((totalScore.toFloat() / totalQ) * 100).toInt()
    }
  }
  val bestStreak = remember(attempts) { attempts.maxOfOrNull { it.bestStreak } ?: 0 }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .widthIn(max = 720.dp),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Column {
        Text("KNOWLEDGE STUDIO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Text("India Quiz Challenge", style = MaterialTheme.typography.displayMedium)
        Text(
          "Test your mastery of eras, empires, capitals, rivers & UNESCO sites.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Stats row
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MetricPill("Attempts", "${attempts.size}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
        MetricPill("Accuracy", "$avgAccuracy%", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
        MetricPill("Best Streak", "$bestStreak", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
      }
    }

    // Difficulty
    item {
      Column {
        Text("DIFFICULTY LEVEL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(QuizDifficulty.entries) { diff ->
            FilterChip(
              selected = selectedDifficulty == diff,
              onClick = { onSelectDifficulty(diff) },
              label = { Text(diff.label) },
            )
          }
        }
      }
    }

    // Topics grid (2 columns)
    item {
      Text("SELECT TOPIC", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    val topicPairs = QuizTopic.entries.chunked(2)
    items(topicPairs) { rowTopics ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowTopics.forEach { topic ->
          val isSelected = selectedTopic == topic
          Surface(
            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
              width = if (isSelected) 2.dp else 1.dp,
              color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 84.dp)
              .clip(RoundedCornerShape(16.dp))
              .clickable { onSelectTopic(topic) }
              .testTag("quiz_topic_${topic.name.lowercase()}"),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = topic.label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = topic.description,
                style = MaterialTheme.typography.bodySmall,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        if (rowTopics.size == 1) Spacer(modifier = Modifier.weight(1f))
      }
    }

    // Start CTA
    item {
      Button(
        onClick = onStartQuiz,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("start_quiz_button"),
      ) {
        Icon(Icons.Outlined.PlayArrow, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Start ${selectedTopic.label} Quiz", style = MaterialTheme.typography.titleSmall)
      }
    }

    // History section
    if (attempts.isNotEmpty()) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SectionHeader(title = "Recent Attempts", subtitle = "Saved locally on device", modifier = Modifier.weight(1f))
          IconButton(onClick = onClearHistory) {
            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear quiz history", tint = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
      items(attempts.take(8), key = { it.id }) { attempt ->
        val pct = ((attempt.score.toFloat() / attempt.totalQuestions.coerceAtLeast(1)) * 100).toInt()
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(attempt.topic, style = MaterialTheme.typography.titleSmall)
              Text(
                "${dateFmt.format(Date(attempt.completedAt))} • Best streak ${attempt.bestStreak}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            CategoryBadge(
              label = "${attempt.score}/${attempt.totalQuestions} ($pct%)",
              containerColor = if (pct >= 70) QuizCorrectBg else MaterialTheme.colorScheme.surfaceVariant,
              contentColor = if (pct >= 70) QuizCorrect else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}

@Composable
private fun ActiveQuizView(
  session: QuizSessionState,
  onAnswer: (Int) -> Unit,
  onNext: () -> Unit,
  onExit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val question = session.currentQuestion ?: return
  val answered = session.selectedOptionIndex != null
  val progress = (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1)

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .widthIn(max = 720.dp),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "QUESTION ${session.currentIndex + 1} / ${session.questions.size}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("${session.currentStreak}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
          Spacer(modifier = Modifier.width(8.dp))
          IconButton(onClick = onExit) {
            Icon(Icons.Outlined.Close, contentDescription = "Exit quiz")
          }
        }
      }
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp)),
      )
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CategoryBadge(label = question.topic.label)
        CategoryBadge(
          label = question.difficulty.label,
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = question.prompt,
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    items(question.options.size) { idx ->
      val option = question.options[idx]
      val isSelected = session.selectedOptionIndex == idx
      val isCorrect = idx == question.correctIndex

      val bgColor: Color
      val borderColor: Color
      val contentColor: Color
      when {
        answered && isCorrect -> {
          bgColor = QuizCorrectBg
          borderColor = QuizCorrect
          contentColor = QuizCorrect
        }
        answered && isSelected && !isCorrect -> {
          bgColor = QuizWrongBg
          borderColor = QuizWrong
          contentColor = QuizWrong
        }
        else -> {
          bgColor = MaterialTheme.colorScheme.surface
          borderColor = MaterialTheme.colorScheme.outlineVariant
          contentColor = MaterialTheme.colorScheme.onSurface
        }
      }

      Surface(
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (answered && (isCorrect || isSelected)) 2.dp else 1.dp, borderColor),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 58.dp)
          .clip(RoundedCornerShape(16.dp))
          .clickable(enabled = !answered) { onAnswer(idx) }
          .testTag("quiz_option_$idx"),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = option,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = contentColor,
            modifier = Modifier.weight(1f),
          )
          if (answered && isCorrect) {
            Icon(Icons.Outlined.CheckCircle, contentDescription = "Correct", tint = QuizCorrect)
          }
        }
      }
    }

    item {
      AnimatedVisibility(visible = answered) {
        val wasRight = session.selectedOptionIndex == question.correctIndex
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Surface(
            color = if (wasRight) QuizCorrectBg else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = if (wasRight) "Correct Insight" else "Answer Explained",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (wasRight) QuizCorrect else MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = question.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
          Button(
            onClick = onNext,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("quiz_next_button"),
          ) {
            Text(
              text = if (session.currentIndex + 1 == session.questions.size) "Finish & View Results" else "Next Question",
              style = MaterialTheme.typography.titleSmall,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CompletedQuizView(
  session: QuizSessionState,
  onRetry: () -> Unit,
  onBackToLobby: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val total = session.questions.size.coerceAtLeast(1)
  val pct = ((session.score.toFloat() / total) * 100).toInt()
  val headline = when {
    pct >= 90 -> "Master Cartographer"
    pct >= 70 -> "Seasoned Scholar"
    pct >= 50 -> "Curious Explorer"
    else -> "Atlas Apprentice"
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .widthIn(max = 560.dp)
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.tertiaryContainer,
      shape = RoundedCornerShape(28.dp),
      modifier = Modifier.size(88.dp),
    ) {
      Icon(
        Icons.Outlined.EmojiEvents,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.padding(20.dp),
      )
    }
    Spacer(modifier = Modifier.height(16.dp))
    CategoryBadge(label = session.topic.label)
    Spacer(modifier = Modifier.height(8.dp))
    Text(headline, style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      "You scored ${session.score} out of ${session.questions.size} ($pct%)",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.height(20.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MetricPill("Score", "${session.score}/$total", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
      MetricPill("Accuracy", "$pct%", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
      MetricPill("Streak", "${session.bestStreak}", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
    }
    Spacer(modifier = Modifier.height(24.dp))
    Button(
      onClick = onRetry,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp),
    ) {
      Icon(Icons.Outlined.Replay, contentDescription = null)
      Spacer(modifier = Modifier.width(8.dp))
      Text("Play Again")
    }
    Spacer(modifier = Modifier.height(10.dp))
    OutlinedButton(
      onClick = onBackToLobby,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp),
    ) {
      Text("Choose Another Topic")
    }
  }
}
