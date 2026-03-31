package com.nexus.store.service;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.models.PublicAccessType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * Serviço responsável pelo upload e exclusão de imagens no Azure Blob Storage.
 * Container: imagens-produtos (acesso público para leitura)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BlobStorageService {

    private static final String CONTAINER_NAME = "imagens-produtos-thiago";

    private final BlobServiceClient blobServiceClient;

    /**
     * Garante que o container exista com acesso público (BLOB level).
     */
    private BlobContainerClient getOrCreateContainer() {
        BlobContainerClient container = blobServiceClient.getBlobContainerClient(CONTAINER_NAME);
        if (!container.exists()) {
            log.info("Criando container Blob: {}", CONTAINER_NAME);
            blobServiceClient.createBlobContainerWithResponse(
                CONTAINER_NAME, null, PublicAccessType.BLOB, null
            );
        }
        return container;
    }

    /**
     * Faz upload de um arquivo de imagem e retorna a URL pública gerada.
     *
     * @param file Arquivo multipart recebido do formulário
     * @return URL pública do blob no Azure
     */
    public String uploadImagem(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo de imagem não pode ser vazio.");
        }

        String extensao = getExtensao(file.getOriginalFilename());
        String nomeBlob = "produto-" + UUID.randomUUID() + extensao;

        BlobContainerClient container = getOrCreateContainer();
        BlobClient blobClient = container.getBlobClient(nomeBlob);

        log.info("Fazendo upload de imagem: {} ({} bytes)", nomeBlob, file.getSize());

        blobClient.upload(file.getInputStream(), file.getSize(), true);

        String url = blobClient.getBlobUrl();
        log.info("Upload concluído. URL pública: {}", url);
        return url;
    }

    /**
     * Remove um blob pelo nome extraído da URL.
     *
     * @param blobUrl URL pública completa do blob
     */
    public void deletarImagem(String blobUrl) {
        if (blobUrl == null || blobUrl.isBlank()) return;
        try {
            String nomeBlob = blobUrl.substring(blobUrl.lastIndexOf('/') + 1);
            BlobContainerClient container = getOrCreateContainer();
            BlobClient blobClient = container.getBlobClient(nomeBlob);
            if (blobClient.exists()) {
                blobClient.delete();
                log.info("Blob deletado: {}", nomeBlob);
            }
        } catch (Exception e) {
            log.warn("Falha ao deletar blob da URL {}: {}", blobUrl, e.getMessage());
        }
    }

    private String getExtensao(String nomeArquivo) {
        if (nomeArquivo != null && nomeArquivo.contains(".")) {
            return nomeArquivo.substring(nomeArquivo.lastIndexOf('.'));
        }
        return ".jpg";
    }
}
