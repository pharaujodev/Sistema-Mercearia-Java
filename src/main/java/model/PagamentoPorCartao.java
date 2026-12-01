package model;

import java.math.BigDecimal;

public class PagamentoPorCartao implements Pagamento {

    @Override
    public void processarPagamento(BigDecimal valor) {
        validarValor(valor);
        System.out.printf("Pagamento via cartão aprovado. Valor: R$ %.2f%n", valor);
    }

    @Override
    public FormaPagamento getTipo() {
        return FormaPagamento.CARTAO;
    }
}
