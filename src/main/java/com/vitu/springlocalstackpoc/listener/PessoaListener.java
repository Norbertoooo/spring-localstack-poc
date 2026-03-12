package com.vitu.springlocalstackpoc.listener;

import com.vitu.springlocalstackpoc.domain.PessoaEntity;
import com.vitu.springlocalstackpoc.facade.DynamoDbFacade;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class PessoaListener {

    private final ObjectMapper objectMapper;
    private final DynamoDbFacade dynamoDbFacade;

    @Value( "${sqs.queue.pessoa.name}")
    private String pessoafila;

    @Value( "${sqs.queue.pessoa.cadastrada.name}")
    private String pessoaCadastradaFila;

    @SqsListener(value = "${sqs.queue.pessoa.name}")
    public void pessoaListener(String mensagem) {
        log.info("Mensagem recebida: {}", mensagem);

        PessoaEntity pessoaEntity = null;
        try {
            pessoaEntity = objectMapper.readValue(mensagem, PessoaEntity.class);

        } catch (Exception e) {
            log.error("Erro ao converter mensagem: {}", e.getMessage(), e);
        }

        PessoaEntity pessoa = dynamoDbFacade.salvar(pessoaEntity);
        log.info("Pessoa salva: {}", pessoa);
    }

    @SqsListener(value = "${sqs.queue.pessoa.cadastrada.name}")
    public void pessoaCadastradaListener(String mensagem) {
        log.info("Mensagem recebida na fila {} - mensagem {}", pessoaCadastradaFila, mensagem);
    }
}
