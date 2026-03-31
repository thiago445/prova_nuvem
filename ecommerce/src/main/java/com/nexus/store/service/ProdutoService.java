package com.nexus.store.service;

import com.nexus.store.model.table_Produto;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final TableStorageService tableService;
    private final BlobStorageService blobService;

    @PostConstruct
    public void init() {
        tableService.garantirTabelas();
    }

    public List<table_Produto> listarTodos() {
        return tableService.listarTodos(TableStorageService.TABLE_PRODUTOS)
                .stream()
                .map(e -> table_Produto.fromTableEntity(e, tableService))
                .filter(table_Produto::isAtivo)
                .sorted(Comparator.comparing(table_Produto::getMarca).thenComparing(table_Produto::getModelo))
                .collect(Collectors.toList());
    }

    public List<table_Produto> buscar(String marca, String modelo, Double precoMax) {
        List<table_Produto> todos = listarTodos();
        return todos.stream()
                .filter(p -> marca == null || marca.isBlank() ||
                        p.getMarca().toLowerCase().contains(marca.toLowerCase()))
                .filter(p -> modelo == null || modelo.isBlank() ||
                        p.getModelo().toLowerCase().contains(modelo.toLowerCase()))
                .filter(p -> precoMax == null || p.getPreco() <= precoMax)
                .collect(Collectors.toList());
    }

    public Optional<table_Produto> buscarPorId(String marcaPk, String id) {
        return tableService.buscar(TableStorageService.TABLE_PRODUTOS, marcaPk.toUpperCase(), id)
                .map(e -> table_Produto.fromTableEntity(e, tableService));
    }

    /**
     * Busca produto por id percorrendo todas as partitions (quando não se tem a marca).
     */
    public Optional<table_Produto> buscarPorId(String id) {
        return tableService.listarTodos(TableStorageService.TABLE_PRODUTOS)
                .stream()
                .filter(e -> e.getRowKey().equals(id))
                .map(e -> table_Produto.fromTableEntity(e, tableService))
                .findFirst();
    }

    public table_Produto salvar(table_Produto produto, MultipartFile imagem) throws IOException {
        if (imagem != null && !imagem.isEmpty()) {
            String url = blobService.uploadImagem(imagem);
            produto.setImagemUrl(url);
        }
        produto.setAtivo(true);
        tableService.upsert(TableStorageService.TABLE_PRODUTOS, produto.toTableEntity());
        log.info("Produto salvo: {} {}", produto.getMarca(), produto.getModelo());
        return produto;
    }

    public table_Produto atualizar(table_Produto produto, MultipartFile imagem) throws IOException {
        if (imagem != null && !imagem.isEmpty()) {
            // Remove imagem antiga do Blob
            if (produto.getImagemUrl() != null && !produto.getImagemUrl().isBlank()) {
                blobService.deletarImagem(produto.getImagemUrl());
            }
            String url = blobService.uploadImagem(imagem);
            produto.setImagemUrl(url);
        }
        tableService.upsert(TableStorageService.TABLE_PRODUTOS, produto.toTableEntity());
        log.info("Produto atualizado: {}", produto.getId());
        return produto;
    }

    public void deletar(String marca, String id) {
        // Soft delete
        Optional<table_Produto> opt = buscarPorId(marca, id);
        opt.ifPresent(p -> {
            p.setAtivo(false);
            tableService.upsert(TableStorageService.TABLE_PRODUTOS, p.toTableEntity());
        });
    }

    /**
     * Reduz o estoque após confirmação de pedido.
     * Retorna false se estoque insuficiente.
     */
    public boolean reduzirEstoque(String marca, String id, int quantidade) {
        Optional<table_Produto> opt = buscarPorId(marca, id);
        if (opt.isEmpty()) return false;
        table_Produto p = opt.get();
        if (p.getQuantidade() < quantidade) return false;
        p.setQuantidade(p.getQuantidade() - quantidade);
        tableService.upsert(TableStorageService.TABLE_PRODUTOS, p.toTableEntity());
        return true;
    }
}
