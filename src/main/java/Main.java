import bd.CategoriaDAO;
import bd.ClienteDAO;
import bd.JPAUtil;
import bd.ProdutoDAO;
import bd.VendaDAO;
import jakarta.persistence.PersistenceException;
import model.Categoria;
import model.Cliente;
import model.ItemVenda;
import model.Pagamento;
import model.PagamentoPorCartao;
import model.PagamentoPorDinheiro;
import model.PagamentoPorPix;
import model.Produto;
import model.ProdutoPorPeso;
import model.ProdutoPorUnidade;
import model.Venda;
import service.VendaService;

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    // Usa a codificação do terminal para ler acentos corretamente (ex.: "Macarrão").
    private static final Scanner scanner = new Scanner(System.in,
            System.console() != null ? System.console().charset() : Charset.defaultCharset());

    private static final ProdutoDAO produtoDAO = new ProdutoDAO();
    private static final ClienteDAO clienteDAO = new ClienteDAO();
    private static final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private static final VendaDAO vendaDAO = new VendaDAO();
    private static final VendaService vendaService = new VendaService();

    public static void main(String[] args) {
        try {
            JPAUtil.getEntityManager().close(); // testa a conexão antes de abrir o menu
        } catch (ExceptionInInitializerError | PersistenceException e) {
            System.out.println("Não foi possível iniciar o Hibernate. Confira o MySQL e o persistence.xml: "
                    + e.getMessage());
            return;
        }

        int opcao = -1;
        while (opcao != 0) {
            System.out.print("""

                    ============================
                          SISTEMA MERCATTO
                    ============================
                    1 - Produtos
                    2 - Clientes
                    3 - Vendas
                    4 - Categorias
                    0 - Sair
                    """);
            opcao = lerInt("Escolha uma opção: ");
            switch (opcao) {
                case 1 -> menuProdutos();
                case 2 -> menuClientes();
                case 3 -> menuVendas();
                case 4 -> menuCategorias();
                case 0 -> System.out.println("Sistema encerrado.");
                default -> System.out.println("Opção inválida.");
            }
        }
        JPAUtil.fechar();
    }

    // ===================== MENUS =====================

    private static void menuProdutos() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.print("""

                    --- MENU DE PRODUTOS ---
                    1 - Cadastrar produto
                    2 - Listar produtos
                    3 - Buscar produto por ID
                    4 - Adicionar estoque
                    5 - Atualizar produto
                    6 - Remover produto
                    0 - Voltar
                    """);
            opcao = lerInt("Escolha uma opção: ");
            try {
                switch (opcao) {
                    case 1 -> cadastrarProduto();
                    case 2 -> listarProdutos();
                    case 3 -> exibirProduto(obterProduto(lerInt("ID do produto: ")));
                    case 4 -> adicionarEstoque();
                    case 5 -> atualizarProduto();
                    case 6 -> removerProduto();
                    case 0 -> { }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException | PersistenceException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private static void menuClientes() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.print("""

                    --- MENU DE CLIENTES ---
                    1 - Cadastrar cliente
                    2 - Listar clientes
                    3 - Buscar cliente por ID
                    4 - Atualizar cliente
                    5 - Remover cliente
                    0 - Voltar
                    """);
            opcao = lerInt("Escolha uma opção: ");
            try {
                switch (opcao) {
                    case 1 -> cadastrarCliente();
                    case 2 -> listarClientes();
                    case 3 -> buscarCliente();
                    case 4 -> atualizarCliente();
                    case 5 -> removerCliente();
                    case 0 -> { }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException | PersistenceException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private static void menuVendas() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.print("""

                    --- MENU DE VENDAS ---
                    1 - Realizar venda
                    2 - Listar vendas
                    3 - Buscar venda por ID
                    0 - Voltar
                    """);
            opcao = lerInt("Escolha uma opção: ");
            try {
                switch (opcao) {
                    case 1 -> realizarVenda();
                    case 2 -> listarVendas();
                    case 3 -> buscarVenda();
                    case 0 -> { }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException | PersistenceException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private static void menuCategorias() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.print("""

                    --- MENU DE CATEGORIAS ---
                    1 - Cadastrar categoria
                    2 - Listar categorias
                    3 - Buscar categoria por ID
                    4 - Atualizar categoria
                    5 - Remover categoria
                    0 - Voltar
                    """);
            opcao = lerInt("Escolha uma opção: ");
            try {
                switch (opcao) {
                    case 1 -> cadastrarCategoria();
                    case 2 -> listarCategorias();
                    case 3 -> System.out.println(obterCategoria(lerInt("ID da categoria: ")));
                    case 4 -> atualizarCategoria();
                    case 5 -> removerCategoria();
                    case 0 -> { }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException | PersistenceException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    // ===================== PRODUTOS =====================

    private static void cadastrarProduto() {
        System.out.println("\nTipo do produto:\n1 - Produto por unidade\n2 - Produto por peso");
        int tipo = lerInt("Escolha o tipo: ");
        if (tipo != 1 && tipo != 2) {
            throw new IllegalArgumentException("Tipo de produto inválido.");
        }

        String nome = lerTexto("Nome: ");
        Produto produto;
        if (tipo == 1) {
            BigDecimal preco = lerDecimal("Preço por unidade: R$ ");
            BigDecimal estoque = lerDecimal("Estoque inicial (unidades): ");
            produto = new ProdutoPorUnidade(nome, preco, estoque);
        } else {
            BigDecimal preco = lerDecimal("Preço por kg: R$ ");
            BigDecimal estoque = lerDecimal("Estoque inicial (kg): ");
            produto = new ProdutoPorPeso(nome, preco, estoque);
        }

        produtoDAO.create(produto, escolherCategorias());
        System.out.println("Produto cadastrado com sucesso. ID: " + produto.getId());
    }

    private static void listarProdutos() {
        List<Produto> produtos = produtoDAO.readAll();
        System.out.println("\n--- PRODUTOS ---");
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
        }
        for (Produto produto : produtos) {
            exibirProduto(produto);
        }
    }

    private static void adicionarEstoque() {
        listarProdutos();
        Produto produto = obterProduto(lerInt("ID do produto: "));
        BigDecimal quantidade = lerDecimal("Quantidade a adicionar (" + produto.getUnidadeMedida() + "): ");
        produtoDAO.adicionarEstoque(produto.getId(), quantidade);
        System.out.println("Estoque atualizado com sucesso.");
    }

    private static void atualizarProduto() {
        listarProdutos();
        Produto produto = obterProduto(lerInt("ID do produto que deseja atualizar: "));
        System.out.println("\nDados atuais:");
        exibirProduto(produto);

        String nome = lerTexto("Novo nome: ");
        BigDecimal preco = lerDecimal("Novo preço: R$ ");
        BigDecimal estoque = lerDecimal("Novo estoque (" + produto.getUnidadeMedida() + "): ");
        List<Long> categorias = null; // nulo = mantém as categorias atuais
        if (lerTexto("Alterar categorias? (S/N): ").equalsIgnoreCase("S")) {
            categorias = escolherCategorias();
        }

        produtoDAO.update(produto.getId(), nome, preco, estoque, categorias);
        System.out.println("Produto atualizado com sucesso.");
    }

    private static void removerProduto() {
        listarProdutos();
        produtoDAO.delete(lerInt("ID do produto que deseja remover: "));
        System.out.println("Produto removido com sucesso.");
    }

    private static List<Long> escolherCategorias() {
        List<Long> ids = new ArrayList<>();
        if (categoriaDAO.readAll().isEmpty()) {
            System.out.println("Nenhuma categoria cadastrada. Produto ficará sem categoria.");
            return ids;
        }
        listarCategorias();
        int id = lerInt("ID da categoria (0 para finalizar): ");
        while (id != 0) {
            ids.add((long) id);
            id = lerInt("ID da categoria (0 para finalizar): ");
        }
        return ids;
    }

    private static Produto obterProduto(long id) {
        Produto produto = produtoDAO.readById(id);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        return produto;
    }

    private static void exibirProduto(Produto produto) {
        System.out.printf("ID: %d | %s | Preço: R$ %.2f/%s | Estoque: %.2f %s%n",
                produto.getId(), produto.getNome(), produto.getPreco(), produto.getUnidadeMedida(),
                produto.getQuantidadeEstoque(), produto.getUnidadeMedida());

        String categorias = "";
        for (Categoria categoria : produto.getCategorias()) {
            categorias += categorias.isEmpty() ? categoria.getNome() : ", " + categoria.getNome();
        }
        System.out.println("  Categorias: " + (categorias.isEmpty() ? "Nenhuma" : categorias));
    }

    // ===================== CLIENTES =====================

    private static void cadastrarCliente() {
        String nome = lerTexto("Nome: ");
        String email = lerTexto("Email: ");
        String telefone = lerTexto("Telefone: ");
        String endereco = lerTexto("Endereço: ");

        Cliente cliente = new Cliente(nome, email, telefone, endereco);
        clienteDAO.create(cliente);
        System.out.println("Cliente cadastrado com sucesso. ID: " + cliente.getId());
    }

    private static void listarClientes() {
        List<Cliente> clientes = clienteDAO.readAll();
        System.out.println("\n--- CLIENTES ---");
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
        }
        for (Cliente cliente : clientes) {
            exibirCliente(cliente);
        }
    }

    private static void buscarCliente() {
        Cliente cliente = obterCliente(lerInt("ID do cliente: "));
        exibirCliente(cliente);
        System.out.println("Vendas realizadas: " + cliente.getVendas().size());
    }

    private static void atualizarCliente() {
        listarClientes();
        Cliente cliente = obterCliente(lerInt("ID do cliente que deseja atualizar: "));
        System.out.println("\nDados atuais:");
        exibirCliente(cliente);

        String nome = lerTexto("Novo nome: ");
        String email = lerTexto("Novo email: ");
        String telefone = lerTexto("Novo telefone: ");
        String endereco = lerTexto("Novo endereço: ");

        clienteDAO.update(cliente.getId(), nome, email, telefone, endereco);
        System.out.println("Cliente atualizado com sucesso.");
    }

    private static void removerCliente() {
        listarClientes();
        clienteDAO.delete(lerInt("ID do cliente que deseja remover: "));
        System.out.println("Cliente removido com sucesso.");
    }

    private static Cliente obterCliente(long id) {
        Cliente cliente = clienteDAO.readById(id);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }
        return cliente;
    }

    private static void exibirCliente(Cliente cliente) {
        System.out.println("ID: " + cliente.getId()
                + " | Nome: " + cliente.getNome()
                + " | Email: " + cliente.getEmail()
                + " | Telefone: " + cliente.getTelefone()
                + " | Endereço: " + cliente.getEndereco());
    }

    // ===================== CATEGORIAS =====================

    private static void cadastrarCategoria() {
        Categoria categoria = new Categoria(lerTexto("Nome: "));
        categoriaDAO.create(categoria);
        System.out.println("Categoria cadastrada. ID: " + categoria.getId());
    }

    private static void listarCategorias() {
        List<Categoria> categorias = categoriaDAO.readAll();
        if (categorias.isEmpty()) {
            System.out.println("Nenhuma categoria cadastrada.");
        }
        for (Categoria categoria : categorias) {
            System.out.println(categoria);
        }
    }

    private static void atualizarCategoria() {
        listarCategorias();
        int id = lerInt("ID da categoria: ");
        categoriaDAO.update(id, lerTexto("Novo nome: "));
        System.out.println("Categoria atualizada.");
    }

    private static void removerCategoria() {
        listarCategorias();
        categoriaDAO.delete(lerInt("ID da categoria: "));
        System.out.println("Categoria removida.");
    }

    private static Categoria obterCategoria(long id) {
        Categoria categoria = categoriaDAO.readById(id);
        if (categoria == null) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }
        return categoria;
    }

    // ===================== VENDAS =====================

    private static void realizarVenda() {
        if (clienteDAO.readAll().isEmpty()) {
            throw new IllegalStateException("Cadastre pelo menos um cliente antes de realizar uma venda.");
        }
        if (produtoDAO.readAll().isEmpty()) {
            throw new IllegalStateException("Cadastre pelo menos um produto antes de realizar uma venda.");
        }

        listarClientes();
        Cliente cliente = obterCliente(lerInt("ID do cliente: "));

        List<ItemVenda> carrinho = new ArrayList<>();
        boolean finalizar = false;
        while (!finalizar) {
            listarProdutos();
            int produtoId = lerInt("ID do produto (0 para finalizar): ");

            if (produtoId == 0) {
                finalizar = !carrinho.isEmpty();
                if (!finalizar) {
                    System.out.println("Adicione pelo menos um produto antes de finalizar.");
                }
            } else if (produtoJaFoiAdicionado(carrinho, produtoId)) {
                System.out.println("Esse produto já foi adicionado ao carrinho.");
            } else {
                Produto produto = obterProduto(produtoId);
                BigDecimal quantidade = lerDecimal(
                        "Quantidade de " + produto.getNome() + " (" + produto.getUnidadeMedida() + "): ");
                carrinho.add(new ItemVenda(produto, quantidade)); // já confere o estoque
                System.out.println("Produto adicionado ao carrinho.");
            }
        }

        Pagamento pagamento = escolherFormaPagamento(calcularTotal(carrinho));
        Venda venda = vendaService.realizarVenda(cliente.getId(), carrinho, pagamento);
        System.out.println("\nVenda realizada com sucesso!");
        exibirVenda(venda);
    }

    private static boolean produtoJaFoiAdicionado(List<ItemVenda> carrinho, long produtoId) {
        for (ItemVenda item : carrinho) {
            if (item.getProduto().getId() == produtoId) {
                return true;
            }
        }
        return false;
    }

    private static BigDecimal calcularTotal(List<ItemVenda> carrinho) {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemVenda item : carrinho) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    // Polimorfismo: cada opção cria uma implementação diferente de Pagamento.
    private static Pagamento escolherFormaPagamento(BigDecimal total) {
        System.out.printf("%nTotal da compra: R$ %.2f%n", total);
        System.out.println("1 - PIX\n2 - Cartão\n3 - Dinheiro");
        return switch (lerInt("Escolha a forma de pagamento: ")) {
            case 1 -> new PagamentoPorPix();
            case 2 -> new PagamentoPorCartao();
            case 3 -> new PagamentoPorDinheiro(lerDecimal("Valor recebido: R$ "));
            default -> throw new IllegalArgumentException("Forma de pagamento inválida.");
        };
    }

    private static void listarVendas() {
        List<Venda> vendas = vendaDAO.readAll();
        System.out.println("\n--- VENDAS ---");
        if (vendas.isEmpty()) {
            System.out.println("Nenhuma venda registrada.");
        }
        for (Venda venda : vendas) {
            exibirVenda(venda);
        }
    }

    private static void buscarVenda() {
        Venda venda = vendaDAO.readById(lerInt("ID da venda: "));
        if (venda == null) {
            throw new IllegalArgumentException("Venda não encontrada.");
        }
        exibirVenda(venda);
    }

    private static void exibirVenda(Venda venda) {
        System.out.println("---------------------------------");
        System.out.println("Venda #" + venda.getId());
        System.out.println("Cliente: " + venda.getCliente().getNome());
        for (ItemVenda item : venda.getItens()) {
            String unidade = item.getProduto().getUnidadeMedida();
            System.out.printf("- %s | %.2f %s x R$ %.2f | Subtotal: R$ %.2f%n",
                    item.getProduto().getNome(), item.getQuantidade(), unidade,
                    item.getPrecoUnitarioVendido(), item.getSubtotal());
        }
        System.out.printf("Total: R$ %.2f%n", venda.calcularValorTotal());
        System.out.println("Pagamento: " + venda.getFormaPagamento());
        System.out.println("---------------------------------");
    }

    // ===================== LEITURA DO TECLADO =====================

    private static int lerInt(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static BigDecimal lerDecimal(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                return new BigDecimal(scanner.nextLine().trim().replace(',', '.')); // aceita 12,50 ou 12.50
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }
}
