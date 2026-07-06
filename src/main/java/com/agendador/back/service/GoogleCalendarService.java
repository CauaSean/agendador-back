package com.agendador.back.service;

import com.agendador.back.repository.ConfigRepository;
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
    private ConfigRepository configRepository;

    @Value("${google.client.secret}")
    private String CLIENT_SECRET;

    private final String CLIENT_ID = "289288652429-3vplpt2mduqmmgnb3291b3468d5lo4oh.apps.googleusercontent.com";
    private final String REDIRECT_URI = "https://agendador-back.onrender.com/api/google/callback";
    private final String GOOGLE_TOKEN_URL = "https://oauth2.googleapis.com/token";

    public void processarCallbackDoGoogle(String code, String emailUsuario) {
        RestTemplate restTemplate = new RestTemplate();

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("code", code);
        params.add("client_id", CLIENT_ID);
        params.add("client_secret", CLIENT_SECRET);
        params.add("redirect_uri", REDIRECT_URI);
        params.add("grant_type", "authorization_code");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(GOOGLE_TOKEN_URL, request, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                String refreshToken = (String) body.get("refresh_token");

                if (refreshToken != null) {
                    System.out.println("Salvando credenciais da psicóloga na tabela de configurações: " + emailUsuario);

                    configRepository.salvarOuAtualizarToken(emailUsuario, refreshToken);

                    System.out.println("Sucesso! Token da dona da agenda persistido na tabela de configurações.");

                } else {
                    System.out.println("Aviso: Google não retornou refresh_token. A conta " + emailUsuario + " já estava vinculada.");
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao trocar o código de autorização pelos tokens do Google: " + e.getMessage(), e);
        }
    }
}