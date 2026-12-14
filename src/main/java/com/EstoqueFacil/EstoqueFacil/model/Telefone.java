package com.EstoqueFacil.EstoqueFacil.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table (name="telefone")
public class Telefone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idTelefone;

    @Column(name="telefone", nullable = false, length = 11)
    @NotBlank(message = "É necessário pôr o seu telefone.")
    private String telefone;


    @Column(name="tipo", nullable = false, length = 45)
    @NotBlank(message="É necessário preencher o tipo do telefone.")
    private String tipoTelefone;


    public void setTelefone(String telefone) {
        // Apenas normaliza (mantém só dígitos). A validação de formato/DDD fica nos services.
        this.telefone = (telefone == null) ? null : telefone.replaceAll("[^0-9]", "");
    }


}
