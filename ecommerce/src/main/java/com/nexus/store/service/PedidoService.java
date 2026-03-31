package com.nexus.store.service;

import com.nexus.store.model.talbe_Pedido;
import com.nexus.store.model.table_Produto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PedidoService {

    private final TableStorageService tableService;
    private final ProdutoService produtoService;

    public List<talbe_Pedido> listarPorCliente(String clienteId) {
        return tableService.listarPorPartition(TableStorageService.TABLE_PEDIDOS, clienteId)
                .stream()
                .map(e -> talbe_Pedido.fromTableEntity(e, tableService))
                .sorted((a, b) -> b.getDataPedido().compareTo(a.getDataPedido()))
                .collect(Collectors.toList());
    }

    public List<talbe_Pedido> listarTodos() {
        return tableService.listarTodos(TableStorageService.TABLE_PEDIDOS)
                .stream()
                .map(e -> talbe_Pedido.fromTableEntity(e, tableService))
                .sorted((a, b) -> b.getDataPedido().compareTo(a.getDataPedido()))
                .collect(Collectors.toList());
    }

    public Optional<talbe_Pedido> buscarPorId(String clienteId, String pedidoId) {
        return tableService.buscar(TableStorageService.TABLE_PEDIDOS, clienteId, pedidoId)
                .map(e -> talbe_Pedido.fromTableEntity(e, tableService));
    }

    /**
     * Processa um pedido completo:
     * 1. Valida estoque
     * 2. Calcula valor total
     * 3. Reduz estoque
     * 4. Salva pedido na tabela
     *
     * @return Pedido salvo ou empty se estoque insuficiente
     */
    public Optional<talbe_Pedido> processarPedido(talbe_Pedido pedido) {
        // Busca produto
        Optional<table_Produto> produtoOpt = produtoService.buscarPorId(pedido.getProdutoId());
        if (produtoOpt.isEmpty()) {
            log.warn("Produto não encontrado: {}", pedido.getProdutoId());
            return Optional.empty();
        }

        table_Produto produto = produtoOpt.get();

        // Valida estoque
        if (produto.getQuantidade() < pedido.getQuantidade()) {
            log.warn("Estoque insuficiente: disponível={}, solicitado={}",
                    produto.getQuantidade(), pedido.getQuantidade());
            return Optional.empty();
        }

        // Calcula valor total
        double total = produto.getPreco() * pedido.getQuantidade();
        // Acréscimo por método de entrega
        total += calcularFrete(pedido.getMetodoEntrega());

        pedido.setPrecoUnitario(produto.getPreco());
        pedido.setValorTotal(total);
        pedido.setProdutoNome(produto.getModelo());
        pedido.setProdutoMarca(produto.getMarca());
        pedido.setStatus(talbe_Pedido.Status.CONFIRMADO.name());

        // Reduz estoque
        boolean reduzido = produtoService.reduzirEstoque(
                produto.getMarca(), produto.getId(), pedido.getQuantidade());
        if (!reduzido) {
            log.error("Falha ao reduzir estoque do produto {}", produto.getId());
            return Optional.empty();
        }

        // Salva pedido
        tableService.upsert(TableStorageService.TABLE_PEDIDOS, pedido.toTableEntity());
        log.info("Pedido confirmado: {} | Total: R$ {}", pedido.getId(), pedido.getValorTotal());
        return Optional.of(pedido);
    }

    public void atualizarStatus(String clienteId, String pedidoId, String novoStatus) {
        buscarPorId(clienteId, pedidoId).ifPresent(p -> {
            p.setStatus(novoStatus);
            tableService.upsert(TableStorageService.TABLE_PEDIDOS, p.toTableEntity());
        });
    }

    private double calcularFrete(String metodoEntrega) {
        if (metodoEntrega == null) return 0;
        return switch (metodoEntrega) {
            case "SEDEX"       -> 35.90;
            case "PAC"         -> 18.90;
            case "EXPRESSA"    -> 59.90;
            case "RETIRADA_LOJA" -> 0.0;
            default            -> 0.0;
        };
    }
}
