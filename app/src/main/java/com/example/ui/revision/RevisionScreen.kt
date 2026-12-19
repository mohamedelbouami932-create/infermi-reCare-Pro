package com.example.ui.revision

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.FlashcardCategory
import com.example.data.model.QuizCategory
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalClinicalStatusColors

@Composable
fun RevisionScreen(
    modifier: Modifier = Modifier,
    viewModel: RevisionViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("revision_mode_selector")
            ) {
                RevisionMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = state.mode == mode,
                        onClick = { viewModel.selectMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = RevisionMode.entries.size
                        ),
                        icon = {
                            Icon(
                                imageVector = if (mode == RevisionMode.QCM) Icons.Filled.Quiz else Icons.Filled.Style,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("revision_mode_${mode.name.lowercase()}")
                    ) {
                        Text(mode.labelFr, maxLines = 1)
                    }
                }
            }

            AnimatedContent(
                targetState = state.mode,
                label = "revision_mode_content"
            ) { mode ->
                when (mode) {
                    RevisionMode.QCM -> QuizSection(state, viewModel)
                    RevisionMode.FLASHCARDS -> FlashcardsSection(state, viewModel)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuizSection(
    state: RevisionUiState,
    viewModel: RevisionViewModel
) {
    val statusColors = LocalClinicalStatusColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuizCategory.entries.forEach { cat ->
                FilterChip(
                    selected = state.selectedQuizCategory == cat,
                    onClick = { viewModel.selectQuizCategory(cat) },
                    label = { Text(cat.labelFr, maxLines = 1) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("quiz_cat_${cat.name.lowercase()}")
                )
            }
        }

        if (state.isQuizFinished) {
            val total = state.quizQuestions.size.coerceAtLeast(1)
            val pct = (state.score * 100) / total
            val (accentFg, accentBg, message) = when {
                pct >= 80 -> Triple(
                    statusColors.stable,
                    statusColors.stableContainer,
                    "Mzyan bzaf! Nta/nti wajed(a) l'examen."
                )
                pct >= 50 -> Triple(
                    statusColors.warning,
                    statusColors.warningContainer,
                    "Niveau mzyan, zid raje3 les fiches li ghltti fihom."
                )
                else -> Triple(
                    statusColors.urgent,
                    statusColors.urgentContainer,
                    "Ma kayn mochkil! Raje3 les cours w 3awd l-quiz."
                )
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = accentBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_summary_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = accentFg,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Résultat final",
                        style = MaterialTheme.typography.titleMedium,
                        color = accentFg
                    )
                    Text(
                        text = "${state.score} / $total",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 40.sp,
                        color = accentFg,
                        modifier = Modifier.testTag("quiz_final_score")
                    )
                    Text(
                        text = "$pct % de bonnes réponses",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentFg
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = accentFg,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = viewModel::restartQuiz,
                        modifier = Modifier.testTag("quiz_restart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Recommencer le QCM")
                    }
                }
            }
            return@Column
        }

        val question = state.currentQuestion ?: return@Column
        val total = state.quizQuestions.size
        val answered = state.selectedOptionIndex != null

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${state.currentQuestionIndex + 1} sur $total",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Score : ${state.score}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LinearProgressIndicator(
                progress = { (state.currentQuestionIndex + 1).toFloat() / total.coerceAtLeast(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = question.category.labelFr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = question.question,
                    style = MaterialTheme.typography.titleMedium
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    question.options.forEachIndexed { idx, option ->
                        val isSelected = state.selectedOptionIndex == idx
                        val isCorrect = idx == question.correctIndex

                        val (bgColor, borderColor, textColor) = when {
                            !answered -> Triple(
                                MaterialTheme.colorScheme.surfaceContainerLow,
                                MaterialTheme.colorScheme.outlineVariant,
                                MaterialTheme.colorScheme.onSurface
                            )
                            isCorrect -> Triple(
                                statusColors.stableContainer,
                                statusColors.stable,
                                statusColors.stable
                            )
                            isSelected && !isCorrect -> Triple(
                                statusColors.urgentContainer,
                                statusColors.urgent,
                                statusColors.urgent
                            )
                            else -> Triple(
                                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = bgColor,
                            border = BorderStroke(if (answered && (isCorrect || isSelected)) 1.5.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !answered) { viewModel.answerQuestion(idx) }
                                .minimumInteractiveComponentSize()
                                .testTag("quiz_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = ('A' + idx).toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textColor,
                                    modifier = Modifier.weight(1f)
                                )
                                if (answered && isCorrect) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Bonne réponse",
                                        tint = statusColors.stable,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else if (answered && isSelected && !isCorrect) {
                                    Icon(
                                        imageVector = Icons.Filled.Cancel,
                                        contentDescription = "Mauvaise réponse",
                                        tint = statusColors.urgent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (answered) {
                    val wasRight = state.selectedOptionIndex == question.correctIndex
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (wasRight) statusColors.stableContainer else statusColors.warningContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (wasRight) "S7i7 ! Bravo" else "Explication :",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (wasRight) statusColors.stable else statusColors.warning
                            )
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (wasRight) statusColors.stable else statusColors.warning
                            )
                        }
                    }

                    Button(
                        onClick = viewModel::nextQuestion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_next_button")
                    ) {
                        Text(
                            if (state.currentQuestionIndex + 1 >= total) {
                                "Voir le résultat"
                            } else {
                                "Question suivante"
                            }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashcardsSection(
    state: RevisionUiState,
    viewModel: RevisionViewModel
) {
    val statusColors = LocalClinicalStatusColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlashcardCategory.entries.forEach { cat ->
                FilterChip(
                    selected = state.selectedFlashcardCategory == cat,
                    onClick = { viewModel.selectFlashcardCategory(cat) },
                    label = { Text(cat.labelFr, maxLines = 1) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("flashcard_cat_${cat.name.lowercase()}")
                )
            }
        }

        val card = state.currentCard ?: return@Column
        val isKnown = card.id in state.knownCardIds
        val rotation by animateFloatAsState(
            targetValue = if (state.isCardFlipped) 180f else 0f,
            animationSpec = tween(durationMillis = 280),
            label = "flashcard_flip"
        )
        val showBack = rotation > 90f

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Carte ${state.currentCardIndex + 1} / ${state.flashcards.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${state.knownInCurrentDeck} maîtrisées",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelLarge,
                color = statusColors.stable
            )
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (showBack) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            border = BorderStroke(
                width = if (isKnown) 1.5.dp else 1.dp,
                color = when {
                    isKnown -> statusColors.stable
                    showBack -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .clip(RoundedCornerShape(18.dp))
                .clickable { viewModel.flipCard() }
                .testTag("flashcard_surface")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .graphicsLayer {
                        if (showBack) rotationY = 180f
                    },
                contentAlignment = Alignment.Center
            ) {
                if (!showBack) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = card.category.labelFr.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = card.frontTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = card.frontHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Touche pour voir la réponse",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "RÉPONSE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                        )
                        Text(
                            text = card.backAnswer,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = card.backDetail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = viewModel::previousCard,
                modifier = Modifier
                    .weight(1f)
                    .testTag("flashcard_prev_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Précédente")
            }

            Button(
                onClick = viewModel::nextCard,
                modifier = Modifier
                    .weight(1f)
                    .testTag("flashcard_next_button")
            ) {
                Text("Suivante")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (isKnown) {
            OutlinedButton(
                onClick = viewModel::toggleCurrentCardKnown,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flashcard_known_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = statusColors.stable,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Mémorisée (à revoir)", color = statusColors.stable)
            }
        } else {
            OutlinedButton(
                onClick = viewModel::toggleCurrentCardKnown,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flashcard_known_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Marquer comme maîtrisée")
            }
        }
    }
}
