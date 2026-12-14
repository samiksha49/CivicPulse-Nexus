package com.civicpulse.welfare.client;

import com.civicpulse.welfare.dto.CitizenDto;
import com.civicpulse.welfare.exception.BusinessRuleException;
import com.civicpulse.welfare.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CitizenClient {
    private final RestClient rest;

    public CitizenClient(@Value("${services.citizen-url}") String baseUrl, RestClient.Builder builder) {
        this.rest = builder.baseUrl(baseUrl).build();
    }

    public CitizenDto getCitizen(Long citizenId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String token = authentication instanceof JwtAuthenticationToken jwt ? jwt.getToken().getTokenValue() : null;
        try {
            return rest.get().uri("/api/citizens/{id}", citizenId)
                .headers(headers -> {
                    if (token != null && !token.isBlank()) headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
                })
                .retrieve().body(CitizenDto.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new NotFoundException("Citizen " + citizenId + " not found");
        } catch (RestClientException ex) {
            throw new BusinessRuleException("Citizen Service unavailable or returned an invalid response; try again later");
        }
    }
}
