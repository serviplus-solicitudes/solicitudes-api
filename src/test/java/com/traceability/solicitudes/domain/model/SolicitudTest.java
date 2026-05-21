package com.traceability.solicitudes.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.traceability.solicitudes.domain.exception.DomainException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class SolicitudTest {

    @Test
    void should_create_valid_solicitud_when_all_arguments_are_correct() {
        // Arrange
        String id = "sol-123";
        String userId = "usr-456";
        String description = "Solicitud de prueba";
        BigDecimal amount = new BigDecimal("1500.50");

        // Act
        Solicitud solicitud = new Solicitud(id, userId, description, amount, SolicitudState.CREADA, null, null);

        // Assert
        assertThat(solicitud.getId()).isEqualTo(id);
        assertThat(solicitud.getUsuarioId()).isEqualTo(userId);
        assertThat(solicitud.getDescripcion()).isEqualTo(description);
        assertThat(solicitud.getMonto()).isEqualTo(amount);
        assertThat(solicitud.getEstado()).isEqualTo(SolicitudState.CREADA);
        assertThat(solicitud.getFechaCreacion()).isNotNull();
        assertThat(solicitud.getFechaActualizacion()).isNotNull();
    }

    @Test
    void should_fail_to_create_solicitud_when_id_is_empty_or_null() {
        // Arrange & Act & Assert (AAA)
        assertThatThrownBy(() -> new Solicitud(null, "usr-456", "Desc", BigDecimal.TEN, SolicitudState.CREADA, null, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("El ID de la solicitud no puede estar vacio");

        assertThatThrownBy(() -> new Solicitud("  ", "usr-456", "Desc", BigDecimal.TEN, SolicitudState.CREADA, null, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("El ID de la solicitud no puede estar vacio");
    }

    @Test
    void should_fail_to_create_solicitud_when_usuarioId_is_empty_or_null() {
        // Arrange & Act & Assert (AAA)
        assertThatThrownBy(() -> new Solicitud("sol-123", null, "Desc", BigDecimal.TEN, SolicitudState.CREADA, null, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("El ID de usuario no puede estar vacio");

        assertThatThrownBy(() -> new Solicitud("sol-123", "   ", "Desc", BigDecimal.TEN, SolicitudState.CREADA, null, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("El ID de usuario no puede estar vacio");
    }

    @Test
    void should_fail_to_create_solicitud_when_descripcion_is_empty_or_null() {
        // Arrange & Act & Assert (AAA)
        assertThatThrownBy(() -> new Solicitud("sol-123", "usr-456", null, BigDecimal.TEN, SolicitudState.CREADA, null, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("La descripcion no puede estar vacia");

        assertThatThrownBy(() -> new Solicitud("sol-123", "usr-456", "   ", BigDecimal.TEN, SolicitudState.CREADA, null, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("La descripcion no puede estar vacia");
    }

    @Test
    void should_fail_to_create_solicitud_when_amount_is_negative() {
        // Arrange & Act & Assert (AAA)
        assertThatThrownBy(() -> new Solicitud("sol-123", "usr-456", "Desc", new BigDecimal("-5.00"), SolicitudState.CREADA, null, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("El monto no puede ser negativo");
    }

    @Test
    void should_transition_to_in_progress_when_state_is_creada() {
        // Arrange
        Solicitud solicitud = new Solicitud("sol-123", "usr-456", "Desc", BigDecimal.TEN, SolicitudState.CREADA, null, null);

        // Act
        Solicitud actualizada = solicitud.iniciarProcesamiento();

        // Assert
        assertThat(actualizada.getEstado()).isEqualTo(SolicitudState.EN_PROCESO);
        assertThat(actualizada.getFechaActualizacion()).isAfterOrEqualTo(solicitud.getFechaActualizacion());
    }

    @Test
    void should_fail_transition_to_in_progress_when_state_is_already_finished() {
        // Arrange
        Solicitud solicitud = new Solicitud("sol-123", "usr-456", "Desc", BigDecimal.TEN, SolicitudState.APROBADA, null, null);

        // Act & Assert
        assertThatThrownBy(solicitud::iniciarProcesamiento)
                .isInstanceOf(DomainException.class)
                .hasMessage("Solo se pueden procesar solicitudes en estado CREADA");
    }

    @Test
    void should_approve_solicitud_when_state_is_en_proceso() {
        // Arrange
        Solicitud solicitud = new Solicitud("sol-123", "usr-456", "Desc", BigDecimal.TEN, SolicitudState.EN_PROCESO, null, null);

        // Act
        Solicitud aprobada = solicitud.aprobar();

        // Assert
        assertThat(aprobada.getEstado()).isEqualTo(SolicitudState.APROBADA);
    }

    @Test
    void should_fail_approval_when_state_is_not_en_proceso() {
        // Arrange
        Solicitud solicitud = new Solicitud("sol-123", "usr-456", "Desc", BigDecimal.TEN, SolicitudState.CREADA, null, null);

        // Act & Assert
        assertThatThrownBy(solicitud::aprobar)
                .isInstanceOf(DomainException.class)
                .hasMessage("Solo se pueden aprobar solicitudes que estén EN_PROCESO");
    }

    @Test
    void should_reject_solicitud_when_state_is_creada_or_en_proceso() {
        // Arrange
        Solicitud solicitudCreada = new Solicitud("sol-123", "usr-456", "Desc", BigDecimal.TEN, SolicitudState.CREADA, null, null);
        Solicitud solicitudEnProceso = new Solicitud("sol-123", "usr-456", "Desc", BigDecimal.TEN, SolicitudState.EN_PROCESO, null, null);

        // Act
        Solicitud rechazada1 = solicitudCreada.rechazar();
        Solicitud rechazada2 = solicitudEnProceso.rechazar();

        // Assert
        assertThat(rechazada1.getEstado()).isEqualTo(SolicitudState.RECHAZADA);
        assertThat(rechazada2.getEstado()).isEqualTo(SolicitudState.RECHAZADA);
    }

    @Test
    void should_fail_rejection_when_state_is_already_approved() {
        // Arrange
        Solicitud solicitud = new Solicitud("sol-123", "usr-456", "Desc", BigDecimal.TEN, SolicitudState.APROBADA, null, null);

        // Act & Assert
        assertThatThrownBy(solicitud::rechazar)
                .isInstanceOf(DomainException.class)
                .hasMessage("No se puede rechazar una solicitud que ya está finalizada");
    }
}
