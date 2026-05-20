provider "aws" {
  region = "us-west-2"
  access_key = "test"
  secret_key = "test"

   endpoints {
      apigateway     = "http://localhost:4566"
      apigatewayv2   = "http://localhost:4566"
      cloudformation = "http://localhost:4566"
      cloudwatch     = "http://localhost:4566"
      dynamodb       = "http://localhost:4566"
      ec2            = "http://localhost:4566"
      es             = "http://localhost:4566"
      elasticache    = "http://localhost:4566"
      firehose       = "http://localhost:4566"
      iam            = "http://localhost:4566"
      kinesis        = "http://localhost:4566"
      lambda         = "http://localhost:4566"
      rds            = "http://localhost:4566"
      redshift       = "http://localhost:4566"
      route53        = "http://localhost:4566"
      s3             = "http://s3.localhost.localstack.cloud:4566"
      secretsmanager = "http://localhost:4566"
      ses            = "http://localhost:4566"
      sns            = "http://localhost:4566"
      sqs            = "http://localhost:4566"
      ssm            = "http://localhost:4566"
      stepfunctions  = "http://localhost:4566"
      sts            = "http://localhost:4566"
    }
}

resource "aws_s3_bucket" "test-bucket" {
  bucket = "my-bucket"
  force_destroy  = true
  tags = {
    Environment = "dev"
  }
}

resource "aws_s3_bucket" "arquivo-bucket" {
  bucket = "arquivo-bucket"
  force_destroy  = true
  tags = {
    Environment = "dev"
  }
}

resource "aws_sqs_queue" "pessoa_queue_dlq" {
  name                       = "pessoa-queue-dlq"
  message_retention_seconds  = 1209600  # 14 days

  tags = {
    Environment = "dev"
  }
}

resource "aws_sqs_queue" "pessoa_queue" {
  name                      = "pessoa-queue"
  delay_seconds             = 90
  max_message_size          = 2048
  message_retention_seconds = 86400
  receive_wait_time_seconds = 10
  redrive_policy = jsonencode({
    deadLetterTargetArn = aws_sqs_queue.pessoa_queue_dlq.arn
    maxReceiveCount     = 4
  })

  tags = {
    Environment = "dev"
  }
}

resource "aws_sqs_queue" "flags-queue" {
  name                      = "flags-queue"
  delay_seconds             = 90
  max_message_size          = 2048
  message_retention_seconds = 86400
  receive_wait_time_seconds = 10

  tags = {
    Environment = "dev"
  }
}

resource "aws_sqs_queue" "pessoa_cadastrada_fila" {
  name                      = "pessoa-cadastrada-fila"
  delay_seconds             = 90
  max_message_size          = 2048
  message_retention_seconds = 86400
  receive_wait_time_seconds = 10

  tags = {
    Environment = "dev"
  }
}

resource "aws_dynamodb_table" "pessoa_dynamodb" {
  name = "pessoa"
  billing_mode   = "PROVISIONED"
  read_capacity  = 20
  write_capacity = 20
  hash_key       = "pessoaId"

  attribute {
    name = "pessoaId"
    type = "S"
  }

  tags = {
    Environment = "dev"
  }
}

resource "aws_api_gateway_rest_api" "gateway_poc" {
  body = jsonencode({
    openapi = "3.0.1"
    info = {
      title   = "gateway-poc"
      version = "1.0"
    }

    paths = {
      "/pessoas" = {
        post = {
          requestBody = {
            required = true
            content = {
              "application/json" = {
                schema = {
                  type = "object"
                  properties = {
                    nome     = { type = "string" }
                    email    = { type = "string" }
                    telefone = { type = "string" }
                  }
                  required = ["nome", "email", "telefone"]
                }
              }
            }
          }
          responses = {
            "201" = {
              description = "Success"
              content = {
                "application/json" = {
                  schema = {
                    type = "object"
                    properties = {
                      pessoaId = { type = "string" }
                      nome     = { type = "string" }
                      email    = { type = "string" }
                      telefone = { type = "string" }
                    }
                  }
                }
              }
            }
          }
          x-amazon-apigateway-integration = {
            httpMethod           = "POST"
            payloadFormatVersion = "1.0"
            type                 = "HTTP_PROXY"
            uri                  = "http://host.docker.internal:8080/v1/pessoas"
          }
        }
      }
    }
  })

  name = "gateway-poc"

  endpoint_configuration {
    types = ["REGIONAL"]
  }
  tags = {
    Environment = "dev"
  }
}

resource "aws_api_gateway_deployment" "gateway_poc" {
  rest_api_id = aws_api_gateway_rest_api.gateway_poc.id

  triggers = {
    redeployment = sha1(jsonencode(aws_api_gateway_rest_api.gateway_poc.body))
  }

  lifecycle {
    create_before_destroy = true
  }
}

resource "aws_api_gateway_stage" "gateway_poc" {
  deployment_id = aws_api_gateway_deployment.gateway_poc.id
  rest_api_id   = aws_api_gateway_rest_api.gateway_poc.id
  stage_name    = "dev"

  tags = {
    Environment = "dev"
  }
}

resource "aws_sns_topic" "pessoa_cadastrada_topico" {
  name = "pessoa-cadastrada-topico"

  tags = {
    Environment = "dev"
  }
}

# assinatura do SNS para entregar na fila SQS
resource "aws_sns_topic_subscription" "assinatura_pessoa_sqs" {
  topic_arn = aws_sns_topic.pessoa_cadastrada_topico.arn
  protocol  = "sqs"
  endpoint  = aws_sqs_queue.pessoa_cadastrada_fila.arn
}

# permissão para o SNS enviar mensagens na fila
resource "aws_sqs_queue_policy" "pessoa_queue_policy" {
  queue_url = aws_sqs_queue.pessoa_cadastrada_fila.url

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Service = "sns.amazonaws.com" }
      Action    = "sqs:SendMessage"
      Resource  = aws_sqs_queue.pessoa_cadastrada_fila.arn
      Condition = {
        ArnEquals = {
          "aws:SourceArn" = aws_sns_topic.pessoa_cadastrada_topico.arn
        }
      }
    }]
  })
}

resource "aws_secretsmanager_secret" "pessoa_cadastrada_secret" {
  name = "pessoa-cadastrada-secret"
}

resource "aws_secretsmanager_secret_version" "pessoa_cadastrada_secrets" {
  secret_id = aws_secretsmanager_secret.pessoa_cadastrada_secret.id

  secret_string = jsonencode({
    sns_pessoa_topic_arn = aws_sns_topic.pessoa_cadastrada_topico.arn
  })
}