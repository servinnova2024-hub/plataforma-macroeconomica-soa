
package com.plataforma.backend.controller;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plataforma.backend.service.PbiService;

@RestController
public class PbiController {

    private final PbiService pbiService;

    public PbiController(PbiService pbiService) {
        this.pbiService = pbiService;
    }

    @GetMapping(
        value = "/api/bcrp/pbi",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> consultarPbi()
            throws IOException, InterruptedException {

        String datos = pbiService.consultarPbi();

        return ResponseEntity.ok(datos);
    }
}
