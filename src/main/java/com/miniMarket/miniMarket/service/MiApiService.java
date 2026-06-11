package com.miniMarket.miniMarket.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class MiApiService {

    @Value("${miapi.token}")
    private String token;

    private final RestTemplate restTemplate =
            new RestTemplate();

    public String consultarDni(String dni){

        String url =
                "https://miapi.cloud/v1/dni/" + dni;

        HttpHeaders headers =
                new HttpHeaders();

        headers.setBearerAuth(token);

        HttpEntity<Void> entity =
                new HttpEntity<>(headers);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        entity,
                        String.class
                );

        return response.getBody();
    }

    public String consultarRuc(String ruc){

        String url =
                "https://miapi.cloud/v1/ruc/" + ruc;

        HttpHeaders headers =
                new HttpHeaders();

        headers.setBearerAuth(token);

        HttpEntity<Void> entity =
                new HttpEntity<>(headers);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        entity,
                        String.class
                );

        return response.getBody();
    }
}