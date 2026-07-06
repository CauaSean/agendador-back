package com.agendador.back.controller;

import com.agendador.back.service.GoogleCalendarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.net.URI;

@RestController
@RequestMapping("/api/google")
@CrossOrigin(origins = "https://lucianepsico.vercel.app")
public class GoogleCalendarController {

    @Autowired
    private GoogleCalendarService googleCalendarService;

    @GetMapping("/callback")
    public ResponseEntity<Void> googleCallback(@RequestParam(value = "code", required = false) String code,
                                               @RequestParam(value = "state", required = false) String state) {
        // Substitua pela URL real do seu Front-end (ex: no Vercel ou localhost se for testar local)
        String URL_FRONTEND = "https://lucianepsico.vercel.app";

        if (code == null) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(URL_FRONTEND + "/erro-autenticacao"))
                    .build();
        }

        try {
            // Chama a googleCalendarService para fazer a troca do código pelo Refresh Token
            this.googleCalendarService.processarCallbackDoGoogle(code, state);

            // Redireciona de volta para o Dashboard do seu Front-end com sucesso
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(URL_FRONTEND + "/dashboard?sucesso=true"))
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            // Em caso de erro pesado, redireciona o front avisando sobre a falha
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(URL_FRONTEND + "/dashboard?sucesso=false"))
                    .build();
        }
    }
}