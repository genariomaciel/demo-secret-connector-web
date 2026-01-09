Esta é uma iniciativa promovida pelo canal ***TECH-PONTO-TECH*** 

# Demo Secret Connector Web

Uma aplicação Spring Boot que demonstra a integração com o **Secret Manager** da AWS usando a biblioteca customizada `secret-connector`. Esta aplicação recupera credenciais de banco de dados armazenadas de forma segura no AWS Secrets Manager.

## 🎯 Objetivo

Este projeto exemplifica como:
- Conectar-se ao AWS Secrets Manager usando LocalStack em ambiente local
- Recuperar secrets (segredos) de forma segura
- Converter os secrets em objetos Java tipados
- Expor as credenciais através de uma API REST

## 🏗️ Arquitetura

### Componentes Principais

#### 1. **DemoWebSecretConnectorApplication**
- Classe principal da aplicação Spring Boot
- Ponto de entrada e inicialização da aplicação
- Annotations: `@SpringBootApplication`

#### 2. **SecretConfig** (`config/`)
- **Responsabilidade**: Configuração e carregamento de secrets da AWS
- **Funcionalidades**:
  - Lê credenciais das variáveis de ambiente (AWS_REGION, AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY, AWS_ENDPOINT_URL)
  - Inicializa o cliente AWS Secrets Manager com `SecretsManagerClient.builder()`
  - Carrega as credenciais do banco de dados na inicialização usando `@PostConstruct`
  - Fornece acesso às credenciais através do método `getDatabaseCredentials()` como Bean
  - Utiliza `SecretManagerConnector` para abstração de comunicação com AWS
- **Método estático**: `getSecret()` - carrega secret com chave "product/database/credentials"

#### 3. **SecretController** (`controller/`)
- **Endpoint**: `GET /api/secrets/database`
- **Responsabilidade**: Expor as credenciais via REST API
- **Retorno**: JSON com objeto `DatabaseCredentials`
- **CORS**: Habilitado para todas as origens (origins = "*")
- **Status HTTP**: 200 OK com credentials no body
- **Injeção de Dependência**: `SecretConfig` injetado via construtor

#### 4. **DatabaseCredentials** (`model/`)
- Modelo de dados (POJO) que representa as credenciais do banco de dados
- **Propriedades**:
  - `host`: String - Endereço do servidor de banco de dados
  - `user`: String - Usuário de acesso ao banco
  - `pass`: String - Senha de acesso
  - `dialect`: String - Dialeto SQL (ex: PostgreSQL, MySQL)
- **Recursos**:
  - Construtor vazio e construtor com parâmetros
  - Getters e Setters para todas as propriedades
  - Método `toString()` formatado para logging

## 🔐 Como Funciona o Secret Connector

### Fluxo de Carregamento

```
1. Aplicação Spring Boot inicia
   ↓
2. Bean de contexto SecretConfig é criado
   ↓
3. Método loadSecrets() é executado (@PostConstruct)
   ↓
4. createForLocalStack() cria SecretsManagerClient
   ↓
5. SecretManagerConnector é instanciado com client AWS
   ↓
6. connector.get() busca secret com chave: "product/database/credentials"
   ↓
7. SecretConverters.asObject() converte JSON → DatabaseCredentials
   ↓
8. DatabaseCredentials é armazenado em cache (variável de instância)
   ↓
9. Bean getDatabaseCredentials() fica disponível para injeção
   ↓
10. SecretController injeta SecretConfig e expõe via REST
```

### Funcionamento do Secret Connector

O `SecretManagerConnector` é uma biblioteca customizada que:
- Gerencia a conexão com AWS Secrets Manager
- Abstrai a complexidade do SDK da AWS
- Suporta conversão automática de JSON para POJO

#### Exemplo de uso em SecretConfig:

```java
SecretManagerConnector<String> connector = new SecretManagerConnector(createForLocalStack());
return connector.get("product/database/credentials", SecretConverters.asObject(DatabaseCredentials.class));
```

**O que cada parte faz:**
- `SecretManagerConnector<String>`: Cliente tipado que comunica com AWS Secrets Manager
- `connector.get(chave, conversor)`: Busca o secret pela chave e aplica conversão
- `SecretConverters.asObject(Classe)`: Conversor que transforma JSON em objeto Java
- Resultado: Objeto `DatabaseCredentials` totalmente populado

#### Credenciais AWS utilizadas:

