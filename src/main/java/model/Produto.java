package model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "produto")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", length = 20)
public abstract class Produto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(name = "quantidade_estoque", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantidadeEstoque;

    @ManyToMany
    @JoinTable(name = "produto_categoria",
            joinColumns = @JoinColumn(name = "produto_id"),
            inverseJoinColumns = @JoinColumn(name = "categoria_id"))
    private List<Categoria> categorias = new ArrayList<>();

    protected Produto() {
    }

    public Produto(String nome, BigDecimal preco, BigDecimal quantidadeEstoque) {
        atualizarDados(nome, preco, quantidadeEstoque);
    }

    public void atualizarDados(String nome, BigDecimal preco, BigDecimal quantidadeEstoque) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome inválido. O nome não pode ser vazio.");
        }
        if (preco == null || preco.setScale(2, RoundingMode.HALF_UP).compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Preço inválido. O preço deve ser maior que zero.");
        }
        if (quantidadeEstoque == null || quantidadeEstoque.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Estoque inválido. A quantidade não pode ser negativa.");
        }
        validarFormato(quantidadeEstoque);

        this.nome = nome;
        this.preco = preco.setScale(2, RoundingMode.HALF_UP);
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public BigDecimal getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public List<Categoria> getCategorias() {
        return new ArrayList<>(categorias);
    }

    public void adicionarCategoria(Categoria categoria) {
        if (!categorias.contains(categoria)) {
            categorias.add(categoria);
        }
    }

    public void limparCategorias() {
        categorias.clear();
    }

    public void adicionarEstoque(BigDecimal quantidade) {
        validarQuantidade(quantidade);
        quantidadeEstoque = quantidadeEstoque.add(quantidade);
    }

    public void removerEstoque(BigDecimal quantidade) {
        if (!possuiEstoque(quantidade)) {
            throw new IllegalStateException("Estoque insuficiente para o produto " + nome
                    + ". Disponível: " + quantidadeEstoque + " " + getUnidadeMedida());
        }
        quantidadeEstoque = quantidadeEstoque.subtract(quantidade);
    }

    public boolean possuiEstoque(BigDecimal quantidade) {
        validarQuantidade(quantidade);
        return quantidade.compareTo(quantidadeEstoque) <= 0;
    }

    protected void validarQuantidade(BigDecimal quantidade) {
        if (quantidade == null || quantidade.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        validarFormato(quantidade);
    }

    // O banco guarda DECIMAL(10,2). As subclasses podem deixar a regra mais restrita.
    protected void validarFormato(BigDecimal quantidade) {
        if (quantidade.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Use no máximo duas casas decimais.");
        }
    }

    public abstract BigDecimal calcularPrecoVenda(BigDecimal quantidade);

    public abstract String getUnidadeMedida();
}
