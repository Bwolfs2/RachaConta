package dev.bwolf.rachaconta.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.bwolf.rachaconta.data.SplitResultModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.bwolf.rachaconta.data.DatabaseHelper
import dev.bwolf.rachaconta.ui.theme.BackgroundApp
import dev.bwolf.rachaconta.ui.theme.CardBorder
import dev.bwolf.rachaconta.ui.theme.DarkTeal
import dev.bwolf.rachaconta.ui.theme.LightTeal
import dev.bwolf.rachaconta.ui.theme.RachaContaTheme
import dev.bwolf.rachaconta.ui.theme.TextPrimary
import dev.bwolf.rachaconta.ui.theme.TextSecondary

@Composable
fun SplitExpenseScreen(
    modifier: Modifier = Modifier,
    dbHelper: DatabaseHelper? = null,
    onBackClick: () -> Unit = {}
) {
    val textPrimary = TextPrimary
    val cardBorder = CardBorder

    var splitResults by remember { mutableStateOf(emptyList<SplitResultModel>()) }
    var totalConta by remember { mutableStateOf(0.0) }
    var totalCompartilhado by remember { mutableStateOf(0.0) }
    var totalIndividual by remember { mutableStateOf(0.0) }
    var countPessoas by remember { mutableStateOf(0) }

    LifecycleResumeEffect(dbHelper) {
        dbHelper?.let {
            splitResults = it.calculateSplit()
            totalConta = it.getTotalConta()
            totalCompartilhado = it.getTotalCompartilhado()
            totalIndividual = it.getTotalIndividual()
            countPessoas = it.getPessoasParaRatear().size
        }
        onPauseOrDispose { }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundApp)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SplitExpenseHeader(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(4.dp))

        SplitSummaryCard(
            totalAmount = "R$ ${String.format("%.2f", totalConta).replace(".", ",")}",
            participantCountText = "$countPessoas pessoas no rateio",
            sharedAmount = "R$ ${String.format("%.2f", totalCompartilhado).replace(".", ",")}",
            individualAmount = "R$ ${String.format("%.2f", totalIndividual).replace(".", ",")}"
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Título da Seção
        Text(
            text = "Valor a Pagar por Pessoa",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )

        // Lista de Valores por Pessoa
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, cardBorder),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column {
                if (splitResults.isEmpty()) {
                    Text(
                        text = "Cadastre pessoas e lance despesas para ver o rateio",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                splitResults.forEachIndexed { index, result ->
                    val breakdownText = if (result.individualAmount > 0) {
                        "R$ ${String.format("%.2f", result.sharedAmount).replace(".", ",")} rateio + R$ ${String.format("%.2f", result.individualAmount).replace(".", ",")} individual"
                    } else {
                        "R$ ${String.format("%.2f", result.sharedAmount).replace(".", ",")} rateio"
                    }

                    SplitResultListItem(
                        avatarChar = result.name.firstOrNull()?.uppercase() ?: "P",
                        name = result.name,
                        breakdown = breakdownText,
                        totalAmount = "R$ ${String.format("%.2f", result.totalAmount).replace(".", ",")}",
                        showDivider = index < splitResults.size - 1
                    )
                }
            }
        }
    }
}

@Composable
fun SplitExpenseHeader(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {}
) {
    val textPrimary = TextPrimary

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .size(40.dp)
                .background(Color(0xFFEEF2F0), CircleShape)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
                tint = textPrimary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = "Ratear Despesa",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )
    }
}

@Composable
fun SplitSummaryCard(
    totalAmount: String,
    participantCountText: String,
    sharedAmount: String,
    individualAmount: String,
    modifier: Modifier = Modifier
) {
    val darkTeal = DarkTeal
    val textPrimary = TextPrimary
    val textSecondary = TextSecondary
    val cardBorder = CardBorder
    val accentOrange = Color(0xFFB34A28)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, cardBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Linha Superior: Total da Conta
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total da Conta",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = participantCountText,
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }

                Text(
                    text = totalAmount,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkTeal
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = cardBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // Linha Inferior: Subtotais
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Compartilhadas",
                        fontSize = 11.sp,
                        color = textSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = sharedAmount,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Individuais",
                        fontSize = 11.sp,
                        color = textSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = individualAmount,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentOrange
                    )
                }
            }
        }
    }
}

@Composable
fun SplitResultListItem(
    avatarChar: String,
    name: String,
    breakdown: String,
    totalAmount: String,
    showDivider: Boolean,
    modifier: Modifier = Modifier
) {
    val darkTeal = DarkTeal
    val lightTeal = LightTeal
    val textPrimary = TextPrimary
    val textSecondary = TextSecondary
    val cardBorder = CardBorder

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(lightTeal, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = avatarChar,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = darkTeal
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = breakdown,
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = totalAmount,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = darkTeal
            )
        }

        if (showDivider) {
            HorizontalDivider(color = cardBorder, thickness = 1.dp)
        }
    }
}

// -------------------------------------------------------------
// PREVIEWS INDIVIDUAIS E DA TELA COMPLETA
// -------------------------------------------------------------

@Preview(showBackground = true, name = "1. Cabeçalho")
@Composable
fun SplitExpenseHeaderPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            SplitExpenseHeader()
        }
    }
}

@Preview(showBackground = true, name = "2. Cartão de Resumo do Rateio")
@Composable
fun SplitSummaryCardPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            SplitSummaryCard(
                totalAmount = "R$ 70,00",
                participantCountText = "3 pessoas no rateio",
                sharedAmount = "R$ 60,00",
                individualAmount = "R$ 10,00"
            )
        }
    }
}

@Preview(showBackground = true, name = "3. Item de Valor por Pessoa")
@Composable
fun SplitResultListItemPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            SplitResultListItem(
                avatarChar = "J",
                name = "José Pereira",
                breakdown = "R$ 20,00 rateio + R$ 10,00 individual",
                totalAmount = "R$ 30,00",
                showDivider = false
            )
        }
    }
}

@Preview(showBackground = true, name = "4. Tela Completa")
@Composable
fun SplitExpenseScreenPreview() {
    RachaContaTheme {
        SplitExpenseScreen()
    }
}
