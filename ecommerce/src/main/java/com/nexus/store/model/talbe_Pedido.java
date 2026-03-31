package com.nexus.store.model;

import com.azure.data.tables.models.TableEntity;
import com.nexus.store.service.TableStorageService;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Model de Pedido mapeado para Azure Table Storage → tabela "Pedidos".
 *
 * Estratégia de chaves:
 *   PartitionKey = clienteId   (agrupa pedidos por cliente)
 *   RowKey       = UUID único gerado no pedido
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class talbe_Pedido {

    public enum Status { PENDENTE, CONFIRMADO, ENVIADO, ENTREGUE, CANCELADO }
    public enum MetodoPagamento { PIX, CARTAO_CREDITO, CARTAO_DEBITO, BOLETO }
    public enum MetodoEntrega { SEDEX, PAC, RETIRADA_LOJA, EXPRESSA }

    private String id;           // RowKey
    private String clienteId;    // PartitionKey
    private String clienteNome;
    private String produtoId;
    private String produtoNome;
    private String produtoMarca;
    private int quantidade;
    private double precoUnitario;
    private double valorTotal;
    private String metodoPagamento;
    private String metodoEntrega;
    private String enderecoEntrega;
    private String status;
    private String dataPedido;
    private String observacoes;

    // ─── Conversão → TableEntity ───────────────────────────────────────────────

    public TableEntity toTableEntity() {
        String rk = id != null ? id : UUID.randomUUID().toString();
        this.id = rk;

        if (dataPedido == null) {
            dataPedido = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        if (status == null) {
            status = Status.PENDENTE.name();
        }

        TableEntity entity = new TableEntity(clienteId, rk);
        entity.addProperty("ClienteNome",    clienteNome);
        entity.addProperty("ProdutoId",      produtoId);
        entity.addProperty("ProdutoNome",    produtoNome);
        entity.addProperty("ProdutoMarca",   produtoMarca);
        entity.addProperty("Quantidade",     quantidade);
        entity.addProperty("PrecoUnitario",  precoUnitario);
        entity.addProperty("ValorTotal",     valorTotal);
        entity.addProperty("MetodoPagamento",metodoPagamento);
        entity.addProperty("MetodoEntrega",  metodoEntrega);
        entity.addProperty("EnderecoEntrega",enderecoEntrega);
        entity.addProperty("Status",         status);
        entity.addProperty("DataPedido",     dataPedido);
        entity.addProperty("Observacoes",    observacoes);
        return entity;
    }

    // ─── Conversão ← TableEntity ───────────────────────────────────────────────

    public static talbe_Pedido fromTableEntity(TableEntity e, TableStorageService svc) {
        return talbe_Pedido.builder()
                .id(e.getRowKey())
                .clienteId(e.getPartitionKey())
                .clienteNome(svc.getString(e, "ClienteNome"))
                .produtoId(svc.getString(e, "ProdutoId"))
                .produtoNome(svc.getString(e, "ProdutoNome"))
                .produtoMarca(svc.getString(e, "ProdutoMarca"))
                .quantidade(svc.getInteger(e, "Quantidade"))
                .precoUnitario(svc.getDouble(e, "PrecoUnitario"))
                .valorTotal(svc.getDouble(e, "ValorTotal"))
                .metodoPagamento(svc.getString(e, "MetodoPagamento"))
                .metodoEntrega(svc.getString(e, "MetodoEntrega"))
                .enderecoEntrega(svc.getString(e, "EnderecoEntrega"))
                .status(svc.getString(e, "Status"))
                .dataPedido(svc.getString(e, "DataPedido"))
                .observacoes(svc.getString(e, "Observacoes"))
                .build();
    }
}
