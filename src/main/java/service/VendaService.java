package service;

import bd.JPAUtil;
import bd.VendaDAO;
import jakarta.persistence.EntityManager;
import model.Cliente;
import model.ItemVenda;
import model.Pagamento;
import model.Produto;
import model.Venda;

import java.util.ArrayList;
import java.util.List;

// Venda, itens e baixa de estoque acontecem numa única transação.
public class VendaService {
    private final VendaDAO vendaDAO = new VendaDAO();

    public Venda realizarVenda(long clienteId, List<ItemVenda> carrinho, Pagamento pagamento) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Cliente cliente = em.find(Cliente.class, clienteId);
            if (cliente == null) {
                throw new IllegalArgumentException("Cliente não encontrado.");
            }

            // O carrinho foi montado fora da transação. Aqui buscamos os produtos
            // gerenciados por este EntityManager para baixar o estoque.
            List<ItemVenda> itens = new ArrayList<>();
            for (ItemVenda item : carrinho) {
                Produto produto = em.find(Produto.class, item.getProduto().getId());
                if (produto == null) {
                    throw new IllegalArgumentException("Produto não encontrado.");
                }
                itens.add(new ItemVenda(produto, item.getQuantidade()));
                produto.removerEstoque(item.getQuantidade());
            }

            Venda venda = new Venda(cliente, itens, pagamento.getTipo());
            pagamento.processarPagamento(venda.calcularValorTotal());
            vendaDAO.create(em, venda);

            em.getTransaction().commit(); // grava venda, itens e estoque de uma vez
            return venda;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // nada é gravado
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
