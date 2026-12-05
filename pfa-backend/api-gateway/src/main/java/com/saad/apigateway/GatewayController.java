package com.saad.apigateway;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;


import java.util.Collections;

/**
 * Thin reverse proxy: forwards /api/auth/** to the auth service.
 * Keeps the gateway dependency-free (no Spring Cloud version hell).
 */
@RestController
@RequestMapping("/api/auth")
public class GatewayController {

    private final RestTemplate rest = new RestTemplate(new JdkClientHttpRequestFactory());
    private final String authUrl;

    public GatewayController(@Value("${app.auth-service-url}") String authUrl) {
        this.authUrl = authUrl;
    }

    @RequestMapping("/{*path}")
    public ResponseEntity<?> proxy(HttpServletRequest request,
                                   @PathVariable String path,
                                   @RequestHeader HttpHeaders headers,
                                   @RequestBody(required = false) byte[] body) {
        String url = authUrl + "/auth/" + path.replaceFirst("^/", "");
        if (request.getQueryString() != null) {
            url += "?" + request.getQueryString();
        }
        HttpMethod method = HttpMethod.valueOf(request.getMethod());

        HttpHeaders fwdHeaders = new HttpHeaders();
        headers.forEach((k, v) -> {
            if (!"host".equalsIgnoreCase(k)) {
                fwdHeaders.put(k, v);
            }
        });

        HttpEntity<byte[]> requestEntity = new HttpEntity<>(body, fwdHeaders);
        try {
            ResponseEntity<byte[]> response = rest.exchange(url, method, requestEntity, byte[].class);
            HttpHeaders responseHeaders = new HttpHeaders();
            response.getHeaders().forEach((k, v) -> {
                if (!"content-length".equalsIgnoreCase(k)
                        && !"transfer-encoding".equalsIgnoreCase(k)) {
                    responseHeaders.put(k, v);
                }
            });
            return new ResponseEntity<>(response.getBody(), responseHeaders, response.getStatusCode());
        } catch (HttpStatusCodeException e) {
            HttpHeaders responseHeaders = new HttpHeaders();
            e.getResponseHeaders().forEach((k, v) -> {
                if (!"content-length".equalsIgnoreCase(k)
                        && !"transfer-encoding".equalsIgnoreCase(k)) {
                    responseHeaders.put(k, v);
                }
            });
            return new ResponseEntity<>(e.getResponseBodyAsByteArray(), responseHeaders, e.getStatusCode());
        } catch (Exception e) {
            return ResponseEntity.status(502).body("Gateway unavailable");
        }
    }
}
