package edu.ban7.bsd_24_26_eval.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String email;

    @JsonIgnore
    private String password;

    private Boolean admin = false;

    @ManyToMany(mappedBy = "participants")
    @JsonIgnore
    private List<Session> sessions;

    @OneToMany(mappedBy = "appUser")
    @JsonIgnore
    private List<Reponse> reponses;
}
