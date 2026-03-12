package com.vitu.springlocalstackpoc.producer;

import com.github.javafaker.Faker;
import com.github.javafaker.Name;
import com.vitu.springlocalstackpoc.domain.PessoaEntity;
import io.awspring.cloud.sqs.operations.SendResult;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PessoaProducer {

    private final SqsTemplate sqsTemplate;
    private final ObjectMapper objectMapper;
    private final Faker faker = new Faker();

    @Value("${sqs.queue.pessoa.name}")
    private String fila;

    @Value("${producer.pessoa.ativado}")
    private Boolean flag;

    @Scheduled(fixedDelay = 20000)
    public void enviarPessoa() {
        if (flag) {
            Name nome = faker.name();

            PessoaEntity pessoa = PessoaEntity.builder()
                    .pessoaId(UUID.randomUUID().toString())
                    .nome(nome.fullName())
                    .email(nome.firstName().concat("@gmail.com"))
                    .telefone(faker.phoneNumber().phoneNumber())
                    .build();

            SendResult<String> send = sqsTemplate.send(fila, objectMapper.writeValueAsString(pessoa));
            log.info("Mensagem enviada: {}", send);
        }

    }
}
