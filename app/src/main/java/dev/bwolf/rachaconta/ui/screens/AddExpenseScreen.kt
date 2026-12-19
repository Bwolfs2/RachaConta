package dev.bwolf.rachaconta.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.bwolf.rachaconta.ui.showShortToast
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.bwolf.rachaconta.data.DatabaseHelper
import dev.bwolf.rachaconta.data.ExpenseModel
import dev.bwolf.rachaconta.ui.theme.BackgroundApp
import dev.bwolf.rachaconta.ui.theme.CardBorder
import dev.bwolf.rachaconta.ui.theme.DarkTeal
import dev.bwolf.rachaconta.ui.theme.RachaContaTheme
import dev.bwolf.rachaconta.ui.theme.TextPrimary
import dev.bwolf.rachaconta.ui.theme.TextSecondary

@Composable
fun AddExpenseScreen(
    modifier: Modifier = Modifier,
    dbHelper: DatabaseHelper? = null,
    onBackClick: () -> Unit = {}
) {
    val darkTeal = DarkTeal
    val textPrimary = TextPrimary
    val textSecondary = TextSecondary
    val cardBorder = CardBorder
    val accentOrange = Color(0xFFB34A28)

    val context = LocalContext.current

    var payers by remember {
        mutableStateOf(dbHelper?.getPessoasParaRatear() ?: emptyList())
    }

    var expenses by remember {
        mutableStateOf(dbHelper?.getDespesas() ?: emptyList())
    }

    var expenseValue by remember { mutableStateOf("") }
    var isShared by remember { mutableStateOf(true) }
    var selectedPayer by remember { mutableStateOf(payers.firstOrNull() ?: "") }
    var isPayerDropdownExpanded by remember { mutableStateOf(false) }

    LifecycleResumeEffect(dbHelper) {
        dbHelper?.let {
            payers = it.getPessoasParaRatear()
            expenses = it.getDespesas()
            if (selectedPayer !in payers) selectedPayer = payers.firstOrNull() ?: ""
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
        AddExpenseHeader(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(4.dp))

        AddExpenseForm(
            expenseValue = expenseValue,
            onValueChange = { expenseValue = it },
            isShared = isShared,
            onSharedToggle = { isShared = !isShared },
            selectedPayer = selectedPayer,
            payers = payers,
            isPayerDropdownExpanded = isPayerDropdownExpanded,
            onPayerClick = { isPayerDropdownExpanded = !isPayerDropdownExpanded },
            onPayerSelect = {
                selectedPayer = it
                isPayerDropdownExpanded = false
            },
            onDismissDropdown = { isPayerDropdownExpanded = false },
            onAddClick = {
                val valDouble = expenseValue.replace(",", ".").toDoubleOrNull()
                if (valDouble == null || valDouble <= 0) {
                    context.showShortToast("Informe um valor válido maior que zero")
                } else if (!isShared && selectedPayer.isBlank()) {
                    context.showShortToast("Cadastre uma pessoa e selecione quem paga")
                } else {
                    val payerToSave = if (isShared) null else selectedPayer
                    dbHelper?.insertDespesa(
                        valor = valDouble,
                        isCompartilhada = isShared,
                        quemPaga = payerToSave
                    )
                    expenses = dbHelper?.getDespesas() ?: (expenses + ExpenseModel(valor = valDouble, isCompartilhada = isShared, quemPaga = payerToSave))
                    expenseValue = ""
                    context.showShortToast("Despesa adicionada")
                }
            }
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Título da Lista
        Text(
            text = "Despesas Lançadas",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )

        // Lista de Despesas Lançadas
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, cardBorder),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column {
                if (expenses.isEmpty()) {
                    Text(
                        text = "Nenhuma despesa lançada ainda",
                        fontSize = 13.sp,
                        color = textSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                expenses.forEachIndexed { index, expense ->
                    val isComp = expense.isCompartilhada
                    val titleText = if (isComp) "Despesa Compartilhada" else (expense.quemPaga ?: "Despesa Individual")
                    val subtitleText = if (isComp) "Dividida entre todos (${expense.descricao.ifBlank { "jantar/bebida" }})" else "Despesa individual"
                    val itemColor = if (isComp) darkTeal else accentOrange

                    ExpenseListItem(
                        title = titleText,
                        subtitle = subtitleText,
                        amount = "R$ ${String.format("%.2f", expense.valor).replace(".", ",")}",
                        amountColor = itemColor,
                        subtitleColor = if (isComp) TextSecondary else accentOrange,
                        showDivider = index < expenses.size - 1,
                        onDeleteClick = {
                            dbHelper?.deleteDespesa(expense.id)
                            expenses = dbHelper?.getDespesas() ?: (expenses - expense)
                            context.showShortToast("Despesa removida")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AddExpenseHeader(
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
            text = "Lançar Despesas",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )
    }
}

@Composable
fun AddExpenseForm(
    expenseValue: String,
    onValueChange: (String) -> Unit,
    isShared: Boolean,
    onSharedToggle: () -> Unit,
    selectedPayer: String,
    payers: List<String>,
    isPayerDropdownExpanded: Boolean,
    onPayerClick: () -> Unit,
    onPayerSelect: (String) -> Unit,
    onDismissDropdown: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val darkTeal = DarkTeal
    val textPrimary = TextPrimary
    val textSecondary = TextSecondary
    val cardBorder = CardBorder

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, cardBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Valor da Despesa",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )

            OutlinedTextField(
                value = expenseValue,
                onValueChange = onValueChange,
                placeholder = {
                    Text("R$ 0,00", color = Color(0xFF8E9592), fontSize = 16.sp)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = darkTeal,
                    unfocusedBorderColor = cardBorder
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Text(
                text = "Informe o valor total da despesa",
                fontSize = 11.sp,
                color = textSecondary
            )

            // Opção Despesa Compartilhada
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF4F7F5), RoundedCornerShape(12.dp))
                    .border(1.dp, cardBorder, RoundedCornerShape(12.dp))
                    .clickable { onSharedToggle() }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isShared,
                        onCheckedChange = { onSharedToggle() },
                        colors = CheckboxDefaults.colors(checkedColor = darkTeal)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Despesa Compartilhada",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = textPrimary
                    )
                }
            }

            // Quem Paga (Dropdown - Desabilitado se Despesa Compartilhada estiver marcada)
            Text(
                text = "Quem Paga",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isShared) textSecondary else textPrimary,
                modifier = Modifier.alpha(if (isShared) 0.5f else 1.0f)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (isShared) 0.5f else 1.0f)
                    .border(1.dp, cardBorder, RoundedCornerShape(12.dp))
                    .clickable(enabled = !isShared) { onPayerClick() }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isShared) "Desabilitado (Despesa Compartilhada)" else selectedPayer.ifBlank { "Cadastre uma pessoa primeiro" },
                        fontSize = 14.sp,
                        color = textPrimary
                    )

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Selecionar pagador",
                        tint = textSecondary
                    )
                }

                DropdownMenu(
                    expanded = isPayerDropdownExpanded && !isShared,
                    onDismissRequest = onDismissDropdown,
                    modifier = Modifier.fillMaxWidth(0.85f)
                ) {
                    payers.forEach { payer ->
                        DropdownMenuItem(
                            text = { Text(text = payer, fontSize = 14.sp, color = textPrimary) },
                            onClick = { onPayerSelect(payer) }
                        )
                    }
                }
            }

            Text(
                text = "Desabilitado automaticamente se a despesa for compartilhada",
                fontSize = 11.sp,
                color = textSecondary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onAddClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = darkTeal),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Adicionar Despesa",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun ExpenseListItem(
    title: String,
    subtitle: String,
    amount: String,
    amountColor: Color,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
    subtitleColor: Color = Color(0xFF5A6065),
    onDeleteClick: (() -> Unit)? = null
) {
    val textPrimary = TextPrimary
    val cardBorder = CardBorder

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = subtitleColor
                )
            }

            Text(
                text = amount,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = amountColor
            )

            if (onDeleteClick != null) {
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remover despesa de $amount",
                        tint = Color(0xFFB34A28)
                    )
                }
            }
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
fun AddExpenseHeaderPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            AddExpenseHeader()
        }
    }
}

