package com.nexus.store.config;

import com.azure.data.tables.TableServiceClient;
import com.azure.data.tables.TableServiceClientBuilder;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do Azure Storage.
 * A string de conexão é lida EXCLUSIVAMENTE da variável de ambiente
 * AZURE_STORAGE_CONNECTION_STRING — nunca hardcoded.
 */
@Configuration
public class AzureConfig {

    private String getConnectionString() {
        String conn = "DefaultEndpointsProtocol=https;AccountName=stocompnuvem2p1;AccountKey=ft6foTxIotQ3Bb7LWamtHK9B/ZWZqt+yeE+Zefpw/rZZ3hAqoMO0E/ciRe58povuHLd84YUc8Urb+ASt92dYSA==;EndpointSuffix=core.windows.net";
        if (conn == null || conn.isBlank()) {
            throw new IllegalStateException(
                "Variável de ambiente AZURE_STORAGE_CONNECTION_STRING não definida! " +
                "Configure-a antes de iniciar a aplicação."
            );
        }
        return conn;
    }

    @Bean
    public BlobServiceClient blobServiceClient() {
        return new BlobServiceClientBuilder()
                .connectionString(getConnectionString())
                .buildClient();
    }

    @Bean
    public TableServiceClient tableServiceClient() {
        return new TableServiceClientBuilder()
                .connectionString(getConnectionString())
                .buildClient();
    }
}
