package com.vitu.springlocalstackpoc.facade;

import io.awspring.cloud.sns.core.SnsTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SnsFacade {

    private final SnsTemplate snsTemplate;

    public void enviarNotificacao(String topico, Object mensagem, String assunto) {
        log.info("Enviando notificação - topico: {} - mensagem: {} - assunto: {}", topico, mensagem, assunto);
        snsTemplate.sendNotification(topico, mensagem, assunto);
    }
}
