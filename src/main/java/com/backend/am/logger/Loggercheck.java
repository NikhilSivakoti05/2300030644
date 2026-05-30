package com.backend.am.logger;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class Loggercheck {
    private final RestClient client = RestClient.create();
    @Value("${evaluation.base-url}")
    private String baseUrl;
    @Value("${evaluation.email}")
private String  email;
@Value("${evaluation.name}")
    private String name;
    @Value("${evaluation.roll-no}")
    private String rollNo;
    @Value("${evaluation.access-code}")
    private  String accessCode;
@Value("${evaluation.client-id}")
private String clientId;
    @Value("${evaluation.client-secret}")
    private String clientSecret;


    private String token;


    public void log(String stack,String level,String packageName,String message) {
        try {
         String accessToken = getToken();
        if (accessToken.isBlank()) {
             return;
            }
 Map<String, String>body = Map.of(
                       "stack",stack,
                      "level",level,
                       "package",packageName,
                    "message",message
            );
    client.post()
                .uri(baseUrl+"/logs")
                       .header(HttpHeaders.AUTHORIZATION,"Bearer "+accessToken)
                     .body(body)
                     .retrieve()
                     .toBodilessEntity();
        } catch (Exception ignored) {
        }
    }
    private String getToken() {
        if (token!=null&&!token.isBlank()) {
            return token;
        }
 Map<String, String> body = Map.of(
                   "email",email,
                    "name",name,
                    "rollNo",rollNo,
                   "accessCode",accessCode,
                    "clientID",clientId,
                    "clientSecret",clientSecret
        );
 Map<?, ?> response = client.post()
                .uri(baseUrl+"/auth")
                 .body(body)
                .retrieve()
                .body(Map.class);

        if (response ==null) {
            return "";
        }
        Object accessToken = response.get("access_token");
            if (accessToken == null) {
            return "";
        }
           token = String.valueOf(accessToken);
        return token;
    }

}
