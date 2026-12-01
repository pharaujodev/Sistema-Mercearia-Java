package bd;

import jakarta.persistence.EntityManager;
import model.Cliente;
import java.util.List;

public class ClienteDAO {

    public void create(Cliente cliente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(cliente);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Cliente> readAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Cliente c ORDER BY c.id", Cliente.class).getResultList();
        } finally {
            em.close();
        }
    }

    // JOIN FETCH carrega as vendas junto, para usá-las depois que o EntityManager fechar.
    public Cliente readById(long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Cliente> resultado = em.createQuery(
                            "SELECT c FROM Cliente c LEFT JOIN FETCH c.vendas WHERE c.id = :id", Cliente.class)
                    .setParameter("id", id).getResultList();
            return resultado.isEmpty() ? null : resultado.get(0);
        } finally {
            em.close();
        }
    }

    public void update(long id, String nome, String email, String telefone, String endereco) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Cliente cliente = buscar(em, id);
            cliente.atualizarDados(nome, email, telefone, endereco); // o commit grava a mudança
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Cliente cliente = buscar(em, id);
            // Usa o lado mappedBy da relação para saber se o cliente já comprou.
            if (!cliente.getVendas().isEmpty()) {
                throw new IllegalStateException("Não é possível remover este cliente, pois ele possui vendas.");
            }
            em.remove(cliente);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private Cliente buscar(EntityManager em, long id) {
        Cliente cliente = em.find(Cliente.class, id);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }
        return cliente;
    }
}
