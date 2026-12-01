package model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Contato {
    @Column(nullable = false, length = 100)
    private String email;
    @Column(nullable = false, length = 30)
    private String telefone;

    protected Contato() {
    }

    public Contato(String email, String telefone) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email inválido.");
        }
        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("Telefone inválido.");
        }
        this.email = email;
        this.telefone = telefone;
    }

    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
}