```java
private static SecretsManagerClient createForLocalStack() {
    return SecretsManagerClient.builder()
        .region(Region.of(System.getenv("AWS_REGION")))
        .endpointOverride(URI.create(System.getenv("AWS_ENDPOINT_URL"))) 
        .credentialsProvider(StaticCredentialsProvider.create(
            AwsBasicCredentials.create(
                System.getenv("AWS_ACCESS_KEY_ID"), 
                System.getenv("AWS_SECRET_ACCESS_KEY")
            )
        ))
        .build();
}
```

**Observação**: As credenciais são lidas de variáveis de ambiente, não do `application.yml`

## 📋 Configuração

### Variáveis de Ambiente Obrigatórias

A aplicação espera as seguintes variáveis de ambiente para conectar ao AWS Secrets Manager:

```bash
AWS_REGION              # Região AWS (ex: us-east-1)
AWS_ACCESS_KEY_ID       # ID da chave de acesso
AWS_SECRET_ACCESS_KEY   # Chave secreta de acesso
AWS_ENDPOINT_URL        # Endpoint AWS (use http://localhost:4566 para LocalStack)
```

### Properties (application.yml)

```yaml
spring:
  application:
    name: demo-web-secret-connector


```

**⚠️ Importante:** 
- As variáveis de ambiente **sobrescrevem** os valores em `application.yml`
- Em **local** com LocalStack, use as variáveis de ambiente com valores dummy
- Em **produção**, configure as variáveis de ambiente com credenciais reais do AWS
- **NUNCA** commite credenciais reais no repositório
- Use AWS IAM Roles em ambiente produção ao invés de credenciais estáticas
- Siga as práticas de segurança recomendadas pela AWS documentadas em [AWS_CONFIGURATION.md](AWS_CONFIGURATION.md)

## 🚀 Como Usar

### Pré-requisitos

- Java 21+
- Maven 3.8+
- Docker (para LocalStack em desenvolvimento)
- AWS Secrets Manager (ou LocalStack em ambiente local)

### Instalação e Execução Rápida

1. **Clone o repositório**
```powershell
  git clone <repo-url>
  cd demo-web-secret-connector
```

2. **Configure o LocalStack (desenvolvimento)**
```powershell
  docker compose -f ./docker/docker-compose-localstack-secret.yml up -d
```

3. **Crie um secret no LocalStack - via powershell**
```powershell
  # Windows
  ./.docker/create-secret.ps1

  # Ou atualizar segredos existentes
  ./.docker/update-secret.ps1
```

#### 4️⃣ Configure variáveis de ambiente
```powershell
# PowerShell
$env:AWS_REGION = "us-east-1"
$env:AWS_ACCESS_KEY_ID = "local-stack-id"
$env:AWS_SECRET_ACCESS_KEY = "local-stack-secret"
$env:AWS_ENDPOINT_URL = "http://localhost:4566"
```

```bash
# Bash/Linux/Mac
export AWS_REGION=us-east-1
export AWS_ACCESS_KEY_ID=local-stack-id
export AWS_SECRET_ACCESS_KEY=local-stack-secret
export AWS_ENDPOINT_URL=http://localhost:4566
```

#### 5️⃣ Build da aplicação
```bash
mvn clean package
```

#### 6️⃣ Execute a aplicação
```bash
mvn spring-boot:run
```

A aplicação estará disponível em `http://localhost:8080`

### Testando a API

#### Request com curl
```bash
curl -X GET http://localhost:8080/api/secrets/database \
  -H "Content-Type: application/json"
```

#### Response (Status 200 OK)
```json
{
  "host": "localhost",
  "user": "dbuser",
  "pass": "dbpass",
  "dialect": "PostgreSQL"
}
```

#### Usando Postman/Insomnia
- **Método**: GET
- **URL**: `http://localhost:8080/api/secrets/database`
- **Headers**: `Content-Type: application/json`
- **Body**: (vazio)

## 📁 Estrutura do Projeto

```
demo-web-secret-connector/
├── src/
│   ├── main/
│   │   ├── java/com/tech_ponto_tech/demo_web_secret_connector/
│   │   │   ├── DemoWebSecretConnectorApplication.java  (Aplicação principal)
│   │   │   ├── config/
│   │   │   │   └── SecretConfig.java                   (Carregamento de secrets)
│   │   │   ├── controller/
│   │   │   │   └── SecretController.java               (Endpoints REST)
│   │   │   └── model/
│   │   │       └── DatabaseCredentials.java            (Modelo de dados)
│   │   └── resources/
│   │       └── application.yml                         (Configurações)
│   └── test/
│       └── java/.../DemoWebSecretConnectorApplicationTests.java
├── .docker/                                            (Scripts LocalStack)
│   ├── docker-compose-localstack-secret.yml           (Compose LocalStack)
│   ├── create-secret.ps1                              (Script criar secret)
│   └── update-secret.ps1                              (Script atualizar secret)
├── pom.xml                                            (Dependências Maven)
├── mvnw / mvnw.cmd                                    (Maven Wrapper)
├── AWS_CONFIGURATION.md                               (Configuração AWS detalhada)
└── README.md                                          (Este arquivo)
```

