package bd;

import jakarta.persistence.EntityManager;
import model.Categoria;
import model.Produto;
import java.math.BigDecimal;
import java.util.List;

public class ProdutoDAO {

    public void create(Produto produto, List<Long> categoriaIds) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            associarCategorias(em, produto, categoriaIds);
            em.persist(produto); // grava o produto e as linhas de produto_categoria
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

    // JOIN FETCH carrega as categorias junto, para exibi-las depois que o EntityManager fechar.
    public List<Produto> readAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Produto p LEFT JOIN FETCH p.categorias ORDER BY p.id",
                    Produto.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Produto readById(long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Produto> resultado = em.createQuery(
                            "SELECT p FROM Produto p LEFT JOIN FETCH p.categorias WHERE p.id = :id", Produto.class)
                    .setParameter("id", id).getResultList();
            return resultado.isEmpty() ? null : resultado.get(0);
        } finally {
            em.close();
        }
    }

    // categoriaIds nulo = mantém as categorias atuais.
    public void update(long id, String nome, BigDecimal preco, BigDecimal estoque, List<Long> categoriaIds) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Produto produto = buscar(em, id);
            produto.atualizarDados(nome, preco, estoque);
            if (categoriaIds != null) {
                produto.limparCategorias();
                associarCategorias(em, produto, categoriaIds);
            }
            em.getTransaction().commit(); // objeto gerenciado: o commit grava as mudanças
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void adicionarEstoque(long id, BigDecimal quantidade) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            buscar(em, id).adicionarEstoque(quantidade);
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
            Produto produto = buscar(em, id);
            long itens = em.createQuery("SELECT COUNT(i) FROM ItemVenda i WHERE i.produto.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            if (itens > 0) {
                throw new IllegalStateException("Não é possível remover este produto, pois ele já foi vendido.");
            }
            em.remove(produto);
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

    private Produto buscar(EntityManager em, long id) {
        Produto produto = em.find(Produto.class, id);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        return produto;
    }

    private void associarCategorias(EntityManager em, Produto produto, List<Long> categoriaIds) {
        for (Long categoriaId : categoriaIds) {
            Categoria categoria = em.find(Categoria.class, categoriaId);
            if (categoria == null) {
                throw new IllegalArgumentException("Categoria não encontrada: " + categoriaId);
            }
            produto.adicionarCategoria(categoria);
        }
    }
}
