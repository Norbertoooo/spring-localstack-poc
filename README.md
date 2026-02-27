# Spring LocalStack POC

Este projeto é uma Prova de Conceito (POC) que demonstra a integração de uma aplicação **Spring Boot** com diversos serviços da **AWS** (SQS, S3 e DynamoDB) utilizando o **LocalStack** como ambiente de emulação local. A infraestrutura é gerenciada de forma declarativa através do **Terraform**.

## 🚀 Tecnologias

- **Java 21**
- **Spring Boot 4.0.1** (Spring Cloud AWS 4.0.0-RC1)
- **LocalStack** (Emulação AWS local)
- **Terraform** (Infraestrutura como Código)
- **Docker & Docker Compose**
- **Lombok**
- **Java Faker** (Geração de dados aleatórios)

## 🏗️ Arquitetura e Componentes

A aplicação demonstra o seguinte fluxo:

1.  **Produtor (`PessoaProducer`)**: Um componente agendado (`@Scheduled`) que gera dados aleatórios de pessoas e envia para uma fila **SQS** (`pessoa-queue`).
2.  **Consumidor (`PessoaListener`)**: Escuta a fila SQS, processa as mensagens recebidas e salva os dados no **DynamoDB**.
3.  **DynamoDB Facade**: Abstração para operações na tabela `pessoa` do DynamoDB.
4.  **S3 Facade**: Demonstrações de upload e leitura de arquivos em buckets S3 (`my-bucket` e `arquivo-bucket`).

## 🛠️ Pré-requisitos

Antes de começar, você precisará ter instalado em sua máquina:
- [Docker](https://www.docker.com/) e [Docker Compose](https://docs.docker.com/compose/)
- [Terraform](https://www.terraform.io/)
- [Java 21](https://www.oracle.com/java/technologies/downloads/)
- [Maven](https://maven.apache.org/)

## 🏁 Como Executar

### 1. Subir o LocalStack
O primeiro passo é iniciar o container do LocalStack que irá emular os serviços da AWS.

```bash
docker-compose -f docker/localstack-compose.yml up -d
```

### 2. Provisionar a Infraestrutura (Terraform)
Com o LocalStack rodando, use o Terraform para criar as filas SQS, os buckets S3 e a tabela no DynamoDB.

```bash
cd terraform
terraform init
terraform apply -auto-approve
cd ..
```

### 3. Rodar a Aplicação Spring Boot
Agora você pode iniciar a aplicação Spring Boot:

```bash
./mvnw spring-boot:run
```

## 📝 Configurações Importantes

- **Endpoint AWS**: A aplicação está configurada para apontar para `http://127.0.0.1:4566` (padrão do LocalStack).
- **Region**: `us-west-2`
- **Credenciais**: `teste`/`teste` (valores dummy aceitos pelo LocalStack).

As configurações podem ser encontradas em `src/main/resources/application.properties`.

## 🔍 Verificando os Resultados

- **SQS**: A cada 20 segundos, o `PessoaProducer` envia uma nova mensagem para a fila. Você verá os logs de envio e recebimento no console.
- **DynamoDB**: O `PessoaListener` salvará as pessoas recebidas na tabela `pessoa`.
- **S3**: O projeto contém métodos no `S3Facade` para interagir com buckets. Você pode injetar este bean para testar uploads e downloads.

## 📁 Estrutura de Pastas

- `docker/`: Configurações do Docker Compose para o LocalStack.
- `terraform/`: Scripts HCL para criação de recursos AWS.
- `src/main/java/.../domain/`: Entidades e objetos de valor.
- `src/main/java/.../producer/`: Lógica de envio de mensagens SQS.
- `src/main/java/.../listener/`: Lógica de consumo de mensagens SQS.
- `src/main/java/.../facade/`: Abstrações para S3 e DynamoDB.
