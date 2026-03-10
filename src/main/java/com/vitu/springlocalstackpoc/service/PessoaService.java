package com.vitu.springlocalstackpoc.service;

import com.vitu.springlocalstackpoc.domain.Pessoa;
import com.vitu.springlocalstackpoc.domain.PessoaEntity;
import com.vitu.springlocalstackpoc.facade.DynamoDbFacade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PessoaService {

    private final DynamoDbFacade dynamoDbFacade;

    public PessoaEntity cadastrar(Pessoa pessoa) {
        log.info("Cadastrando pessoa: {}", pessoa);
        
        PessoaEntity pessoaEntity = PessoaEntity.builder()
                .pessoaId(UUID.randomUUID().toString())
                .nome(pessoa.nome())
                .email(pessoa.email())
                .telefone(pessoa.telefone())
                .build();

        return dynamoDbFacade.salvar(pessoaEntity);
    }
}