@Preview(showBackground = true, name = "2. Formulário de Despesa")
@Composable
fun AddExpenseFormPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            AddExpenseForm(
                expenseValue = "",
                onValueChange = {},
                isShared = true,
                onSharedToggle = {},
                selectedPayer = "José Pereira",
                payers = listOf("José Pereira", "Ana Clara", "Lucas Martins"),
                isPayerDropdownExpanded = false,
                onPayerClick = {},
                onPayerSelect = {},
                onDismissDropdown = {},
                onAddClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "3. Item de Despesa Compartilhada")
@Composable
fun SharedExpenseListItemPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ExpenseListItem(
                title = "Despesa Compartilhada",
                subtitle = "Dividida entre todos (jantar)",
                amount = "R$ 45,00",
                amountColor = DarkTeal,
                showDivider = false
            )
        }
    }
}

@Preview(showBackground = true, name = "4. Item de Despesa Individual")
@Composable
fun IndividualExpenseListItemPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ExpenseListItem(
                title = "José Pereira",
                subtitle = "Despesa individual",
                amount = "R$ 10,00",
                amountColor = Color(0xFFB34A28),
                subtitleColor = Color(0xFFB34A28),
                showDivider = false
            )
        }
    }
}

@Preview(showBackground = true, name = "5. Tela Completa")
@Composable
fun AddExpenseScreenPreview() {
    RachaContaTheme {
        AddExpenseScreen()
    }
}
