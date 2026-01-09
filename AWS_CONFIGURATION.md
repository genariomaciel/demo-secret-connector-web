# Configuração do AWS SDK - Demo Web Secret Connector

Este documento descreve as diferentes formas de configurar o AWS SDK para obter as credenciais necessárias para acessar o AWS Secrets Manager.

## 📋 Ordem de Prioridade das Credenciais

O `SecretConfig.java` segue a seguinte ordem de prioridade ao buscar credenciais:

1. **Credenciais de Perfil AWS** (se `use-profile-credentials: true`)
2. **Variáveis de Ambiente** (se `use-env-credentials: true`)
3. **Credenciais Básicas** (access-key e secret-key do application.yml)
4. **DefaultCredentialsProvider** (Padrão: variáveis de ambiente, IAM Role, etc)

---

## 🔧 Opção 1: Variáveis de Ambiente (Recomendado para Produção)

### Como Funciona
O AWS SDK procura automaticamente por variáveis de ambiente:
- `AWS_REGION`: Região AWS (ex: us-east-1)
- `AWS_ACCESS_KEY_ID`: ID da chave de acesso
- `AWS_SECRET_ACCESS_KEY`: Chave de acesso secreta
- `AWS_ENDPOINT_URL`: Endpoint customizado (para LocalStack, etc)

### Configuração no application.yml
```yaml
tech-ponto-tech:
  region: "${AWS_REGION:us-east-1}"
  access-key: "${AWS_ACCESS_KEY_ID:}"
  secret-key: "${AWS_SECRET_ACCESS_KEY:}"
  endpoint: "${AWS_ENDPOINT_URL:}"
  use-env-credentials: true
```

### Como Usar

#### Windows (PowerShell)
```powershell
$env:AWS_REGION = "us-east-1"
$env:AWS_ACCESS_KEY_ID = "sua-access-key"
$env:AWS_SECRET_ACCESS_KEY = "sua-secret-key"
$env:AWS_ENDPOINT_URL = "http://localhost:4566"  # Para LocalStack

mvn spring-boot:run
```

#### Windows (CMD)
```cmd
set AWS_REGION=us-east-1
set AWS_ACCESS_KEY_ID=sua-access-key
set AWS_SECRET_ACCESS_KEY=sua-secret-key
set AWS_ENDPOINT_URL=http://localhost:4566

mvn spring-boot:run
```

#### Linux/Mac
```bash
export AWS_REGION=us-east-1
export AWS_ACCESS_KEY_ID=sua-access-key
export AWS_SECRET_ACCESS_KEY=sua-secret-key
export AWS_ENDPOINT_URL=http://localhost:4566

mvn spring-boot:run
```

---

## 🔐 Opção 2: Perfil AWS (~/.aws/credentials)

### Como Funciona
Usa as credenciais armazenadas no arquivo de configuração do AWS CLI.

### Arquivo ~/.aws/credentials (Linux/Mac)
```ini
[default]
aws_access_key_id = sua-access-key
aws_secret_access_key = sua-secret-key

[localstack]
aws_access_key_id = local-stack-id
aws_secret_access_key = local-stack-secret
```

### Arquivo %USERPROFILE%\.aws\credentials (Windows)
Mesmo formato acima.

### Configuração no application.yml
```yaml
tech-ponto-tech:
  region: "us-east-1"
  access-key: ""
  secret-key: ""
  endpoint: "http://localhost:4566"
  use-profile-credentials: true
```

### Como Usar
```bash
mvn spring-boot:run
```

A aplicação usará o perfil `default` por padrão.

---

## 📝 Opção 3: Credenciais Hardcoded (Apenas para Desenvolvimento Local)

### ⚠️ NUNCA use em produção!

### Configuração no application.yml
```yaml
tech-ponto-tech:
  region: "us-east-1"
  access-key: "local-stack-id"
  secret-key: "local-stack-secret"
  endpoint: "http://localhost:4566"
  use-env-credentials: false
  use-profile-credentials: false
```

### Como Usar
```bash
mvn spring-boot:run
```

---

## 🐳 Opção 4: LocalStack (Desenvolvimento Local)

### Pré-requisitos
- Docker instalado

### Passo 1: Iniciar LocalStack
```bash
docker run -d --name localstack -p 4566:4566 localstack/localstack:latest
```

### Passo 2: Configurar Variáveis de Ambiente
```bash
export AWS_REGION=us-east-1
export AWS_ACCESS_KEY_ID=local-stack-id
export AWS_SECRET_ACCESS_KEY=local-stack-secret
export AWS_ENDPOINT_URL=http://localhost:4566
```

### Passo 3: Criar Secret no LocalStack
```bash
aws secretsmanager create-secret \
  --name product/database/credentials \
  --secret-string '{"host":"localhost","user":"dbuser","pass":"dbpass","dialect":"PostgreSQL"}' \
  --endpoint-url http://localhost:4566 \
  --region us-east-1
```

### Passo 4: application.yml para LocalStack
```yaml
tech-ponto-tech:
  region: "${AWS_REGION:us-east-1}"
  access-key: "${AWS_ACCESS_KEY_ID:local-stack-id}"
  secret-key: "${AWS_SECRET_ACCESS_KEY:local-stack-secret}"
  endpoint: "${AWS_ENDPOINT_URL:http://localhost:4566}"
  use-env-credentials: true
```

