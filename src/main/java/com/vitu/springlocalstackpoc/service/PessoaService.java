package com.vitu.springlocalstackpoc.service;

import com.vitu.springlocalstackpoc.domain.Pessoa;
import com.vitu.springlocalstackpoc.domain.PessoaEntity;
import com.vitu.springlocalstackpoc.facade.DynamoDbFacade;
import com.vitu.springlocalstackpoc.facade.SnsFacade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PessoaService {

    private static final String ASSUNTO = "pessoa-cadastrada-sucesso";

    @Value( "${sns_pessoa_topic_arn}")
    private String pessoaCadastradaTopicoArn;

    private final DynamoDbFacade dynamoDbFacade;
    private final SnsFacade snsFacade;

    public PessoaEntity cadastrar(Pessoa pessoa) {
        log.info("Cadastrando pessoa: {}", pessoa);
        
        PessoaEntity pessoaEntity = PessoaEntity.builder()
                .pessoaId(UUID.randomUUID().toString())
                .nome(pessoa.nome())
                .email(pessoa.email())
                .telefone(pessoa.telefone())
                .build();
        PessoaEntity pessoaSalva = dynamoDbFacade.salvar(pessoaEntity);
        snsFacade.enviarNotificacao(pessoaCadastradaTopicoArn, pessoaSalva, ASSUNTO);
        return pessoaSalva;
    }

    public List<PessoaEntity> buscarTodos() {
        return dynamoDbFacade.buscarTodos();
    }
}
