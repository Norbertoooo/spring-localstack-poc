package com.vitu.springlocalstackpoc.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.function.Predicate;

@Getter
@RequiredArgsConstructor
public enum FlagRule {
    TIPO_MORADIA("tipoMoradia", request -> "casa".equalsIgnoreCase(request.getTipoMoradia())),
    CIDADE("cidade", request -> "maceio".equalsIgnoreCase(request.getCidade())),
    POSSUI_CARRO("possuiCarro", request -> "sim".equalsIgnoreCase(request.getPossuiCarro())),
    ESCOLARIDADE("escolaridade", request -> "superior".equalsIgnoreCase(request.getEscolaridade())),
    TEM_FILHOS("temFilhos", request -> "nao".equalsIgnoreCase(request.getTemFilhos())),
    ESTADO("estado", request -> "alagoas".equalsIgnoreCase(request.getEstado())),
    NACIONALIDADE("nacionalidade", request -> "brasileira".equalsIgnoreCase(request.getNacionalidade())),
    PROFISSAO("profissao", request -> "desenvolvedor".equalsIgnoreCase(request.getProfissao())),
    RENDA_MENSAL("rendaMensal", request -> {
        try {
            return request.getRendaMensal() != null && Double.parseDouble(request.getRendaMensal()) > 5000;
        } catch (NumberFormatException e) {
            return false;
        }
    });

    private final String nome;
    private final Predicate<FlagsRequest> regra;
}
