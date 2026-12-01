package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@DiscriminatorValue("PESO")
public class ProdutoPorPeso extends Produto {

    protected ProdutoPorPeso() {
    }

    public ProdutoPorPeso(String nome, BigDecimal precoPorKg, BigDecimal estoqueEmKg) {
        super(nome, precoPorKg, estoqueEmKg);
    }

    @Override
    public BigDecimal calcularPrecoVenda(BigDecimal quantidadeEmKg) {
        validarQuantidade(quantidadeEmKg);
        // Preço por kg × kg, arredondado para centavos.
        return getPreco().multiply(quantidadeEmKg).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getUnidadeMedida() {
        return "kg";
    }
}
