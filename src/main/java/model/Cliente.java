package model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cliente")
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 100)
    private String nome;

    // Email e telefone ficam na própria tabela cliente.
    @Embedded
    private Contato contato;

    @Column(nullable = false, length = 200)
    private String endereco;

    // Lado "Um" da relação. O dono é Venda.cliente (coluna cliente_id).
    @OneToMany(mappedBy = "cliente")
    private List<Venda> vendas = new ArrayList<>();

    protected Cliente() {
    }

    public Cliente(String nome, String email, String telefone, String endereco) {
        atualizarDados(nome, email, telefone, endereco);
    }

    public void atualizarDados(String nome, String email, String telefone, String endereco) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome inválido.");
        }
        if (endereco == null || endereco.isBlank()) {
            throw new IllegalArgumentException("Endereço inválido.");
        }
        Contato novoContato = new Contato(email, telefone); // valida email e telefone
        this.nome = nome;
        this.endereco = endereco;
        this.contato = novoContato;
    }

    public long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return contato.getEmail(); }
    public String getTelefone() { return contato.getTelefone(); }
    public String getEndereco() { return endereco; }
    public List<Venda> getVendas() { return new ArrayList<>(vendas); }

    // Chamado pelo construtor de Venda para manter os dois lados sincronizados.
    void adicionarVenda(Venda venda) {
        vendas.add(venda);
    }
}
