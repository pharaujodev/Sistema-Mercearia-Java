package bd;

import jakarta.persistence.EntityManager;
import model.Categoria;
import java.util.List;

public class CategoriaDAO {

    public void create(Categoria categoria) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(categoria);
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

    public List<Categoria> readAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Categoria c ORDER BY c.id", Categoria.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Categoria readById(long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Categoria.class, id);
        } finally {
            em.close();
        }
    }

    public void update(long id, String novoNome) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Categoria categoria = buscar(em, id);
            categoria.setNome(novoNome); // objeto gerenciado: o commit grava a mudança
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
            Categoria categoria = buscar(em, id);
            long produtos = em.createQuery(
                            "SELECT COUNT(p) FROM Produto p JOIN p.categorias c WHERE c.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            if (produtos > 0) {
                throw new IllegalStateException("Categoria vinculada a produtos. Remova os vínculos primeiro.");
            }
            em.remove(categoria);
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

    private Categoria buscar(EntityManager em, long id) {
        Categoria categoria = em.find(Categoria.class, id);
        if (categoria == null) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }
        return categoria;
    }
}
