package model;

import java.math.BigDecimal;

public interface Pagamento {
    void processarPagamento(BigDecimal valor);

    FormaPagamento getTipo();

    // Regra comum a todas as formas de pagamento.
    default void validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do pagamento deve ser maior que zero.");
        }
    }
}
