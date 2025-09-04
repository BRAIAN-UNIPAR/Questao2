package org.example

import org.example.entidadeGerenciadora.EntidadeJDBC
import ui.menu
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    val banco = EntidadeJDBC(
        url = "jdbc:postgresql://localhost:5432/revisao",
        user = "postgres",
        password = "postgres"//no caso de vocês provavelmente será postgres
    )
    banco.criarTabelasPessoaProfissional()
    menu()
}