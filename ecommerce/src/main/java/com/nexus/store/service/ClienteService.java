package com.nexus.store.service;

import com.nexus.store.model.table_Cliente;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteService {

    private final TableStorageService tableService;

    public List<table_Cliente> listarTodos() {
        return tableService.listarPorPartition(TableStorageService.TABLE_CLIENTES, table_Cliente.PARTITION_KEY)
                .stream()
                .map(e -> table_Cliente.fromTableEntity(e, tableService))
                .filter(table_Cliente::isAtivo)
                .collect(Collectors.toList());
    }

    public Optional<table_Cliente> buscarPorId(String id) {
        return tableService.buscar(TableStorageService.TABLE_CLIENTES, table_Cliente.PARTITION_KEY, id)
                .map(e -> table_Cliente.fromTableEntity(e, tableService));
    }

    public Optional<table_Cliente> buscarPorEmail(String email) {
        return listarTodos().stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public Optional<table_Cliente> autenticar(String email, String senha) {
        return buscarPorEmail(email)
                .filter(c -> c.getSenha().equals(hashSenha(senha)));
    }

    public table_Cliente salvar(table_Cliente cliente) {
        cliente.setSenha(hashSenha(cliente.getSenha()));
        cliente.setAtivo(true);
        tableService.upsert(TableStorageService.TABLE_CLIENTES, cliente.toTableEntity());
        log.info("Cliente salvo: {} ({})", cliente.getNome(), cliente.getEmail());
        return cliente;
    }

    public table_Cliente atualizar(table_Cliente cliente) {
        // Mantém senha existente se não informada
        if (cliente.getSenha() == null || cliente.getSenha().isBlank()) {
            buscarPorId(cliente.getId()).ifPresent(c -> cliente.setSenha(c.getSenha()));
        } else {
            cliente.setSenha(hashSenha(cliente.getSenha()));
        }
        tableService.upsert(TableStorageService.TABLE_CLIENTES, cliente.toTableEntity());
        log.info("Cliente atualizado: {}", cliente.getId());
        return cliente;
    }

    public void deletar(String id) {
        buscarPorId(id).ifPresent(c -> {
            c.setAtivo(false);
            tableService.upsert(TableStorageService.TABLE_CLIENTES, c.toTableEntity());
        });
    }

    /** Hash simples SHA-256 (em prod, use BCrypt). */
    private String hashSenha(String senha) {
        if (senha == null) return "";
        try {
            var digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(senha.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return senha;
        }
    }
}
