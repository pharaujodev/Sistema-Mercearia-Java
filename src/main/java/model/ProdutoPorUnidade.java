package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@DiscriminatorValue("UNIDADE")
public class ProdutoPorUnidade extends Produto {

    protected ProdutoPorUnidade() {
    }

    public ProdutoPorUnidade(String nome, BigDecimal preco, BigDecimal quantidadeEstoque) {
        super(nome, preco, quantidadeEstoque);
    }

    // Ex.: 3 ou 3.00 é aceito; 2.5 não.
    @Override
    protected void validarFormato(BigDecimal quantidade) {
        if (quantidade.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Produtos por unidade devem usar quantidades inteiras.");
        }
    }

    @Override
    public BigDecimal calcularPrecoVenda(BigDecimal quantidade) {
        validarQuantidade(quantidade);
        return getPreco().multiply(quantidade).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getUnidadeMedida() {
        return "un";
    }
}
