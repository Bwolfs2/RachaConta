package dev.bwolf.rachaconta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.bwolf.rachaconta.data.DatabaseHelper
import dev.bwolf.rachaconta.ui.showShortToast
import dev.bwolf.rachaconta.ui.screens.AddExpenseScreen
import dev.bwolf.rachaconta.ui.screens.AddPersonScreen
import dev.bwolf.rachaconta.ui.screens.SplitExpenseScreen
import dev.bwolf.rachaconta.ui.theme.BackgroundApp
import dev.bwolf.rachaconta.ui.theme.CardBorder
import dev.bwolf.rachaconta.ui.theme.DarkTeal
import dev.bwolf.rachaconta.ui.theme.LightTeal
import dev.bwolf.rachaconta.ui.theme.RachaContaTheme
import dev.bwolf.rachaconta.ui.theme.SummaryBg
import dev.bwolf.rachaconta.ui.theme.TextPrimary
import dev.bwolf.rachaconta.ui.theme.TextSecondary

enum class Screen(val route: String) {
    HOME("home"),
    ADD_PERSON("add_person"),
    ADD_EXPENSE("add_expense"),
    SPLIT_EXPENSE("split_expense")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RachaContaTheme {
                val navController = rememberNavController()
                val dbHelper = remember { DatabaseHelper(applicationContext) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.HOME.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.HOME.route) {
                            var participantCount by remember { mutableIntStateOf(0) }
                            var totalAmount by remember { mutableDoubleStateOf(0.0) }
                            LifecycleResumeEffect(Unit) {
                                participantCount = dbHelper.getPessoasParaRatear().size
                                totalAmount = dbHelper.getTotalConta()
                                onPauseOrDispose { }
                            }
                            HomeScreen(
                                participantCount = participantCount,
                                totalAmount = totalAmount,
                                onNavigateToAddPerson = { navController.navigate(Screen.ADD_PERSON.route) },
                                onNavigateToAddExpense = { navController.navigate(Screen.ADD_EXPENSE.route) },
                                onNavigateToSplitExpense = { navController.navigate(Screen.SPLIT_EXPENSE.route) },
                                onClearAllConfirmed = {
                                    dbHelper.clearConta()
                                    participantCount = 0
                                    totalAmount = 0.0
                                    this@MainActivity.showShortToast("Conta zerada. Pronto para uma nova conta!")
                                }
                            )
                        }
                        composable(Screen.ADD_PERSON.route) {
                            AddPersonScreen(
                                dbHelper = dbHelper,
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.ADD_EXPENSE.route) {
                            AddExpenseScreen(
                                dbHelper = dbHelper,
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.SPLIT_EXPENSE.route) {
                            SplitExpenseScreen(
                                dbHelper = dbHelper,
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    participantCount: Int = 0,
    totalAmount: Double = 0.0,
    onNavigateToAddPerson: () -> Unit = {},
    onNavigateToAddExpense: () -> Unit = {},
    onNavigateToSplitExpense: () -> Unit = {},
    onClearAllConfirmed: () -> Unit = {}
) {
    val darkTeal = DarkTeal
    val lightTeal = LightTeal
    val textPrimary = TextPrimary
    var isClearDialogVisible by remember { mutableStateOf(false) }

    if (isClearDialogVisible) {
        AlertDialog(
            onDismissRequest = { isClearDialogVisible = false },
            title = { Text("Nova conta") },
            text = { Text("Isso remove todas as pessoas do rateio e todas as despesas lançadas. Deseja continuar?") },
            confirmButton = {
                TextButton(onClick = {
                    isClearDialogVisible = false
                    onClearAllConfirmed()
                }) { Text("Limpar tudo") }
            },
            dismissButton = {
                TextButton(onClick = { isClearDialogVisible = false }) { Text("Cancelar") }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundApp)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HeaderSection()

        Spacer(modifier = Modifier.height(4.dp))

        SummaryCard(
            participantCountText = if (participantCount == 1) "1 pessoa" else "$participantCount pessoas",
            totalAmountText = "R$ ${String.format("%.2f", totalAmount).replace(".", ",")}"
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Menu Principal",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )

        MenuItemCard(
            icon = Icons.Default.PersonAdd,
            iconBgColor = lightTeal,
            iconTintColor = darkTeal,
            title = "Cadastrar Pessoas",
            subtitle = "Adicionar pagantes ao rateio",
            onClick = onNavigateToAddPerson
        )

        MenuItemCard(
            icon = Icons.Default.Receipt,
            iconBgColor = lightTeal,
            iconTintColor = darkTeal,
            title = "Lançar Despesas",
            subtitle = "Gastos compartilhados ou individuais",
            onClick = onNavigateToAddExpense
        )

        MenuItemCard(
            icon = Icons.Default.Calculate,
            iconBgColor = darkTeal,
            iconTintColor = Color.White,
            title = "Ratear a Conta",
            subtitle = "Calcular valor a pagar por pessoa",
            onClick = onNavigateToSplitExpense
        )

        OutlinedButton(
            onClick = { isClearDialogVisible = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFB34A28))
        ) {
            Icon(
                imageVector = Icons.Default.DeleteSweep,
                contentDescription = null,
                tint = Color(0xFFB34A28)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Nova conta (limpar tudo)",
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB34A28)
            )
        }
    }
}

@Composable
fun HeaderSection(modifier: Modifier = Modifier) {
    val darkTeal = DarkTeal
    val textPrimary = TextPrimary
    val textSecondary = TextSecondary

    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(darkTeal, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = "Logo RachaConta",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "RachaConta",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Partilha simples de contas em refeições coletivas.",
            fontSize = 14.sp,
            color = textSecondary
        )
    }
}

@Composable
fun SummaryCard(
    participantCountText: String,
    totalAmountText: String,
    modifier: Modifier = Modifier
) {
    val darkTeal = DarkTeal
    val textPrimary = TextPrimary
    val textSecondary = TextSecondary
    val cardBorder = CardBorder
    val summaryBg = SummaryBg

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = summaryBg),
        border = BorderStroke(1.dp, cardBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Participantes",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = participantCountText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Total lançado",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = totalAmountText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkTeal
                )
            }
        }
    }
}

