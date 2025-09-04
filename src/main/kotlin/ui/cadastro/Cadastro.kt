package ui.cadastro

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

    val banco = EntidadeJDBC(
        url = "jdbc:postgresql://localhost:5432/revisao",
        user = "postgres",
        password = "postgres"//no caso de vocês provavelmente será postgres
    )
    banco.criarTabelasPessoaProfissional()

    banco.cadastrarProfissional(profissional)
}

fun cadastrarCaixaDAgua() {
    println("Digite a capacidade: ")
    val litros = readln().toDouble()

    println("Digite a altura: ")
    val alt = readln().toDouble()

    println("Digite a largura: ")
    val larg = readln().toDouble()

    println("Digite a profundidade: ")
    val prof = readln().toDouble()

    println("Digite o blabla: ")
    val blabla = readln()

    println("MATERIAIS: ")
    println("1 - PLASTICO")
    println("2 - PVC")
    println("3 - METAL")
    println("4 - ARGAMASSA")
    println("Escolha o número do material: ")
    val opcaoMaterial = readln().toInt()
    var material: Material = Material.PLASTICO
    when (opcaoMaterial) {
        1 -> material = Material.PLASTICO
        2 -> material = Material.PVC
        3 -> material = Material.METAL
        4 -> material = Material.ARGAMASSA
    }
    val banco = EntidadeJDBC(
        url = "jdbc:postgresql://localhost:5432/revisao",
        user = "postgres",
        password = "postgres"//no caso de vocês provavelmente será postgres
    )
    banco.criarTabela()
    banco.cadastrarCaixa(
        CaixaDAgua(
            material = material,
            largura = larg,
            altura = alt,
            profundidade = prof,
            capacidade = litros,
            blabla = blabla
        )
    )
}
