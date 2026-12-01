package model;

import jakarta.persistence.*;

@Entity
@Table(name = "categoria")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 100, unique = true)
    private String nome;

    protected Categoria() {
    }

    public Categoria(String nome) {
        setNome(nome);
    }

    public long getId() { return id; }
    public String getNome() { return nome; }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da categoria inválido.");
        }
        this.nome = nome;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | " + nome;
    }
}