### Passo 5: Executar a Aplicação
```bash
mvn spring-boot:run
```

---

## ☁️ Opção 5: IAM Role (Produção em EC2, ECS, Lambda)

### Como Funciona
Se a aplicação está rodando em:
- **EC2**: Use uma IAM Role anexada à instância
- **ECS**: Use a role da tarefa
- **Lambda**: Use a role da função
- **Kubernetes (EKS)**: Use IRSA (IAM Roles for Service Accounts)

### Configuração no application.yml
```yaml
tech-ponto-tech:
  region: "${AWS_REGION:us-east-1}"
  access-key: ""
  secret-key: ""
  endpoint: ""
  use-env-credentials: true
  use-profile-credentials: false
```

### Como Funciona no Código
```java
// O DefaultCredentialsProvider tenta encontrar credenciais na seguinte ordem:
// 1. Variáveis de ambiente (AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY)
// 2. Arquivo ~/.aws/credentials
// 3. Arquivo ~/.aws/config
// 4. IAM Role associada ao container/instância
```

---

## 📊 Comparativo de Métodos

| Método | Segurança | Facilidade | Ambiente | Recomendado |
|--------|-----------|-----------|---------|-------------|
| Variáveis de Ambiente | ⭐⭐⭐ | ⭐⭐⭐ | Dev/Prod | ✅ Sim |
| Perfil AWS | ⭐⭐⭐ | ⭐⭐ | Dev/Prod | ✅ Sim |
| Hardcoded | ⭐ | ⭐⭐⭐ | Dev Apenas | ❌ Não |
| LocalStack | ⭐⭐⭐ | ⭐⭐⭐ | Dev Apenas | ✅ Para Dev |
| IAM Role | ⭐⭐⭐⭐⭐ | ⭐⭐ | Produção | ✅ Para Prod |

---

## 🚀 Exemplos de Configuração por Ambiente

### Desenvolvimento Local (LocalStack)
```yaml
tech-ponto-tech:
  region: "${AWS_REGION:us-east-1}"
  access-key: "${AWS_ACCESS_KEY_ID:local-stack-id}"
  secret-key: "${AWS_SECRET_ACCESS_KEY:local-stack-secret}"
  endpoint: "${AWS_ENDPOINT_URL:http://localhost:4566}"
  use-env-credentials: true
```

### Desenvolvimento (AWS CLI Profile)
```yaml
tech-ponto-tech:
  region: "us-east-1"
  access-key: ""
  secret-key: ""
  endpoint: ""
  use-profile-credentials: true
```

### Produção (IAM Role + Variáveis de Ambiente)
```yaml
tech-ponto-tech:
  region: "${AWS_REGION:us-east-1}"
  access-key: ""
  secret-key: ""
  endpoint: ""
  use-env-credentials: true
```

---

## 🔍 Debugging: Como Saber Qual Método Está Sendo Usado

### Adicionar Logging
Modifique o `SecretConfig.java` para adicionar logs:

```java
@PostConstruct
public void loadSecrets() {
  System.out.println("Region: " + region);
  System.out.println("UseEnvCredentials: " + useEnvCredentials);
  System.out.println("UseProfileCredentials: " + useProfileCredentials);
  System.out.println("HasAccessKey: " + !accessKey.isEmpty());
  System.out.println("HasEndpoint: " + !endpoint.isEmpty());
  
  this.databaseCredentials = getSecret();
  System.out.println("Secrets carregados com sucesso!");
}
```

### Verificar Variáveis de Ambiente
```bash
# Linux/Mac
env | grep AWS

# Windows PowerShell
Get-ChildItem Env: | Where-Object {$_.Name -like "AWS*"}
```

### Testar Conexão com AWS
```bash
aws sts get-caller-identity \
  --region us-east-1
```

---

## ⚠️ Boas Práticas

1. **Nunca commite credenciais** no GitHub
2. **Use variáveis de ambiente** em produção
3. **Use IAM Roles** em AWS (EC2, ECS, Lambda)
4. **Rotacione credenciais** regularmente
5. **Use secrets manager** para armazenar secrets
6. **Minimize permissões** nas IAM Policies
7. **Monitore acessos** aos secrets

---

## 🆘 Troubleshooting

### Erro: "Cannot find credentials"
- Verifique se as variáveis de ambiente estão configuradas
- Verifique o arquivo `~/.aws/credentials`
- Se em EC2, verifique se a IAM Role está anexada

### Erro: "UnauthorizedException: User is not authorized"
- Verifique se as credenciais têm permissão para acessar Secrets Manager
- Adicione a policy: `secretsmanager:GetSecretValue`

### Erro: "Connection refused" (LocalStack)
- Verifique se LocalStack está rodando
- Confira a URL do endpoint
- Use `docker logs localstack` para diagnosticar

### Erro: "Secret not found"
- Verifique se o secret foi criado
- Use `aws secretsmanager list-secrets --endpoint-url http://localhost:4566`
- Confirme o nome exato do secret

---

## 📚 Referências

- [AWS SDK for Java - Credentials](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/credentials.html)
- [AWS Secrets Manager](https://docs.aws.amazon.com/secretsmanager/)
- [LocalStack Documentation](https://docs.localstack.cloud/)
- [Spring Boot Externalized Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)
