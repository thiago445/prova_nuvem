package com.nexus.store.model;

import com.azure.data.tables.models.TableEntity;
import com.nexus.store.service.TableStorageService;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Model de Cliente mapeado para Azure Table Storage → tabela "Clientes".
 *
 * Estratégia de chaves:
 *   PartitionKey = "CLIENTE" (fixo — facilita listar todos)
 *   RowKey       = UUID único gerado no cadastro
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class table_Cliente {

    public static final String PARTITION_KEY = "CLIENTE";

    private String id;      // RowKey
    private String nome;
    private String email;
    private String cpf;
    private String telefone;
    private String endereco;
    private String cidade;
    private String estado;
    private String cep;
    private String senha;   // Armazenado como hash SHA-256 em produção real
    private boolean ativo;

    // ─── Conversão → TableEntity ───────────────────────────────────────────────

    public TableEntity toTableEntity() {
        String rk = id != null ? id : UUID.randomUUID().toString();
        this.id = rk;

        TableEntity entity = new TableEntity(PARTITION_KEY, rk);
        entity.addProperty("Nome",     nome);
        entity.addProperty("Email",    email);
        entity.addProperty("Cpf",      cpf);
        entity.addProperty("Telefone", telefone);
        entity.addProperty("Endereco", endereco);
        entity.addProperty("Cidade",   cidade);
        entity.addProperty("Estado",   estado);
        entity.addProperty("Cep",      cep);
        entity.addProperty("Senha",    senha);
        entity.addProperty("Ativo",    ativo);
        return entity;
    }

    // ─── Conversão ← TableEntity ───────────────────────────────────────────────

    public static table_Cliente fromTableEntity(TableEntity e, TableStorageService svc) {
        return table_Cliente.builder()
                .id(e.getRowKey())
                .nome(svc.getString(e, "Nome"))
                .email(svc.getString(e, "Email"))
                .cpf(svc.getString(e, "Cpf"))
                .telefone(svc.getString(e, "Telefone"))
                .endereco(svc.getString(e, "Endereco"))
                .cidade(svc.getString(e, "Cidade"))
                .estado(svc.getString(e, "Estado"))
                .cep(svc.getString(e, "Cep"))
                .senha(svc.getString(e, "Senha"))
                .ativo(svc.getBoolean(e, "Ativo"))
                .build();
    }
}