@Composable
fun MenuItemCard(
    icon: ImageVector,
    iconBgColor: Color,
    iconTintColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBorder = CardBorder
    val textPrimary = TextPrimary
    val textSecondary = TextSecondary

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, cardBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(iconBgColor, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTintColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = textSecondary
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = textSecondary
            )
        }
    }
}

// -------------------------------------------------------------
// PREVIEWS INDIVIDUAIS E DA TELA COMPLETA
// -------------------------------------------------------------

@Preview(showBackground = true, name = "1. Cabeçalho")
@Composable
fun HeaderSectionPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            HeaderSection()
        }
    }
}

@Preview(showBackground = true, name = "2. Cartão de Resumo")
@Composable
fun SummaryCardPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            SummaryCard(
                participantCountText = "3 pessoas",
                totalAmountText = "R$ 70,00"
            )
        }
    }
}

@Preview(showBackground = true, name = "3. Item do Menu - Padrão")
@Composable
fun MenuItemCardPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            MenuItemCard(
                icon = Icons.Default.PersonAdd,
                iconBgColor = LightTeal,
                iconTintColor = DarkTeal,
                title = "Cadastrar Pessoas",
                subtitle = "Adicionar pagantes ao rateio",
                onClick = { }
            )
        }
    }
}

@Preview(showBackground = true, name = "4. Item do Menu - Destaque")
@Composable
fun MenuItemCardHighlightPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            MenuItemCard(
                icon = Icons.Default.Calculate,
                iconBgColor = DarkTeal,
                iconTintColor = Color.White,
                title = "Ratear a Conta",
                subtitle = "Calcular valor a pagar por pessoa",
                onClick = { }
            )
        }
    }
}

@Preview(showBackground = true, name = "5. Tela Completa")
@Composable
fun HomeScreenPreview() {
    RachaContaTheme {
        HomeScreen()
    }
}
