package org.example.ui.cadastro

import entidades.CaixaDAgua
import entidades.Pessoa
import entidades.Profissional
import org.example.entidadeGerenciadora.EntidadeJDBC
import org.example.enumeradores.Funcao
import org.example.enumeradores.Material
import org.example.enumeradores.Setor
import org.example.enumeradores.Sexo
import java.math.BigDecimal

fun cadastrarPessoa() {
    println("Digite o nome:")
    val nome = readln()
    println("Digite a idade:")
    val idade = readln().toInt()
    println("Digite o CPF:")
    val cpf = readln()
    println("Digite o sexo (MASCULINO/FEMININO):")
    val sexo = Sexo.valueOf(readln().uppercase())

    println("Digite a função (OPERADOR/ENGENHEIRO):")
    val funcao = Funcao.valueOf(readln().uppercase())
    println("Digite o salário:")
    val salario = BigDecimal(readln())
    println("Digite a experiência em anos:")
    val experiencia = readln().toInt()
    println("Digite a habilidade:")
    val habilidade = readln()
    println("Digite o setor (INSTALACAO/MANUTENCAO):")
    val setor = Setor.valueOf(readln().uppercase())

    println("Digite os equipamentos separados por vírgula:")
    val equipamentos = readln().split(",").map { it.trim() }

    val profissional = Profissional(
        nome = nome,
        idade = idade,
        sexo = sexo,
        cpf = cpf,
        funcao = funcao,
        salario = salario,
        experiencia = experiencia,
        habilidade = habilidade,
        setor = setor,
        equipamento = equipamentos
    )

    val db = EntidadeJDBC(
        url = "jdbc:postgresql://localhost:5432/seu_banco",
        user = "seu_usuario",
        password = "sua_senha"
    )

    db.cadastrarProfissional(profissional)
}