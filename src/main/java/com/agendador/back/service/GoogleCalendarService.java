package com.agendador.back.service;

import com.agendador.back.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import java.util.Map;

@Service
public class GoogleCalendarService {

    @Autowired
    private PatientRepository patientRepository;

    @Value("${google.client.secret}")
    private String CLIENT_SECRET;

    private final String CLIENT_ID = "289288652429-3vplpt2mduqmmgnb3291b3468d5lo4oh.apps.googleusercontent.com";
    private final String REDIRECT_URI = "https://agendador-back.onrender.com/api/google/callback";
    private final String GOOGLE_TOKEN_URL = "https://oauth2.googleapis.com/token";

    public void processarCallbackDoGoogle(String code, String emailUsuario) {
        RestTemplate restTemplate = new RestTemplate();

        // 1. Prepara os parâmetros x-www-form-urlencoded exigidos pelo Google
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("code", code);
        params.add("client_id", CLIENT_ID);
        params.add("client_secret", CLIENT_SECRET); // Usará o valor injetado pelo Spring
        params.add("redirect_uri", REDIRECT_URI);
        params.add("grant_type", "authorization_code");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        try {
            // 2. Faz o POST síncrono para os servidores do Google
            ResponseEntity<Map> response = restTemplate.postForEntity(GOOGLE_TOKEN_URL, request, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();

                // 3. Captura o Refresh Token da resposta JSON
                String refreshToken = (String) body.get("refresh_token");

                if (refreshToken != null) {

                    // 3. SALVAMENTO REAL NO BANCO DE DADOS (SUPABASE/POSTGRES)
                    System.out.println("Atualizando token do paciente no Supabase para o e-mail: " + emailUsuario);

                    // Executa o UPDATE usando a query otimizada do seu PatientRepository
                    int linhasAfetadas = patientRepository.atualizarGoogleRefreshToken(emailUsuario, refreshToken);

                    if (linhasAfetadas > 0) {
                        System.out.println("Sucesso! Refresh Token guardado com sucesso para: " + emailUsuario);
                    } else {
                        System.out.println("Aviso: O e-mail " + emailUsuario + " não foi encontrado na tabela patients. Insira o registro do paciente antes de autenticar.");
                    }

                } else {
                    // Importante: O Google só manda o refresh_token se for a PRIMEIRA vez que o usuário clica na tela de consentimento.
                    // Se testar de novo sem desconectar, ele vem null.
                    System.out.println("Aviso: Google não retornou refresh_token. O usuário já estava vinculado anteriormente.");
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao trocar o código de autorização pelos tokens do Google: " + e.getMessage(), e);
        }
    }
}