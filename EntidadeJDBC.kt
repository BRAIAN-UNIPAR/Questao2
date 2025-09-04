package org.example.entidadeGerenciadora

import entidades.CaixaDAgua
import entidades.Pessoa
import entidades.Profissional
import org.example.enumeradores.Material
import org.example.enumeradores.Sexo
import java.math.BigDecimal
import java.sql.Connection
import java.sql.DriverManager

class EntidadeJDBC(
    val url: String,
    val user: String,
    val password: String
) {
    fun conectar(): Connection? {
        try {
            val coneccao: Connection =
                DriverManager.getConnection(this.url, this.user, this.password)

            println("Conectou!")
            return coneccao
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    fun criarTabela() {
        val conecao = conectar()
        val statement = conecao!!.createStatement()

        val jpql = statement.execute(
            "CREATE TABLE IF NOT EXISTS" +
                    " CaixaDaAgua (" +
                    " id serial NOT NULL PRIMARY KEY," +
                    " material varchar(255)," +
                    " capacidade double precision, " +
                    " altura double precision," +
                    " largura double precision," +
                    " profundidade double precision, " +
                    " blabla varchar(255))"
        )
        println("Resposta do banco: $jpql")

        statement.close()
        conecao.close()
    }

    fun cadastrarCaixa(c: CaixaDAgua) {
        val conecao = conectar()
        val jpql = "INSERT INTO CaixaDaAgua" +
                " (material, capacidade, altura, largura, profundidade, blabla)" +
                " VALUES (?, ?, ?, ?, ?, ?)"
        val statement = conecao!!.prepareStatement(jpql)
        //ENUM pode salvar como String
        statement.setString(1, c.material.name)
        statement.setDouble(2, c.capacidade!!)
        statement.setDouble(3, c.altura)
        statement.setDouble(4, c.largura)
        statement.setDouble(5, c.profundidade)
        statement.setString(6, c.blabla)
        statement.executeUpdate()

        statement.close()
        conecao.close()
    }

    fun listarCaixa(): List<CaixaDAgua> {
        val caixas = mutableListOf<CaixaDAgua>()
        val conexao = DriverManager.getConnection(url, user, password)
        val sql = "SELECT * FROM CaixaDaAgua"
        val statement = conexao.prepareStatement(sql)
        val resultado = statement.executeQuery()

        while (resultado.next()) {
            val id = resultado.getLong("id")
            val materialStr = resultado.getString("material")
            val capacidadeStr = resultado.getString("capacidade") // varchar no banco
            val altura = resultado.getDouble("altura")
            val largura = resultado.getDouble("largura")
            val profundidade = resultado.getDouble("profundidade")
            val blabla = resultado.getString("blabla")

            // 🔄 Convertendo String para BigDecimal com segurança
            val capacidade: Double? = try {
                BigDecimal(capacidadeStr).toDouble()
            } catch (e: Exception) {
                println("Erro ao converter capacidade: $capacidadeStr")
                null
            }

            println("capacidade: " + capacidade)
            val material = Material.valueOf(materialStr.uppercase())

            val caixa = CaixaDAgua(
                id = id,
                material = material,
                capacidade = capacidade,
                altura = altura,
                largura = largura,
                profundidade = profundidade,
                blabla = blabla
            )
            caixas.add(caixa)
        }

        resultado.close()
        statement.close()
        conexao.close()

        return caixas
    }

    fun listarPessoas(nomeFiltro: String): List<Pessoa> {
        val pessoas = mutableListOf<Pessoa>()
        val conexao = DriverManager.getConnection(url, user, password)

        val sql = "SELECT * FROM Pessoa WHERE LOWER(nome) LIKE ?"
        val statement = conexao.prepareStatement(sql)
        
        statement.setString(1, "%${nomeFiltro.lowercase()}%")
        val resultado = statement.executeQuery()

        while (resultado.next()) {
            val id = resultado.getInt("id")
            val nome = resultado.getString("nome")
            val idade = resultado.getInt("idade")
            val sexoStr = resultado.getString("sexo")
            val cpf = resultado.getString("cpf")

            // Converter string para enum Sexo (ajuste conforme o enum)
            val sexo = Sexo.valueOf(sexoStr.uppercase())

            val pessoa = Pessoa(
                id = id,
                nome = nome,
                idade = idade,
                sexo = sexo,
                cpf = cpf
            )
            pessoas.add(pessoa)
        }

        resultado.close()
        statement.close()
        conexao.close()

        return pessoas
    }

    fun editarCaixa(c: CaixaDAgua) {
        val conecao = conectar()
        val jpql = "UPDATE CaixaDaAgua" +
                " SET (material = ?, capacidade = ?, altura = ?, " +
                "largura = ?, profundidade = ?, blabla = ?)" +
                " WHERE id = ?"
        val statement = conecao!!.prepareStatement(jpql)
        //ENUM pode salvar como String
        statement.setString(1, c.material.name)
        statement.setDouble(2, c.capacidade!!)
        statement.setDouble(3, c.altura)
        statement.setDouble(4, c.largura)
        statement.setDouble(5, c.profundidade)
        statement.setString(6, c.blabla)
        statement.setLong(7, c.id)
        statement.executeUpdate()

        statement.close()
        conecao.close()
    }

    fun excluirCaixa(id: Long) {
        val conecao = conectar()
        val jpql = "DELETE FROM CaixaDaAgua WHERE id = ?"
        val statement = conecao!!.prepareStatement(jpql)
        statement.setLong(1, id)
        statement.executeUpdate()

        statement.close()
        conecao.close()
    }

    fun cadastrarProfissional(p: Profissional) {
        val conexao = conectar()

        // 1. Inserir Pessoa
        val insertPessoa = "INSERT INTO Pessoa (nome, idade, sexo, cpf) VALUES (?, ?, ?, ?) RETURNING id"
        val stmtPessoa = conexao!!.prepareStatement(insertPessoa)
        stmtPessoa.setString(1, p.nome)
        stmtPessoa.setInt(2, p.idade)
        stmtPessoa.setString(3, p.sexo.name)
        stmtPessoa.setString(4, p.cpf)

        val rs = stmtPessoa.executeQuery()
        var pessoaId = -1
        if (rs.next()) {
            pessoaId = rs.getInt("id")
            p.id = pessoaId // Atualiza o ID na instância de Pessoa
        }

        stmtPessoa.close()

        // 2. Inserir Profissional
        val insertProf = """
        INSERT INTO Profissional (
            pessoa_id, funcao, salario, experiencia, habilidade, setor, equipamento
        ) VALUES (?, ?, ?, ?, ?, ?, ?)
    """.trimIndent()

        val stmtProf = conexao.prepareStatement(insertProf)
        stmtProf.setInt(1, pessoaId)
        stmtProf.setString(2, p.funcao.name)
        stmtProf.setBigDecimal(3, p.salario)
        stmtProf.setInt(4, p.experiencia)
        stmtProf.setString(5, p.habilidade)
        stmtProf.setString(6, p.setor.name)
        stmtProf.setString(7, p.equipamento.joinToString(",")) // Salva como texto

        stmtProf.executeUpdate()
        stmtProf.close()
        conexao.close()

        println("Profissional cadastrado com sucesso!")
    }

    fun criarTabelasPessoaProfissional() {
        val conexao = conectar()
        val stmt = conexao!!.createStatement()

        stmt.execute(
            """
        CREATE TABLE IF NOT EXISTS Pessoa (
            id SERIAL PRIMARY KEY,
            nome VARCHAR(255),
            idade INT,
            sexo VARCHAR(20),
            cpf VARCHAR(20) UNIQUE
        )
    """.trimIndent()
        )

        stmt.execute(
            """
        CREATE TABLE IF NOT EXISTS Profissional (
            id SERIAL PRIMARY KEY,
            pessoa_id INT REFERENCES Pessoa(id),
            funcao VARCHAR(50),
            salario NUMERIC(10,2),
            experiencia INT,
            habilidade VARCHAR(255),
            setor VARCHAR(50),
            equipamento TEXT
        )
    """.trimIndent()
        )

        stmt.close()
        conexao.close()
    }
}