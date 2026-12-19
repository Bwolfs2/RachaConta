# RachaConta

Aplicativo Android para dividir a conta de uma refeição coletiva: despesas compartilhadas são rateadas entre todos e despesas individuais são cobradas apenas de quem consumiu.

Trabalho da disciplina de Android Aplicado (Ciclo de Vida, SQLite e Listas) — Especialização em Programação para Dispositivos Móveis, UTFPR.

## Funcionalidades

- **Cadastrar pessoas** com autocomplete a partir de nomes já usados (`todasAsPessoas`) e lista de quem participa do rateio (`pessoaParaRatear`).
- **Lançar despesas** compartilhadas ou individuais (o campo "Quem Paga" é desabilitado quando a despesa é compartilhada).
- **Ratear a conta**, mostrando o valor a pagar por pessoa.
- Remover pessoas e despesas, e zerar tudo para uma **nova conta**.

Exemplo: jantar de R$ 45 + bebida compartilhada de R$ 15 + bebida individual de R$ 10 do José, entre 3 pessoas, resulta em R$ 20 / R$ 30 / R$ 20.

## Tecnologias

Kotlin, Jetpack Compose (Material 3), Navigation Compose, SQLite (`SQLiteOpenHelper`).

## Como executar

Abra o projeto no Android Studio e execute o módulo `app` (minSdk 30). Para rodar os testes unitários:

```
./gradlew :app:testDebugUnitTest
```
