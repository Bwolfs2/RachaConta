package dev.bwolf.rachaconta.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class ExpenseModel(
    val id: Long = 0,
    val valor: Double,
    val isCompartilhada: Boolean,
    val quemPaga: String? = null,
    val descricao: String = ""
)

data class SplitResultModel(
    val name: String,
    val sharedAmount: Double,
    val individualAmount: Double,
    val totalAmount: Double
)

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "RachaConta.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_TODAS_AS_PESSOAS = "todasAsPessoas"
        const val COLUMN_TODAS_ID = "id"
        const val COLUMN_TODAS_NOME = "nome"

        const val TABLE_PESSOA_PARA_RATEAR = "pessoaParaRatear"
        const val COLUMN_RATEAR_ID = "id"
        const val COLUMN_RATEAR_NOME = "nome"

        const val TABLE_DESPESAS = "despesas"
        const val COLUMN_DESPESA_ID = "id"
        const val COLUMN_DESPESA_VALOR = "valor"
        const val COLUMN_DESPESA_IS_COMPARTILHADA = "is_compartilhada"
        const val COLUMN_DESPESA_QUEM_PAGA = "quem_paga"
        const val COLUMN_DESPESA_DESCRICAO = "descricao"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTodasPessoasTable = """
            CREATE TABLE $TABLE_TODAS_AS_PESSOAS (
                $COLUMN_TODAS_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TODAS_NOME TEXT UNIQUE NOT NULL
            )
        """.trimIndent()

        val createPessoaRatearTable = """
            CREATE TABLE $TABLE_PESSOA_PARA_RATEAR (
                $COLUMN_RATEAR_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_RATEAR_NOME TEXT UNIQUE NOT NULL
            )
        """.trimIndent()

        val createDespesasTable = """
            CREATE TABLE $TABLE_DESPESAS (
                $COLUMN_DESPESA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_DESPESA_VALOR REAL NOT NULL,
                $COLUMN_DESPESA_IS_COMPARTILHADA INTEGER NOT NULL,
                $COLUMN_DESPESA_QUEM_PAGA TEXT,
                $COLUMN_DESPESA_DESCRICAO TEXT
            )
        """.trimIndent()

        db.execSQL(createTodasPessoasTable)
        db.execSQL(createPessoaRatearTable)
        db.execSQL(createDespesasTable)

        // Inserir dados de exemplo (da avaliação)
        db.execSQL("INSERT OR IGNORE INTO $TABLE_TODAS_AS_PESSOAS ($COLUMN_TODAS_NOME) VALUES ('José Pereira'), ('Ana Clara'), ('Lucas Martins'), ('Carlos Silva'), ('Mariana Souza');")
        db.execSQL("INSERT OR IGNORE INTO $TABLE_PESSOA_PARA_RATEAR ($COLUMN_RATEAR_NOME) VALUES ('José Pereira'), ('Ana Clara'), ('Lucas Martins');")

        db.execSQL("INSERT INTO $TABLE_DESPESAS ($COLUMN_DESPESA_VALOR, $COLUMN_DESPESA_IS_COMPARTILHADA, $COLUMN_DESPESA_QUEM_PAGA, $COLUMN_DESPESA_DESCRICAO) VALUES (45.0, 1, NULL, 'jantar');")
        db.execSQL("INSERT INTO $TABLE_DESPESAS ($COLUMN_DESPESA_VALOR, $COLUMN_DESPESA_IS_COMPARTILHADA, $COLUMN_DESPESA_QUEM_PAGA, $COLUMN_DESPESA_DESCRICAO) VALUES (15.0, 1, NULL, 'bebida');")
        db.execSQL("INSERT INTO $TABLE_DESPESAS ($COLUMN_DESPESA_VALOR, $COLUMN_DESPESA_IS_COMPARTILHADA, $COLUMN_DESPESA_QUEM_PAGA, $COLUMN_DESPESA_DESCRICAO) VALUES (10.0, 0, 'José Pereira', 'bebida individual');")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TODAS_AS_PESSOAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PESSOA_PARA_RATEAR")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DESPESAS")
        onCreate(db)
    }

    fun insertPessoa(nome: String): Boolean {
        val trimmed = nome.trim()
        if (trimmed.isEmpty()) return false

        val db = writableDatabase

        val cvTodas = ContentValues().apply {
            put(COLUMN_TODAS_NOME, trimmed)
        }
        db.insertWithOnConflict(TABLE_TODAS_AS_PESSOAS, null, cvTodas, SQLiteDatabase.CONFLICT_IGNORE)

        val cvRatear = ContentValues().apply {
            put(COLUMN_RATEAR_NOME, trimmed)
        }
        val result = db.insertWithOnConflict(TABLE_PESSOA_PARA_RATEAR, null, cvRatear, SQLiteDatabase.CONFLICT_IGNORE)

        return result != -1L
    }

    fun getTodasAsPessoas(): List<String> {
        val list = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_TODAS_NOME FROM $TABLE_TODAS_AS_PESSOAS ORDER BY $COLUMN_TODAS_NOME ASC", null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(it.getString(0))
            }
        }
        return list
    }

    fun getPessoasParaRatear(): List<String> {
        val list = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_RATEAR_NOME FROM $TABLE_PESSOA_PARA_RATEAR ORDER BY $COLUMN_RATEAR_ID ASC", null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(it.getString(0))
            }
        }
        return list
    }

    fun insertDespesa(valor: Double, isCompartilhada: Boolean, quemPaga: String?, descricao: String = ""): Boolean {
        if (valor <= 0.0) return false

        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COLUMN_DESPESA_VALOR, valor)
            put(COLUMN_DESPESA_IS_COMPARTILHADA, if (isCompartilhada) 1 else 0)
            put(COLUMN_DESPESA_QUEM_PAGA, if (isCompartilhada) null else quemPaga)
            put(COLUMN_DESPESA_DESCRICAO, descricao)
        }

        val id = db.insert(TABLE_DESPESAS, null, cv)
        return id != -1L
    }

    /**
     * Remove a pessoa do rateio e as despesas individuais dela.
     * Mantém o nome em todasAsPessoas para continuar sugerido no autocomplete.
     */
    fun deletePessoaDoRateio(nome: String): Boolean {
        val db = writableDatabase
        db.delete(
            TABLE_DESPESAS,
            "$COLUMN_DESPESA_IS_COMPARTILHADA = 0 AND $COLUMN_DESPESA_QUEM_PAGA = ?",
            arrayOf(nome)
        )
        return db.delete(TABLE_PESSOA_PARA_RATEAR, "$COLUMN_RATEAR_NOME = ?", arrayOf(nome)) > 0
    }

    fun deleteDespesa(id: Long): Boolean {
        return writableDatabase.delete(TABLE_DESPESAS, "$COLUMN_DESPESA_ID = ?", arrayOf(id.toString())) > 0
    }

    /** Zera a conta atual (pessoas do rateio e despesas), preservando o histórico de sugestões. */
    fun clearConta() {
        val db = writableDatabase
        db.delete(TABLE_DESPESAS, null, null)
        db.delete(TABLE_PESSOA_PARA_RATEAR, null, null)
    }

    fun getDespesas(): List<ExpenseModel> {
        val list = mutableListOf<ExpenseModel>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_DESPESA_ID, $COLUMN_DESPESA_VALOR, $COLUMN_DESPESA_IS_COMPARTILHADA, $COLUMN_DESPESA_QUEM_PAGA, $COLUMN_DESPESA_DESCRICAO FROM $TABLE_DESPESAS ORDER BY $COLUMN_DESPESA_ID ASC", null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    ExpenseModel(
                        id = it.getLong(0),
                        valor = it.getDouble(1),
                        isCompartilhada = it.getInt(2) == 1,
                        quemPaga = it.getString(3),
                        descricao = it.getString(4) ?: ""
                    )
                )
            }
        }
        return list
    }

    fun calculateSplit(): List<SplitResultModel> {
        return SplitCalculator.calculate(getPessoasParaRatear(), getDespesas())
    }

    fun getTotalConta(): Double {
        return getDespesas().sumOf { it.valor }
    }

    fun getTotalCompartilhado(): Double {
        return getDespesas().filter { it.isCompartilhada }.sumOf { it.valor }
    }

    fun getTotalIndividual(): Double {
        return getDespesas().filter { !it.isCompartilhada }.sumOf { it.valor }
    }
}
