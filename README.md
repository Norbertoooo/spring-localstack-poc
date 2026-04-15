# Spring LocalStack POC

Este projeto é uma Prova de Conceito (POC) que demonstra a integração de uma aplicação **Spring Boot** com diversos serviços da **AWS** (SQS, S3, DynamoDB, SNS e Secrets Manager) utilizando o **LocalStack** como ambiente de emulação local. A infraestrutura é gerenciada de forma declarativa através do **Terraform**.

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

```mermaid
graph TD
    subgraph "Spring Boot Application"
        PP[PessoaProducer] -->|1. Envia| SQ1[SQS: pessoa-queue]
        PL[PessoaListener] -->|2. Consome| SQ1
        PL --> PS[PessoaService]
        PS -->|3. Busca ARN| SM[Secrets Manager: pessoa-cadastrada-secret]
        PS -->|4. Salva| DB[(DynamoDB: pessoa)]
        PS -->|5. Notifica| SNS[SNS: pessoa-cadastrada-topico]
        
        SF[S3Facade] -->|Upload/Download| S3[S3: buckets]
    end

    subgraph "LocalStack (AWS Emulation)"
        SQ1
        SM
        DB
        SNS
        S3
        SNS -->|6. Assinatura| SQ2[SQS: pessoa-cadastrada-fila]
    end
```

1.  **Produtor (`PessoaProducer`)**: Um componente agendado (`@Scheduled`) que gera dados aleatórios de pessoas e envia para uma fila **SQS** (`pessoa-queue`).
2.  **Consumidor (`PessoaListener`)**: Escuta a fila SQS, processa as mensagens recebidas e salva os dados no **DynamoDB**.
3.  **Secrets Manager**: A aplicação importa segredos do **AWS Secrets Manager** (`pessoa-cadastrada-secret`) para configurar o ARN do tópico SNS.
4.  **SNS (`SnsFacade`)**: Após salvar no DynamoDB, o `PessoaService` envia uma notificação para um tópico **SNS** (`pessoa-cadastrada-topico`).
5.  **DynamoDB Facade**: Abstração para operações na tabela `pessoa` do DynamoDB.
6.  **S3 Facade**: Demonstrações de upload e leitura de arquivos em buckets S3 (`my-bucket` e `arquivo-bucket`).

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
- **SNS**: A cada nova pessoa salva, uma notificação SNS é enviada. Uma assinatura SQS (`pessoa-cadastrada-fila`) é criada pelo Terraform para consumir essas mensagens, facilitando a verificação.
- **Secrets Manager**: As configurações de ARN de tópicos e outros parâmetros sensíveis são injetados automaticamente do Secrets Manager.

## 📁 Estrutura de Pastas

- `docker/`: Configurações do Docker Compose para o LocalStack.
- `terraform/`: Scripts HCL para criação de recursos AWS (SQS, SNS, DynamoDB, S3, Secrets Manager).
- `src/main/java/.../domain/`: Entidades e objetos de valor.
- `src/main/java/.../producer/`: Lógica de envio de mensagens SQS.
- `src/main/java/.../listener/`: Lógica de consumo de mensagens SQS.
- `src/main/java/.../facade/`: Abstrações para S3, DynamoDB e SNS.
- `src/main/java/.../service/`: Lógica de negócio, onde os componentes são orquestrados.
