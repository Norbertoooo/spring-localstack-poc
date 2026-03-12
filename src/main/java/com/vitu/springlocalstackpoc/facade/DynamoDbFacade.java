package com.vitu.springlocalstackpoc.facade;

import com.vitu.springlocalstackpoc.domain.Pessoa;
import com.vitu.springlocalstackpoc.domain.PessoaEntity;
import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DynamoDbFacade {

    private final DynamoDbTemplate dynamoDbTemplate;

    public PessoaEntity salvar(PessoaEntity pessoa) {
        log.info("Salvando pessoa: {}", pessoa);
        return dynamoDbTemplate.save(pessoa);
    }

    public void buscarPorNome(String nome) {
        dynamoDbTemplate.query(QueryEnhancedRequest.builder().select(nome).build(), Pessoa.class);
    }
    
    public List<PessoaEntity> buscarTodos() {
        return dynamoDbTemplate.scanAll(PessoaEntity.class).items().stream().toList();
    }
}
