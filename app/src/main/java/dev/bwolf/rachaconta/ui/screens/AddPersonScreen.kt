package dev.bwolf.rachaconta.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.ui.platform.LocalContext
import dev.bwolf.rachaconta.ui.showShortToast
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun AddPersonScreen(
    dbHelper: DatabaseHelper? = null,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {}
) {
    val darkTeal = DarkTeal
    val textPrimary = TextPrimary
    val cardBorder = CardBorder

    var peopleInRateio by remember {
        mutableStateOf(dbHelper?.getPessoasParaRatear() ?: emptyList())
    }
    var allPeopleSuggestions by remember {
        mutableStateOf(dbHelper?.getTodasAsPessoas() ?: emptyList())
    }
    var personName by remember { mutableStateOf("") }
    var isDropdownExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LifecycleResumeEffect(dbHelper) {
        dbHelper?.let {
            peopleInRateio = it.getPessoasParaRatear()
            allPeopleSuggestions = it.getTodasAsPessoas()
        }
        onPauseOrDispose { }
    }

    val filteredSuggestions = remember(personName, allPeopleSuggestions) {
        if (personName.isBlank()) emptyList()
        else allPeopleSuggestions.filter { it.contains(personName, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundApp)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AddPersonHeader(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(4.dp))

        AddPersonForm(
            personName = personName,
            onNameChange = {
                personName = it
                isDropdownExpanded = true
            },
            suggestions = filteredSuggestions,
            isDropdownExpanded = isDropdownExpanded && filteredSuggestions.isNotEmpty(),
            onSuggestionClick = { selectedName ->
                personName = selectedName
                isDropdownExpanded = false
            },
            onDismissDropdown = { isDropdownExpanded = false },
            onRegisterClick = {
                val trimmedName = personName.trim()
                if (trimmedName.isEmpty()) {
                    context.showShortToast("Informe o nome da pessoa")
                } else if (dbHelper?.insertPessoa(trimmedName) == false) {
                    context.showShortToast("$trimmedName já está no rateio")
                } else {
                    peopleInRateio = dbHelper?.getPessoasParaRatear() ?: (peopleInRateio + trimmedName)
                    allPeopleSuggestions = dbHelper?.getTodasAsPessoas() ?: (allPeopleSuggestions + trimmedName)
                    context.showShortToast("$trimmedName cadastrado(a) com sucesso")
                    personName = ""
                    isDropdownExpanded = false
                }
            }
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Título da Lista
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pessoas no Rateio",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )

            Text(
                text = "${peopleInRateio.size} cadastradas",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = darkTeal
            )
        }

        // Lista de Pessoas Cadastradas no Rateio
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, cardBorder),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column {
                if (peopleInRateio.isEmpty()) {
                    Text(
                        text = "Nenhuma pessoa cadastrada ainda",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                peopleInRateio.forEachIndexed { index, name ->
                    PersonListItem(
                        name = name,
                        tag = "Pagante",
                        avatarChar = name.firstOrNull()?.uppercase() ?: "P",
                        showDivider = index < peopleInRateio.size - 1,
                        onDeleteClick = {
                            dbHelper?.deletePessoaDoRateio(name)
                            peopleInRateio = peopleInRateio - name
                            context.showShortToast("$name removido(a), junto com suas despesas individuais")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AddPersonHeader(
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
            text = "Cadastrar Pessoa",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )
    }
}

@Composable
fun AddPersonForm(
    personName: String,
    onNameChange: (String) -> Unit,
    suggestions: List<String>,
    isDropdownExpanded: Boolean,
    onSuggestionClick: (String) -> Unit,
    onDismissDropdown: () -> Unit,
    onRegisterClick: () -> Unit,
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
                text = "Nome da Pessoa",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = personName,
                    onValueChange = onNameChange,
                    placeholder = {
                        Text("Digite para buscar ou cadastrar", color = Color(0xFF8E9592), fontSize = 14.sp)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = darkTeal,
                        unfocusedBorderColor = cardBorder
                    ),
                    singleLine = true
                )

                // Menu de Sugestões AutoComplete
                DropdownMenu(
                    expanded = isDropdownExpanded,
                    onDismissRequest = onDismissDropdown,
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    suggestions.forEach { suggestion ->
                        DropdownMenuItem(
                            text = { Text(text = suggestion, fontSize = 14.sp, color = textPrimary) },
                            onClick = { onSuggestionClick(suggestion) }
                        )
                    }
                }
            }

            Text(
                text = "Sugestões carregadas da tabela todasAsPessoas",
                fontSize = 11.sp,
                color = textSecondary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onRegisterClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = darkTeal),
                shape = CircleShape
            ) {
                Text(
                    text = "Cadastrar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun PersonListItem(
    name: String,
    tag: String,
    avatarChar: String,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
    onDeleteClick: (() -> Unit)? = null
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
            Row(verticalAlignment = Alignment.CenterVertically) {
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

                Text(
                    text = name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = tag,
                    fontSize = 12.sp,
                    color = textSecondary
                )

                if (onDeleteClick != null) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remover $name",
                            tint = Color(0xFFB34A28)
                        )
                    }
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
fun AddPersonHeaderPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            AddPersonHeader()
        }
    }
}

@Preview(showBackground = true, name = "2. Formulário de Cadastro")
@Composable
fun AddPersonFormPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            AddPersonForm(
                personName = "",
                onNameChange = {},
                suggestions = emptyList(),
                isDropdownExpanded = false,
                onSuggestionClick = {},
                onDismissDropdown = {},
                onRegisterClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "3. Item da Lista de Pessoas")
@Composable
fun PersonListItemPreview() {
    RachaContaTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            PersonListItem(
                name = "José Pereira",
                tag = "Pagante",
                avatarChar = "J",
                showDivider = false
            )
        }
    }
}

@Preview(showBackground = true, name = "4. Tela Completa")
@Composable
fun AddPersonScreenPreview() {
    RachaContaTheme {
        AddPersonScreen()
    }
}
