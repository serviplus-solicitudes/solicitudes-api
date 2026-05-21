package com.traceability.solicitudes.application.services;

import static org.mockito.Mockito.*;

import com.traceability.solicitudes.application.ports.out.NotificationPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationPort notificationPort;

    @InjectMocks
    private NotificationServiceImpl service;

    @Test
    void should_trigger_notification_port_successfully() {
        // Arrange
        String to = "user@test.com";
        String subject = "Hello";
        String body = "Body text";

        // Act
        service.enviarNotificacionAsync(to, subject, body);

        // Assert
        verify(notificationPort, times(1)).enviarNotificacion(to, subject, body);
    }
}
