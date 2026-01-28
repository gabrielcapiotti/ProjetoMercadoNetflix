package com.projetonetflixmercados.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para requisições de atualização de Comentário.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateComentarioRequest {

    @NotBlank(message = "Texto do comentário não pode estar vazio")
    @Size(min = 2, max = 1000, message = "Texto deve ter entre 2 e 1000 caracteres")
    @Schema(description = "Texto do comentário atualizado", example = "Excelente atendimento!")
    private String texto;
}
