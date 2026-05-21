package com.traceability.solicitudes.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudRequestDTO {

    @NotBlank(message = "El campo usuarioId no puede estar vacio")
    private String usuarioId;

    @NotBlank(message = "La descripcion no puede estar vacia")
    private String descripcion;

    @NotNull(message = "El monto no puede ser nulo")
    @PositiveOrZero(message = "El monto debe ser positivo o cero")
    private BigDecimal monto;
}
