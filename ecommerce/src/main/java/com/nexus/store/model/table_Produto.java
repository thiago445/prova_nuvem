package com.nexus.store.model;

import com.azure.data.tables.models.TableEntity;
import com.nexus.store.service.TableStorageService;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Model de Produto mapeado para Azure Table Storage → tabela "Produtos".
 *
 * Estratégia de chaves:
 *   PartitionKey = marca (uppercase, ex: "SAMSUNG")
 *   RowKey       = UUID único gerado na criação
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class table_Produto {

    private String id;         // RowKey
    private String marca;      // PartitionKey
    private String modelo;
    private double preco;
    private int quantidade;
    private String descricao;
    private String imagemUrl;  // URL pública do Blob Storage
    private String categoria;
    private boolean ativo;

    // ─── Conversão → TableEntity ───────────────────────────────────────────────

    public TableEntity toTableEntity() {
        String pk = marca != null ? marca.toUpperCase() : "SEM_MARCA";
        String rk = id != null ? id : UUID.randomUUID().toString();
        this.id = rk;

        TableEntity entity = new TableEntity(pk, rk);
        entity.addProperty("Marca",      marca);
        entity.addProperty("Modelo",     modelo);
        entity.addProperty("Preco",      preco);
        entity.addProperty("Quantidade", quantidade);
        entity.addProperty("Descricao",  descricao);
        entity.addProperty("ImagemUrl",  imagemUrl);
        entity.addProperty("Categoria",  categoria);
        entity.addProperty("Ativo",      ativo);
        return entity;
    }

    // ─── Conversão ← TableEntity ───────────────────────────────────────────────

    public static table_Produto fromTableEntity(TableEntity e, TableStorageService svc) {
        return table_Produto.builder()
                .id(e.getRowKey())
                .marca(svc.getString(e, "Marca"))
                .modelo(svc.getString(e, "Modelo"))
                .preco(svc.getDouble(e, "Preco"))
                .quantidade(svc.getInteger(e, "Quantidade"))
                .descricao(svc.getString(e, "Descricao"))
                .imagemUrl(svc.getString(e, "ImagemUrl"))
                .categoria(svc.getString(e, "Categoria"))
                .ativo(svc.getBoolean(e, "Ativo"))
                .build();
    }
}
