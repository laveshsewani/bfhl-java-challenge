package com.bfhl.hiring.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RegistrationResponse {
    private String webhookUrl;
    private String accessToken;
}
