package com.vitu.springlocalstackpoc.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlagsRequest {
    private String tipoMoradia;
    private String possuiCarro;
    private String estadoCivil;
    private String escolaridade;
    private String profissao;
    private String rendaMensal;
    private String cidade;
    private String estado;
    private String nacionalidade;
    private String temFilhos;
}
