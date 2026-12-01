package bd;

import jakarta.persistence.EntityManager;
import model.Venda;
import java.util.List;

public class VendaDAO {

    // A transação é aberta pelo VendaService. A cascata (PERSIST) salva os itens.
    public void create(EntityManager em, Venda venda) {
        em.persist(venda);
    }

    public List<Venda> readAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT v FROM Venda v JOIN FETCH v.cliente "
                    + "LEFT JOIN FETCH v.itens i LEFT JOIN FETCH i.produto ORDER BY v.id", Venda.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Venda readById(long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Venda> resultado = em.createQuery("SELECT v FROM Venda v JOIN FETCH v.cliente "
                            + "LEFT JOIN FETCH v.itens i LEFT JOIN FETCH i.produto WHERE v.id = :id", Venda.class)
                    .setParameter("id", id).getResultList();
            return resultado.isEmpty() ? null : resultado.get(0);
        } finally {
            em.close();
        }
    }
}
