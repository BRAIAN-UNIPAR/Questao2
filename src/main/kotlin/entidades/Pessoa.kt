package entidades

import org.example.enumeradores.Sexo
import java.math.BigDecimal

open class Pessoa(
    var id: Int? = null,
    val nome : String,
    val idade : Int,
    val sexo : Sexo,//Podemos usar CTRL+SHIFT+R para substituir em massa
    val cpf : String
){
    //Comportamento
    open fun receberConta(conta : Conta, aReceber : BigDecimal){
        conta.saldo = conta.saldo.add(aReceber)
    }
}