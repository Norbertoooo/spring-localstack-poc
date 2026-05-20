package com.vitu.springlocalstackpoc.service;

import com.vitu.springlocalstackpoc.domain.FlagResponse;
import com.vitu.springlocalstackpoc.domain.FlagRule;
import com.vitu.springlocalstackpoc.domain.FlagsRequest;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlagsService {

    private final SqsTemplate sqsTemplate;

    @Value("${sqs.queue.flags.name}")
    private String fila;

    public void processarFlags(FlagsRequest request) {
        log.info("Processando flags: {}", request);

        Arrays.stream(FlagRule.values())
                .filter(rule -> rule.getRegra().test(request))
                .forEach(rule -> enviarMensagem(rule.getNome()));

        /*
        if ("casa".equalsIgnoreCase(request.getTipoMoradia())) {
            enviarMensagem("tipoMoradia");
        }

        if ("maceio".equalsIgnoreCase(request.getCidade())) {
            enviarMensagem("cidade");
        }

        if ("sim".equalsIgnoreCase(request.getPossuiCarro())) {
            enviarMensagem("possuiCarro");
        }

        if ("superior".equalsIgnoreCase(request.getEscolaridade())) {
            enviarMensagem("escolaridade");
        }

        if ("nao".equalsIgnoreCase(request.getTemFilhos())) {
            enviarMensagem("temFilhos");
        }

        if ("alagoas".equalsIgnoreCase(request.getEstado())) {
            enviarMensagem("estado");
        }

        if ("brasileira".equalsIgnoreCase(request.getNacionalidade())) {
            enviarMensagem("nacionalidade");
        }

        if ("desenvolvedor".equalsIgnoreCase(request.getProfissao())) {
            enviarMensagem("profissao");
        }

        try {
            if (request.getRendaMensal() != null && Double.parseDouble(request.getRendaMensal()) > 5000) {
                enviarMensagem("rendaMensal");
            }
        } catch (NumberFormatException e) {
            log.warn("Falha ao processar renda mensal: valor inválido {}", request.getRendaMensal());
        }
        */
    }

    private void enviarMensagem(String nome) {
        FlagResponse flagResponse = FlagResponse.builder()
                .id(UUID.randomUUID().toString())
                .nome(nome)
                .build();

        log.info("Enviando mensagem para a fila {} para a flag: {}", fila, flagResponse);
        sqsTemplate.send(fila, flagResponse);
    }
}
