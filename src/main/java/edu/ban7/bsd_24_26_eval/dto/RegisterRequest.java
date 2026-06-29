package edu.ban7.bsd_24_26_eval.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String email;
    private String password;
    private Boolean admin = false;
}
