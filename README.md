# Mercatto — JPA/Hibernate

Sistema de controle de produtos, estoque, clientes, categorias e vendas em Java, com menu de console e persistência no MySQL usando JPA/Hibernate (sem Spring).

## Como executar

1. Tenha JDK 17 ou superior, Maven e MySQL instalados. Abra a pasta que contém o `pom.xml` na IDE como projeto Maven.
2. Execute `sql/mercearia.sql` no MySQL (ou apenas `CREATE DATABASE mercearia;`: o Hibernate cria as tabelas sozinho com `hibernate.hbm2ddl.auto=update`).
3. Em `src/main/resources/META-INF/persistence.xml`, ajuste a URL, o usuário e a senha do MySQL. A senha publicada é apenas `SUA_SENHA`; não envie sua credencial real ao GitHub.
4. No terminal da raiz do projeto:

```bash
mvn clean compile
mvn exec:java
```

Também é possível executar `Main.java` diretamente na IDE. Para ver o SQL gerado pelo Hibernate durante a apresentação, mude `hibernate.show_sql` para `true` no `persistence.xml`.

## Estrutura

- `model`: entidades, regras de domínio, interface de pagamento, enum e objeto de valor.
- `bd/JPAUtil.java`: cria o `EntityManagerFactory` e fornece `EntityManager`.
- `bd/ProdutoDAO.java`, `ClienteDAO.java`, `CategoriaDAO.java`, `VendaDAO.java`: persistência com JPA, sem SQL escrito à mão.
- `service/VendaService.java`: finaliza a venda em uma transação única.
- `Main.java`: menus e interação com o usuário.
- `src/main/resources/META-INF/persistence.xml`: unidade de persistência `mercearia_pu`.

Dependências: Hibernate ORM 6.4.4.Final e MySQL Connector/J 8.3.0.

## Requisitos da segunda avaliação

| Requisito | Implementação |
| --- | --- |
| OneToMany / ManyToOne bidirecional | `Cliente.vendas` (`mappedBy = "cliente"`) e `Venda.cliente` |
| Outro relacionamento bidirecional | `Venda.itens` (`mappedBy = "venda"`) e `ItemVenda.venda` |
| ManyToMany e JoinTable | `Produto.categorias`, tabela intermediária `produto_categoria` |
| Entidade associativa com atributos | `ItemVenda` une `Venda` e `Produto` e guarda quantidade, preço unitário vendido e subtotal |
| Embedded / Embeddable | `Cliente.contato` e `Contato`, com email e telefone na própria tabela `cliente` |
| Enumerated(EnumType.STRING) | `Venda.formaPagamento`, enum `FormaPagamento` |
| CascadeType.PERSIST | `Venda.itens`: persistir a venda persiste os itens |
| Herança persistente (extra) | `Produto` usa SINGLE_TABLE; subclasses usam `@DiscriminatorValue` |

Não há classe para a tabela `produto_categoria`. A tabela `item_venda` tem entidade própria porque guarda dados da transação. Não há `ContatoDAO`, `PagamentoDAO` ou `ItemVendaDAO`: o contato pertence ao cliente, o pagamento é comportamento (só a forma é gravada na venda) e os itens são salvos em cascata.

## Funcionalidades

- Produtos: cadastrar por unidade ou por peso, listar, buscar, atualizar, adicionar estoque, remover quando não vendido e associar categorias.
- Clientes: cadastrar, listar, buscar (com a quantidade de vendas), atualizar e remover quando não possui vendas.
- Categorias: cadastrar, listar, buscar, atualizar e remover quando não estão vinculadas a produtos.
- Vendas: realizar, listar e buscar. Não há exclusão, para preservar o histórico.

O pagamento por PIX, cartão ou dinheiro é simulado. Valores e quantidades usam `BigDecimal`. A baixa de estoque e o salvamento da venda e dos itens usam o mesmo `EntityManager` e a mesma transação; em caso de erro ocorre rollback e nada é gravado. O preço unitário de cada item é guardado no momento da venda, então mudar o preço do produto depois não altera vendas antigas.

## Roteiro de teste

1. Cadastre duas categorias (ex.: Laticínios e Refrigerados). Cadastre um produto por unidade e um por peso, associando o produto por peso às duas categorias.
2. Cadastre um cliente e realize uma venda com os dois produtos. Confira o total e a redução do estoque.
3. Liste as vendas e busque o cliente: ele deve mostrar uma venda realizada. Feche e abra o programa; os dados continuam no banco.
4. Tente vender mais do que o estoque ou pagar em dinheiro com valor menor que o total: nenhuma venda é gravada e o estoque não muda. Tente remover um produto ou cliente usado na venda: o sistema impede.
5. Altere o preço do produto vendido e busque a venda anterior: o preço unitário e o subtotal continuam iguais.

```sql
SELECT * FROM cliente;
SELECT * FROM produto;
SELECT * FROM categoria;
SELECT * FROM produto_categoria;
SELECT * FROM venda;
SELECT * FROM item_venda;
```