## 📦 Dependências Principais

| Dependência | Versão | Propósito |
|---|---|---|
| Spring Boot | 4.0.1 | Framework web |
| secret-connector | 1.0.0 | Integração com Secrets Manager |
| AWS SDK 2 | 2.20.0 | Cliente AWS |
| Lombok | latest | Geração de getters/setters |
| SLF4J | 2.0.17 | Logging |
| JUnit 5 | 5.10.0 | Testes unitários |

## 🔑 Principais Conceitos

### Secret Manager Connector
A biblioteca `secret-connector` abstrai a complexidade de se comunicar com o AWS Secrets Manager:
- Gerencia conexão com AWS
- Converte secrets em objetos Java
- Suporta conversão automática JSON → POJO

### Lazy Loading vs. Eager Loading
Esta aplicação usa **Eager Loading** (carregamento na inicialização via `@PostConstruct`):
- ✅ **Vantagem**: Falhas de conexão com AWS detectadas imediatamente na inicialização
- ✅ **Vantagem**: Secrets em cache reduz latência das requisições
- ✅ **Vantagem**: As Secrets em cache reduz custo de requisições para obter a secret
- ❌ **Desvantagem**: Aumenta tempo de startup da aplicação
- ❌ **Desvantagem**: Se houver rotação de secrets, só será refletida após restart

### Segurança
- ✅ Secrets nunca são hardcoded no código
- ✅ Secrets armazenados centralizadamente no AWS Secrets Manager
- ✅ Acesso controlado via IAM policies
- ✅ Credenciais lidas de variáveis de ambiente, não de arquivos
- ⚠️ CORS habilitado para todas as origens (`origins = "*"`) - **configurar em produção**
- ⚠️ Endpoints expõem credenciais do banco - proteger com autenticação em produção

## 🔧 Troubleshooting

### Erro: "Connection refused"
- **Causa**: LocalStack não está rodando ou porta incorreta
- **Solução**: 
  ```bash
  docker compose -f ./docker/docker-compose-localstack-secret.yml up -d
  ```
- Confirme que a porta está correta no `AWS_ENDPOINT_URL`: `http://localhost:4566`

### Erro: "Secret not found"
- **Causa**: Secret não foi criado ou nome está incorreto
- **Solução**:
  - Valide o nome exato: `product/database/credentials`
  - Verifique se o secret foi criado no LocalStack:
    ```bash
    aws secretsmanager list-secrets --endpoint-url http://localhost:4566
    ```
  - Crie o secret se não existir:
    ```bash
    ./.docker/create-secret.ps1  # Windows
    ```

### Erro: "Unauthorized" ou "Permission denied"
- **Causa**: Credenciais AWS incorretas ou expiradas
- **Solução**: 
  - Em **local**: Use credenciais dummy `local-stack-id` / `local-stack-secret`
  - Em **produção**: Verifique as permissões IAM das credenciais configuradas
  - Considere usar IAM Roles ao invés de credenciais estáticas

### Erro: "Unable to parse response"
- **Causa**: Formato do secret inválido ou estrutura JSON incorreta
- **Solução**: O secret deve conter JSON válido com as propriedades:
  ```json
  {
    "host": "localhost",
    "user": "dbuser", 
    "pass": "dbpass",
    "dialect": "PostgreSQL"
  }
  ```

### Aplicação inicia mas endpoint retorna vazio
- **Causa**: DatabaseCredentials não foi injetado corretamente
- **Solução**: Verifique logs da aplicação para erros de conversão do secret
  ```bash
  mvn spring-boot:run
  ```

## 📝 Licença

Apache License 2.0 - Veja LICENSE para detalhes

## 👨‍💻 Desenvolvedor

**Genario Maciel**  
- GitHub: [@genariomaciel](https://github.com/genariomaciel)

## 📚 Referências

- [Secret Connector](https://github.com/genariomaciel/secret-connector)
- [AWS Secrets Manager Documentation](https://docs.aws.amazon.com/secretsmanager/)
- [AWS SDK for Java](https://docs.aws.amazon.com/sdk-for-java/)
- [Spring Boot Reference](https://docs.spring.io/spring-boot/docs/4.0.1/reference/)
- [LocalStack Documentation](https://docs.localstack.cloud/)
