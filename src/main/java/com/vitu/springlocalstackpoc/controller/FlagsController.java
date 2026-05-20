package com.vitu.springlocalstackpoc.controller;

import com.vitu.springlocalstackpoc.domain.FlagsRequest;
import com.vitu.springlocalstackpoc.service.FlagsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/v1/flags")
@RequiredArgsConstructor
public class FlagsController {

    private final FlagsService flagsService;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void processar(@RequestBody FlagsRequest request) {
        log.info("Recebida requisição de flags: {}", request);
        flagsService.processarFlags(request);
    }
}
