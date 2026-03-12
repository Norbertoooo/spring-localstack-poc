package com.vitu.springlocalstackpoc.controller;

import com.vitu.springlocalstackpoc.domain.Pessoa;
import com.vitu.springlocalstackpoc.domain.PessoaEntity;
import com.vitu.springlocalstackpoc.service.PessoaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1/pessoas")
@RequiredArgsConstructor
public class PessoaController {

    private final PessoaService pessoaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PessoaEntity cadastrar(@RequestBody Pessoa pessoa) {
        log.info("Cadastrando pessoa: {}", pessoa);
        return pessoaService.cadastrar(pessoa);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<PessoaEntity> buscarTodos() {
        log.info("Buscando todos os registros de pessoas");
        return pessoaService.buscarTodos();
    }
}
