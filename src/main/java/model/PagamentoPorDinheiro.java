package model;

import java.math.BigDecimal;

public class PagamentoPorDinheiro implements Pagamento {
    private final BigDecimal valorRecebido;

    public PagamentoPorDinheiro(BigDecimal valorRecebido) {
        validarValor(valorRecebido);
        this.valorRecebido = valorRecebido;
    }

    @Override
    public void processarPagamento(BigDecimal valor) {
        validarValor(valor);
        if (valorRecebido.compareTo(valor) < 0) {
            throw new IllegalStateException(
                    String.format("Valor recebido insuficiente. Faltam R$ %.2f", valor.subtract(valorRecebido)));
        }
        System.out.printf("Pagamento em dinheiro aprovado. Troco: R$ %.2f%n", valorRecebido.subtract(valor));
    }

    @Override
    public FormaPagamento getTipo() {
        return FormaPagamento.DINHEIRO;
    }
}
