package org.task1.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponse {
    private String token;
    private String type = "Bearer";
    private String username;

    public TokenResponse(String token, String username) {
        this.token = token;
        this.username = username;
    }
}
