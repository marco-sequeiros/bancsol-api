package com.finanzas.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    @Schema(example = "1")
    private Long userId;

    @Schema(example = "Alan Brito")
    private String name;

    @Schema(example = "2026-12-01", description = "Fecha de registro asignada")
    private LocalDate createDate;
}
