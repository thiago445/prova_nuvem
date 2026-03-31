# NEXUS STORE ⚡ — E-commerce Cyberpunk com Azure Cloud

Aplicação web monolítica de e-commerce com tema **Cyberpunk/Neon Dark Mode**, construída com **Java 21 + Spring Boot 3 + Azure Cloud**.

---

## 🚀 Stack Tecnológica

| Camada      | Tecnologia |
|-------------|-----------|
| Backend     | Java 21, Spring Boot 3.2, Maven |
| Frontend    | Thymeleaf, HTML5, CSS3, JavaScript puro |
| Storage     | Azure Blob Storage (`imagens-produtos`) |
| Database    | Azure Table Storage (`Produtos`, `Clientes`, `Pedidos`) |
| Fonts       | Orbitron, Rajdhani, Share Tech Mono (Google Fonts) |

---

## ⚙️ Pré-requisitos

- Java 21+
- Maven 3.8+
- Conta Azure com Storage Account configurada

---

## 🔑 Configuração Obrigatória

A aplicação lê a string de conexão **exclusivamente** da variável de ambiente:

```bash
# Linux/macOS
export AZURE_STORAGE_CONNECTION_STRING="DefaultEndpointsProtocol=https;AccountName=SUA_CONTA;AccountKey=SUA_CHAVE;EndpointSuffix=core.windows.net"

# Windows CMD
set AZURE_STORAGE_CONNECTION_STRING="DefaultEndpointsProtocol=https;..."

# Windows PowerShell
$env:AZURE_STORAGE_CONNECTION_STRING="DefaultEndpointsProtocol=https;..."
```

> ⚠️ **NUNCA** coloque a connection string em `application.properties` ou no código-fonte.

---

## 📦 Recursos Azure criados automaticamente

| Recurso | Nome |
|---------|------|
| Blob Container | `imagens-produtos` (acesso público BLOB) |
| Table Storage | `Produtos` |
| Table Storage | `Clientes` |
| Table Storage | `Pedidos` |

Todos são criados automaticamente no primeiro boot se não existirem.

---

## ▶️ Executando localmente

```bash
# Clone e entre na pasta
cd nexus-store

# Configure a variável de ambiente (veja acima)

# Execute com Maven
mvn spring-boot:run

# Acesse no navegador
http://localhost:8080
```

---

## 🗂️ Estrutura do Projeto

```
src/
├── main/
│   ├── java/com/nexus/store/
│   │   ├── NexusStoreApplication.java       # Entry point
│   │   ├── config/
│   │   │   └── AzureConfig.java             # Beans BlobServiceClient + TableServiceClient
│   │   ├── model/
│   │   │   ├── Produto.java                 # PartitionKey=marca, RowKey=UUID
│   │   │   ├── Cliente.java                 # PartitionKey="CLIENTE", RowKey=UUID
│   │   │   └── Pedido.java                  # PartitionKey=clienteId, RowKey=UUID
│   │   ├── service/
│   │   │   ├── BlobStorageService.java      # Upload/delete imagens
│   │   │   ├── TableStorageService.java     # CRUD genérico no Table Storage
│   │   │   ├── ProdutoService.java          # Lógica de produtos + estoque
│   │   │   ├── ClienteService.java          # Lógica de clientes + autenticação
│   │   │   └── PedidoService.java           # Lógica de pedidos + validação estoque
│   │   └── controller/
│   │       ├── HomeController.java
│   │       ├── ProdutoController.java       # CRUD /produtos
│   │       ├── ClienteController.java       # /cadastro /login /area-cliente
│   │       ├── CheckoutController.java      # /checkout/{id} + /confirmar
│   │       └── PedidoAdminController.java   # /checkout/admin/status
│   └── resources/
│       ├── application.properties
│       └── templates/
│           ├── layout.html                  # Layout base com CSS Cyberpunk
│           ├── index.html                   # Vitrine + busca
│           ├── checkout.html               # Fluxo de compra
│           ├── checkout-sucesso.html       # Confirmação
│           ├── error.html                  # Erro global
│           ├── produtos/
│           │   ├── lista.html              # Painel admin produtos
│           │   ├── form.html               # Criar/Editar produto
│           │   └── detalhe.html            # Página do produto
│           ├── clientes/
│           │   ├── cadastro.html
│           │   ├── login.html
│           │   ├── area.html               # Área do cliente + histórico
│           │   ├── editar.html
│           │   └── lista-admin.html
│           └── pedidos/
│               └── lista-admin.html        # Painel admin pedidos
```

---

## 🎨 Design System

Tema **Cyberpunk/Neon Dark Mode** com:

- **Paleta**: Fundo `#050508` + Neon Cyan `#00f5ff` / Pink `#ff006e` / Green `#39ff14`
- **Tipografia**: Orbitron (display) + Rajdhani (body) + Share Tech Mono (código)
- **Efeitos**: Glow effects, scanlines, glitch animation, card hover com border neon
- **Responsive**: Grid CSS adaptativo, hamburger menu mobile

---

## 🔐 Segurança (notas para produção)

1. **Senha**: Atualmente usa SHA-256 simples — substitua por **BCrypt** em produção
2. **Sessão**: Autenticação via `HttpSession` — considere Spring Security para produção
3. **Admin**: Adicione autenticação nas rotas `/admin/*` e `/checkout/admin/*`
4. **CORS / CSRF**: Ative proteção CSRF do Spring Security

---

## 📐 Estratégia de Chaves Azure Table Storage

| Tabela    | PartitionKey      | RowKey  | Justificativa |
|-----------|-------------------|---------|---------------|
| Produtos  | `MARCA` (uppercase) | UUID  | Agrupa por marca para buscas eficientes por fabricante |
| Clientes  | `"CLIENTE"` (fixo) | UUID   | Mantém todos clientes numa partição, facilita listagem |
| Pedidos   | `clienteId`       | UUID    | Agrupa pedidos por cliente, histórico eficiente por O(1) |

---

## 📋 Endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
| GET    | `/` | Vitrine com busca |
| GET    | `/produtos` | Lista admin de produtos |
| GET    | `/produtos/novo` | Form novo produto |
| POST   | `/produtos/novo` | Salva produto + upload imagem |
| GET    | `/produtos/editar/{marca}/{id}` | Form edição |
| POST   | `/produtos/editar/{marca}/{id}` | Atualiza produto |
| POST   | `/produtos/deletar/{marca}/{id}` | Soft delete |
| GET    | `/produtos/{id}` | Detalhe do produto |
| GET    | `/cadastro` | Form cadastro cliente |
| POST   | `/cadastro` | Cadastra cliente |
| GET    | `/login` | Form login |
| POST   | `/login` | Autentica cliente |
| GET    | `/logout` | Encerra sessão |
| GET    | `/area-cliente` | Área do cliente + histórico |
| GET    | `/area-cliente/editar` | Form edição perfil |
| POST   | `/area-cliente/editar` | Atualiza perfil |
| GET    | `/checkout/{produtoId}` | Tela de checkout |
| POST   | `/checkout/confirmar` | Processa pedido |
| GET    | `/checkout/sucesso` | Confirmação de pedido |
| GET    | `/admin/clientes` | Lista admin clientes |
| GET    | `/checkout/admin/pedidos` | Lista admin pedidos |
| POST   | `/checkout/admin/status` | Atualiza status pedido |
