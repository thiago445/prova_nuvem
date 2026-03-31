package com.nexus.store.service;

import com.azure.data.tables.TableClient;
import com.azure.data.tables.TableServiceClient;
import com.azure.data.tables.models.ListEntitiesOptions;
import com.azure.data.tables.models.TableEntity;
import com.azure.data.tables.models.TableEntityUpdateMode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Serviço genérico de acesso ao Azure Table Storage.
 * Tabelas: Produtos | Clientes | Pedidos
 *
 * Estratégia de chaves:
 *  - Produtos  → PartitionKey = marca (uppercase), RowKey = UUID
 *  - Clientes  → PartitionKey = "CLIENTE",          RowKey = UUID
 *  - Pedidos   → PartitionKey = clienteId,           RowKey = UUID timestamp
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TableStorageService {

    public static final String TABLE_PRODUTOS  = "Produtos";
    public static final String TABLE_CLIENTES  = "Clientes";
    public static final String TABLE_PEDIDOS   = "Pedidos";

    private final TableServiceClient tableServiceClient;

    // ─── Inicialização das tabelas ─────────────────────────────────────────────

    /**
     * Garante que as três tabelas existam no Azure.
     * Chamado na inicialização do Spring via @PostConstruct nos serviços específicos.
     */
    public void garantirTabelas() {
        for (String tabela : List.of(TABLE_PRODUTOS, TABLE_CLIENTES, TABLE_PEDIDOS)) {
            try {
                tableServiceClient.createTableIfNotExists(tabela);
                log.info("Tabela garantida: {}", tabela);
            } catch (Exception e) {
                log.warn("Tabela {} já existe ou erro ao criar: {}", tabela, e.getMessage());
            }
        }
    }

    private TableClient getTable(String nomeTabela) {
        return tableServiceClient.getTableClient(nomeTabela);
    }

    // ─── CRUD Genérico ─────────────────────────────────────────────────────────

    public void upsert(String tabela, TableEntity entity) {
        TableClient client = getTable(tabela);
        client.upsertEntity(entity);
        log.debug("Upsert em {}: PK={} RK={}", tabela,
                entity.getPartitionKey(), entity.getRowKey());
    }

    public void inserir(String tabela, TableEntity entity) {
        TableClient client = getTable(tabela);
        client.createEntity(entity);
        log.debug("Insert em {}: PK={} RK={}", tabela,
                entity.getPartitionKey(), entity.getRowKey());
    }

    public Optional<TableEntity> buscar(String tabela, String partitionKey, String rowKey) {
        try {
            TableEntity entity = getTable(tabela).getEntity(partitionKey, rowKey);
            return Optional.of(entity);
        } catch (Exception e) {
            log.debug("Entidade não encontrada em {}: PK={} RK={}", tabela, partitionKey, rowKey);
            return Optional.empty();
        }
    }

    public void deletar(String tabela, String partitionKey, String rowKey) {
        getTable(tabela).deleteEntity(partitionKey, rowKey);
        log.info("Deletado de {}: PK={} RK={}", tabela, partitionKey, rowKey);
    }

    /**
     * Lista todas as entidades de uma tabela (sem filtro).
     */
    public List<TableEntity> listarTodos(String tabela) {
        List<TableEntity> result = new ArrayList<>();
        getTable(tabela).listEntities().forEach(result::add);
        return result;
    }

    /**
     * Lista entidades com filtro OData.
     * Exemplo de filtro: "PartitionKey eq 'SAMSUNG'"
     */
    public List<TableEntity> listarComFiltro(String tabela, String filtroOData) {
        List<TableEntity> result = new ArrayList<>();
        ListEntitiesOptions options = new ListEntitiesOptions().setFilter(filtroOData);
        getTable(tabela).listEntities(options, null, null).forEach(result::add);
        return result;
    }

    /**
     * Lista todas as entidades de uma PartitionKey.
     */
    public List<TableEntity> listarPorPartition(String tabela, String partitionKey) {
        String filtro = String.format("PartitionKey eq '%s'", escapar(partitionKey));
        return listarComFiltro(tabela, filtro);
    }

    // Escapa aspas simples em valores OData
    private String escapar(String valor) {
        return valor == null ? "" : valor.replace("'", "''");
    }

    // ─── Helpers de leitura segura ─────────────────────────────────────────────

    public String getString(TableEntity e, String campo) {
        Object v = e.getProperty(campo);
        return v != null ? v.toString() : "";
    }

    public Double getDouble(TableEntity e, String campo) {
        Object v = e.getProperty(campo);
        if (v == null) return 0.0;
        if (v instanceof Double d) return d;
        try { return Double.parseDouble(v.toString()); } catch (Exception ex) { return 0.0; }
    }

    public Integer getInteger(TableEntity e, String campo) {
        Object v = e.getProperty(campo);
        if (v == null) return 0;
        if (v instanceof Integer i) return i;
        if (v instanceof Long l) return l.intValue();
        try { return Integer.parseInt(v.toString()); } catch (Exception ex) { return 0; }
    }

    public Boolean getBoolean(TableEntity e, String campo) {
        Object v = e.getProperty(campo);
        if (v == null) return false;
        if (v instanceof Boolean b) return b;
        return Boolean.parseBoolean(v.toString());
    }
}
