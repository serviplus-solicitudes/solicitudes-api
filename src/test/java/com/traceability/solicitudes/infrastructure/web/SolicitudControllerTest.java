package com.traceability.solicitudes.infrastructure.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.traceability.solicitudes.application.facade.SolicitudFacade;
import com.traceability.solicitudes.application.ports.in.SolicitudUseCase;
import com.traceability.solicitudes.domain.model.Solicitud;
import com.traceability.solicitudes.domain.model.SolicitudState;
import com.traceability.solicitudes.infrastructure.security.KeyProvider;
import com.traceability.solicitudes.infrastructure.web.dto.SolicitudRequestDTO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = SolicitudController.class)
class SolicitudControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SolicitudUseCase solicitudUseCase;

    @MockBean
    private SolicitudFacade solicitudFacade;

    @MockBean
    private KeyProvider keyProvider; // Mocks loading base64 keys on Spring Web config loading

    @Test
    @WithMockUser(username = "usr-123", roles = "CLIENT")
    void should_create_solicitud_successfully_with_valid_user() throws Exception {
        // Arrange
        SolicitudRequestDTO req = new SolicitudRequestDTO("usr-123", "Equipo nuevo", new BigDecimal("120.00"));
        Solicitud expected = new Solicitud("sol-id", "usr-123", "Equipo nuevo", new BigDecimal("120.00"), SolicitudState.CREADA, null, null);
        when(solicitudFacade.crearSolicitud("usr-123", "Equipo nuevo", new BigDecimal("120.00"))).thenReturn(expected);

        // Act & Assert
        mockMvc.perform(post("/api/v1/solicitudes")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("sol-id"))
                .andExpect(jsonPath("$.estado").value("CREADA"));
    }

    @Test
    @WithMockUser(username = "usr-123")
    void should_get_solicitud_by_id_successfully() throws Exception {
        // Arrange
        String id = "sol-123";
        Solicitud expected = new Solicitud(id, "usr-123", "Equipo", BigDecimal.TEN, SolicitudState.CREADA, null, null);
        when(solicitudUseCase.obtenerSolicitudPorId(id)).thenReturn(Optional.of(expected));

        // Act & Assert
        mockMvc.perform(get("/api/v1/solicitudes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.usuarioId").value("usr-123"));
    }

    @Test
    @WithMockUser(username = "usr-123")
    void should_return_404_when_solicitud_does_not_exist() throws Exception {
        // Arrange
        String id = "sol-missing";
        when(solicitudUseCase.obtenerSolicitudPorId(id)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/v1/solicitudes/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "usr-123", roles = "CLIENT")
    void should_fail_status_change_due_to_insufficient_role_permissions() throws Exception {
        // Act & Assert (Role CLIENT is not allowed, must be COORDINADOR/GERENTE)
        mockMvc.perform(put("/api/v1/solicitudes/{id}/estado", "sol-123")
                .with(csrf())
                .param("estado", "APROBADA"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin-999", roles = "COORDINADOR")
    void should_allow_status_change_with_appropriate_roles() throws Exception {
        // Arrange
        String id = "sol-123";
        Solicitud expected = new Solicitud(id, "usr-123", "Equipo", BigDecimal.TEN, SolicitudState.APROBADA, null, null);
        when(solicitudFacade.cambiarEstado(eq(id), eq(SolicitudState.APROBADA), eq("admin-999"))).thenReturn(expected);

        // Act & Assert
        mockMvc.perform(put("/api/v1/solicitudes/{id}/estado", id)
                .with(csrf())
                .param("estado", "APROBADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADA"));
    }
}
