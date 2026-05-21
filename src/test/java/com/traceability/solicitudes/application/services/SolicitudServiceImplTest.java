package com.traceability.solicitudes.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.traceability.solicitudes.application.ports.out.SolicitudRepositoryPort;
import com.traceability.solicitudes.domain.exception.DomainException;
import com.traceability.solicitudes.domain.model.Solicitud;
import com.traceability.solicitudes.domain.model.SolicitudState;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SolicitudServiceImplTest {

    @Mock
    private SolicitudRepositoryPort repositoryPort;

    private SolicitudServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new SolicitudServiceImpl(repositoryPort);
    }

    @Test
    void should_create_solicitud_successfully() {
        // Arrange
        String userId = "usr-123";
        String desc = "Laptop purchase";
        BigDecimal amount = new BigDecimal("899.99");
        
        Solicitud expected = Solicitud.builder()
                .id("sol-guid")
                .usuarioId(userId)
                .descripcion(desc)
                .monto(amount)
                .estado(SolicitudState.CREADA)
                .build();

        when(repositoryPort.guardar(any(Solicitud.class))).thenReturn(expected);

        // Act
        Solicitud result = service.crearSolicitud(userId, desc, amount);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("sol-guid");
        assertThat(result.getEstado()).isEqualTo(SolicitudState.CREADA);
        verify(repositoryPort, times(1)).guardar(any(Solicitud.class));
    }

    @Test
    void should_retrieve_solicitud_by_id_successfully() {
        // Arrange
        String id = "sol-guid";
        Solicitud expected = Solicitud.builder()
                .id(id)
                .usuarioId("user")
                .descripcion("desc")
                .monto(BigDecimal.TEN)
                .estado(SolicitudState.CREADA)
                .build();

        when(repositoryPort.buscarPorId(id)).thenReturn(Optional.of(expected));

        // Act
        Optional<Solicitud> result = service.obtenerSolicitudPorId(id);

        // Assert
        assertThat(result).isPresent().contains(expected);
        verify(repositoryPort, times(1)).buscarPorId(id);
    }

    @Test
    void should_list_solicitudes_paginated() {
        // Arrange
        List<Solicitud> expectedList = List.of(
                Solicitud.builder().id("1").usuarioId("u").descripcion("d").monto(BigDecimal.ONE).estado(SolicitudState.CREADA).build()
        );
        when(repositoryPort.buscarTodos(0, 10)).thenReturn(expectedList);

        // Act
        List<Solicitud> result = service.listarSolicitudes(0, 10);

        // Assert
        assertThat(result).hasSize(1).isEqualTo(expectedList);
        verify(repositoryPort, times(1)).buscarTodos(0, 10);
    }

    @Test
    void should_change_status_to_en_proceso_successfully() {
        // Arrange
        String id = "sol-123";
        Solicitud original = new Solicitud(id, "u", "d", BigDecimal.TEN, SolicitudState.CREADA, null, null);
        when(repositoryPort.buscarPorId(id)).thenReturn(Optional.of(original));
        when(repositoryPort.guardar(any(Solicitud.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Solicitud result = service.cambiarEstado(id, SolicitudState.EN_PROCESO);

        // Assert
        assertThat(result.getEstado()).isEqualTo(SolicitudState.EN_PROCESO);
        verify(repositoryPort, times(1)).buscarPorId(id);
        verify(repositoryPort, times(1)).guardar(any(Solicitud.class));
    }

    @Test
    void should_change_status_to_aprobada_successfully() {
        // Arrange
        String id = "sol-123";
        Solicitud original = new Solicitud(id, "u", "d", BigDecimal.TEN, SolicitudState.EN_PROCESO, null, null);
        when(repositoryPort.buscarPorId(id)).thenReturn(Optional.of(original));
        when(repositoryPort.guardar(any(Solicitud.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Solicitud result = service.cambiarEstado(id, SolicitudState.APROBADA);

        // Assert
        assertThat(result.getEstado()).isEqualTo(SolicitudState.APROBADA);
    }

    @Test
    void should_change_status_to_rechazada_successfully() {
        // Arrange
        String id = "sol-123";
        Solicitud original = new Solicitud(id, "u", "d", BigDecimal.TEN, SolicitudState.CREADA, null, null);
        when(repositoryPort.buscarPorId(id)).thenReturn(Optional.of(original));
        when(repositoryPort.guardar(any(Solicitud.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Solicitud result = service.cambiarEstado(id, SolicitudState.RECHAZADA);

        // Assert
        assertThat(result.getEstado()).isEqualTo(SolicitudState.RECHAZADA);
    }

    @Test
    void should_fail_to_change_status_when_solicitud_does_not_exist() {
        // Arrange
        String id = "sol-missing";
        when(repositoryPort.buscarPorId(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> service.cambiarEstado(id, SolicitudState.EN_PROCESO))
                .isInstanceOf(DomainException.class)
                .hasMessage("La solicitud con ID sol-missing no existe");
    }

    @Test
    void should_fail_to_change_status_to_invalid_state() {
        // Arrange
        String id = "sol-123";
        Solicitud original = new Solicitud(id, "u", "d", BigDecimal.TEN, SolicitudState.CREADA, null, null);
        when(repositoryPort.buscarPorId(id)).thenReturn(Optional.of(original));

        // Act & Assert
        assertThatThrownBy(() -> service.cambiarEstado(id, SolicitudState.APROBADA))
                .isInstanceOf(DomainException.class);
    }
}
