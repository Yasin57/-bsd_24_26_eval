package edu.ban7.bsd_24_26_eval.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ClassementDTO {
    private String email;
    private Integer score; // score = somme des écarts (plus c'est bas, mieux c'est)
    private Integer rang;
}
