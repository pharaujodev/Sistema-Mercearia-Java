package model;

import jakarta.persistence.*;
import java.math.BigDecimal;

// Entidade associativa entre Venda e Produto (N:M com atributos próprios).
@Entity
@Table(name = "item_venda")
public class ItemVenda {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn(name = "venda_id", nullable = false)
    private Venda venda;

    @ManyToOne
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quantidade;

    // Preço no momento da venda: não muda se o produto mudar de preço depois.
    @Column(name = "preco_unitario_vendido", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitarioVendido;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    protected ItemVenda() {
    }

    public ItemVenda(Produto produto, BigDecimal quantidade) {
        if (!produto.possuiEstoque(quantidade)) {
            throw new IllegalStateException("Estoque insuficiente para o produto " + produto.getNome() + ".");
        }
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitarioVendido = produto.getPreco();
        this.subtotal = produto.calcularPrecoVenda(quantidade);
    }

    public long getId() { return id; }
    public Venda getVenda() { return venda; }
    public Produto getProduto() { return produto; }
    public BigDecimal getQuantidade() { return quantidade; }
    public BigDecimal getPrecoUnitarioVendido() { return precoUnitarioVendido; }
    public BigDecimal getSubtotal() { return subtotal; }

    void setVenda(Venda venda) {
        this.venda = venda;
    }
}
