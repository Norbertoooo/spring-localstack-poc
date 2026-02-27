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