package com.traceability.solicitudes.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.traceability.solicitudes.domain.exception.DomainException;
import com.traceability.solicitudes.domain.model.Solicitud;
import com.traceability.solicitudes.domain.model.SolicitudState;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExportStrategyFactoryTest {

    @Test
    void should_retrieve_correct_strategies_from_factory() {
        // Act & Assert
        ExportStrategy csv = ExportStrategyFactory.getStrategy("CSV");
        ExportStrategy excel = ExportStrategyFactory.getStrategy("EXCEL");
        ExportStrategy pdf = ExportStrategyFactory.getStrategy("PDF");

        assertThat(csv).isInstanceOf(CsvExportStrategy.class).hasToString(csv.toString());
        assertThat(excel).isInstanceOf(ExcelExportStrategy.class);
        assertThat(pdf).isInstanceOf(PdfExportStrategy.class);
    }

    @Test
    void should_reuse_same_strategy_instances_confirming_flyweight_pattern() {
        // Act
        ExportStrategy csv1 = ExportStrategyFactory.getStrategy("CSV");
        ExportStrategy csv2 = ExportStrategyFactory.getStrategy("CSV");

        // Assert
        assertThat(csv1).isSameAs(csv2);
    }

    @Test
    void should_fail_when_format_is_null_or_invalid() {
        assertThatThrownBy(() -> ExportStrategyFactory.getStrategy(null))
                .isInstanceOf(DomainException.class)
                .hasMessage("El formato de exportacion no puede ser nulo");

        assertThatThrownBy(() -> ExportStrategyFactory.getStrategy("XML"))
                .isInstanceOf(DomainException.class)
                .hasMessage("Formato de exportacion no soportado: XML");
    }

    @Test
    void should_successfully_generate_bytes_across_all_strategies() {
        // Arrange
        List<Solicitud> list = List.of(
                new Solicitud("id-123", "usr", "Solicitud de prueba", BigDecimal.TEN, SolicitudState.CREADA, null, null)
        );

        // Act
        ByteArrayInputStream csvOut = ExportStrategyFactory.getStrategy("CSV").exportar(list);
        ByteArrayInputStream excelOut = ExportStrategyFactory.getStrategy("EXCEL").exportar(list);
        ByteArrayInputStream pdfOut = ExportStrategyFactory.getStrategy("PDF").exportar(list);

        // Assert
        assertThat(csvOut.available()).isPositive();
        assertThat(excelOut.available()).isPositive();
        assertThat(pdfOut.available()).isPositive();
    }
}
