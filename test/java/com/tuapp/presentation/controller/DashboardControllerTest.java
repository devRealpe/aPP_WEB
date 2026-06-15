package com.tuapp.presentation.controller;

import com.tuapp.application.service.DashboardDiagnosticService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private DashboardDiagnosticService dashboardDiagnosticService;

    @Mock
    private ResourceLoader resourceLoader;

    private DashboardController controller;

    @BeforeEach
    void setUp() {
        controller = new DashboardController(
                dashboardDiagnosticService,
                resourceLoader,
                "classpath:static/apk/webacsc.apk",
                "webacsc.apk");

        lenient().when(dashboardDiagnosticService.getFilterOptions())
            .thenReturn(new DashboardDiagnosticService.DashboardFilterOptions(
                Map.of(),
                Map.of(),
                Map.of(),
                List.of()));
    }

    @Test
    void shouldRenderDashboardWithDataWhenAccessingModule() {
        mockCompleteDashboardData();
        Model model = new ExtendedModelMap();

        String view = controller.dashboard(null, model);

        assertEquals("dashboard", view);
        assertTrue((Boolean) model.getAttribute("reportReady"));
    }

    @Test
    void hu005_shouldShowValvulopathiesByAgeRangeCorrectly() {
        mockCompleteDashboardData();
        Model model = new ExtendedModelMap();

        controller.dashboard(null, model);

        assertEquals(List.of("0-17", "18-35", "36-59", "60+"), model.getAttribute("valvAgeLabels"));
        assertEquals(List.of(1L, 2L, 1L, 1L), model.getAttribute("valvAgeData"));
    }

    @Test
    void hu006_shouldShowValvulopathiesByGenderCorrectly() {
        mockCompleteDashboardData();
        Model model = new ExtendedModelMap();

        controller.dashboard(null, model);

        assertEquals(List.of("F", "M"), model.getAttribute("valvGenderLabels"));
        assertEquals(List.of(2L, 3L), model.getAttribute("valvGenderData"));
    }

    @Test
    void hu006_shouldShowUnderlyingDiseasesCorrectly() {
        mockCompleteDashboardData();
        Model model = new ExtendedModelMap();

        controller.dashboard(null, model);

        assertEquals(List.of("CON ENFERMEDAD DE BASE", "SIN ENFERMEDAD DE BASE"), model.getAttribute("valvDiseaseLabels"));
        assertEquals(List.of(4L, 1L), model.getAttribute("valvDiseaseData"));
    }

    @Test
    void hu010_shouldShowTotalRecordsCorrectly() {
        mockCompleteDashboardData();
        Model model = new ExtendedModelMap();

        controller.dashboard(null, model);

        assertEquals(5L, model.getAttribute("totalRegistros"));
    }

    @Test
    void hu011_shouldShowNormalAndAbnormalCountsCorrectly() {
        mockCompleteDashboardData();
        Model model = new ExtendedModelMap();

        controller.dashboard(null, model);

        assertEquals(List.of("NORMAL", "ANORMAL"), model.getAttribute("normalStatusLabels"));
        assertEquals(List.of(3L, 2L), model.getAttribute("normalStatusData"));
    }

    @Test
    void hu012_shouldShowRecordsByAnomalyTypeCorrectly() {
        mockCompleteDashboardData();
        Model model = new ExtendedModelMap();

        controller.dashboard(null, model);

        assertEquals(List.of("Estenosis", "Insuficiencia"), model.getAttribute("anomaliaLabels"));
        assertEquals(List.of(2L, 3L), model.getAttribute("anomaliaData"));
    }

    @Test
    void hu013_shouldShowRecordsByAuscultationFocusCorrectly() {
        mockCompleteDashboardData();
        Model model = new ExtendedModelMap();

        controller.dashboard(null, model);

        assertEquals(List.of("Aortico", "Mitral"), model.getAttribute("focoLabels"));
        assertEquals(List.of(2L, 3L), model.getAttribute("focoData"));
    }

    @Test
    void hu014_shouldShowRecordsByHospitalCorrectly() {
        mockCompleteDashboardData();
        Model model = new ExtendedModelMap();

        controller.dashboard(null, model);

        assertEquals(List.of("Hospital Norte", "Hospital Sur"), model.getAttribute("institucionLabels"));
        assertEquals(List.of(2L, 3L), model.getAttribute("institucionData"));
    }

    @Test
    void hu015_shouldShowTemporalEvolutionCorrectly() {
        mockCompleteDashboardData();
        Model model = new ExtendedModelMap();

        controller.dashboard(null, model);

        assertEquals(List.of("2026-01", "2026-02", "2026-03"), model.getAttribute("timelineLabels"));
        assertEquals(List.of(1L, 2L, 2L), model.getAttribute("timelineData"));
    }

    @Test
    void shouldShowZeroValuesWhenThereIsNoData() {
        when(dashboardDiagnosticService.hasData()).thenReturn(false);
        Model model = new ExtendedModelMap();

        String view = controller.dashboard(null, model);

        assertEquals("dashboard", view);
        assertFalse((Boolean) model.getAttribute("reportReady"));
        assertEquals(0, model.getAttribute("totalRegistros"));
        assertEquals(List.of(0L, 0L, 0L, 0L), model.getAttribute("valvAgeData"));
        assertEquals(List.of(0L, 0L), model.getAttribute("valvGenderData"));
        assertEquals(List.of(0L, 0L), model.getAttribute("valvDiseaseData"));
        assertEquals(List.of(0L, 0L), model.getAttribute("normalStatusData"));
        assertEquals(List.of(0L), model.getAttribute("anomaliaData"));
        assertEquals(List.of(0L), model.getAttribute("focoData"));
        assertEquals(List.of(0L), model.getAttribute("institucionData"));
        assertEquals(List.of(0L), model.getAttribute("timelineData"));
    }

    @Test
    void shouldHidePathologyInsightsWhenAllSoundsAreNormal() {
        mockHealthyDashboardData();
        Model model = new ExtendedModelMap();

        controller.dashboard(null, model);

        assertEquals(Boolean.FALSE, model.getAttribute("showPathologyInsights"));
        assertEquals("", model.getAttribute("anomaliaTop"));
        assertEquals(100, model.getAttribute("normalPct"));
        assertEquals(0, model.getAttribute("anormalPct"));
    }

    @Test
    void hu007_shouldExportDashboardDataAsExcel() {
        mockExportDashboardData();

        ResponseEntity<byte[]> response = controller.export("excel", null);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                response.getHeaders().getContentType().toString()
        );
        assertTrue(response.getHeaders().getFirst("Content-Disposition").contains("reporte_sonidos_cardiacos.xlsx"));
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length > 0);
    }

    @Test
    void hu007_shouldExportDashboardDataAsPdf() {
        mockExportDashboardData();

        ResponseEntity<byte[]> response = controller.export("pdf", null);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
        assertTrue(response.getHeaders().getFirst("Content-Disposition").contains("reporte_sonidos_cardiacos.pdf"));
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length > 0);
    }

    @Test
    void hu007_shouldShowErrorWhenExportFails() {
        when(dashboardDiagnosticService.getByNormalStatus()).thenThrow(new RuntimeException("boom"));

        ResponseEntity<byte[]> response = controller.export("excel", null);

        assertEquals(500, response.getStatusCode().value());
        assertEquals(MediaType.TEXT_PLAIN, response.getHeaders().getContentType());
        assertNotNull(response.getBody());
        assertEquals("No se pudo generar el archivo de exportación.", new String(response.getBody()));
    }

    @Test
    void shouldReturn404WhenApkIsNotAvailable() {
        org.springframework.core.io.Resource missingResource =
                new org.springframework.core.io.ByteArrayResource(new byte[0]) {
                    @Override
                    public boolean exists() {
                        return false;
                    }
                };
        when(resourceLoader.getResource("classpath:static/apk/webacsc.apk")).thenReturn(missingResource);

        ResponseEntity<byte[]> response = controller.downloadApk();

        assertEquals(404, response.getStatusCode().value());
        assertEquals(MediaType.TEXT_PLAIN, response.getHeaders().getContentType());
        assertNotNull(response.getBody());
    }

    private void mockExportDashboardData() {
        Map<String, Long> normalStatus = new LinkedHashMap<>();
        normalStatus.put("NORMAL", 3L);
        normalStatus.put("ANORMAL", 2L);

        Map<String, Long> categoria = new LinkedHashMap<>();
        categoria.put("Estenosis", 2L);
        categoria.put("Insuficiencia", 3L);

        Map<String, Long> foco = new LinkedHashMap<>();
        foco.put("Aortico", 2L);
        foco.put("Mitral", 3L);

        Map<String, Long> institucion = new LinkedHashMap<>();
        institucion.put("Hospital Norte", 2L);
        institucion.put("Hospital Sur", 3L);

        Map<String, Long> month = new LinkedHashMap<>();
        month.put("2026-01", 1L);
        month.put("2026-02", 2L);
        month.put("2026-03", 2L);

        Map<String, Long> valvAge = new LinkedHashMap<>();
        valvAge.put("0-17", 1L);
        valvAge.put("18-35", 2L);
        valvAge.put("36-59", 1L);
        valvAge.put("60+", 1L);

        Map<String, Long> valvGender = new LinkedHashMap<>();
        valvGender.put("F", 2L);
        valvGender.put("M", 3L);

        Map<String, Long> valvDisease = new LinkedHashMap<>();
        valvDisease.put("CON ENFERMEDAD DE BASE", 4L);
        valvDisease.put("SIN ENFERMEDAD DE BASE", 1L);

        lenient().when(dashboardDiagnosticService.getByNormalStatus()).thenReturn(normalStatus);
        lenient().when(dashboardDiagnosticService.getByCategoriaAnomalia()).thenReturn(categoria);
        lenient().when(dashboardDiagnosticService.getByFoco()).thenReturn(foco);
        lenient().when(dashboardDiagnosticService.getByInstitucion()).thenReturn(institucion);
        lenient().when(dashboardDiagnosticService.getByMonth()).thenReturn(month);
        lenient().when(dashboardDiagnosticService.getValvulopathiesByAgeRange()).thenReturn(valvAge);
        lenient().when(dashboardDiagnosticService.getValvulopathiesByGender()).thenReturn(valvGender);
        lenient().when(dashboardDiagnosticService.getValvulopathiesByUnderlyingDiseases()).thenReturn(valvDisease);
        lenient().when(dashboardDiagnosticService.getTotalRegistros()).thenReturn(5L);
    }

    private void mockCompleteDashboardData() {
        when(dashboardDiagnosticService.hasData()).thenReturn(true);

        Map<String, Long> normalStatus = new LinkedHashMap<>();
        normalStatus.put("NORMAL", 3L);
        normalStatus.put("ANORMAL", 2L);

        Map<String, Long> categoria = new LinkedHashMap<>();
        categoria.put("Estenosis", 2L);
        categoria.put("Insuficiencia", 3L);

        Map<String, Long> foco = new LinkedHashMap<>();
        foco.put("Aortico", 2L);
        foco.put("Mitral", 3L);

        Map<String, Long> institucion = new LinkedHashMap<>();
        institucion.put("Hospital Norte", 2L);
        institucion.put("Hospital Sur", 3L);

        Map<String, Long> month = new LinkedHashMap<>();
        month.put("2026-01", 1L);
        month.put("2026-02", 2L);
        month.put("2026-03", 2L);

        Map<String, Long> valvAge = new LinkedHashMap<>();
        valvAge.put("0-17", 1L);
        valvAge.put("18-35", 2L);
        valvAge.put("36-59", 1L);
        valvAge.put("60+", 1L);

        Map<String, Long> valvGender = new LinkedHashMap<>();
        valvGender.put("F", 2L);
        valvGender.put("M", 3L);

        Map<String, Long> valvDisease = new LinkedHashMap<>();
        valvDisease.put("CON ENFERMEDAD DE BASE", 4L);
        valvDisease.put("SIN ENFERMEDAD DE BASE", 1L);

        when(dashboardDiagnosticService.getByNormalStatus()).thenReturn(normalStatus);
        when(dashboardDiagnosticService.getByCategoriaAnomalia()).thenReturn(categoria);
        when(dashboardDiagnosticService.getByFoco()).thenReturn(foco);
        when(dashboardDiagnosticService.getByInstitucion()).thenReturn(institucion);
        when(dashboardDiagnosticService.getByMonth()).thenReturn(month);
        when(dashboardDiagnosticService.getValvulopathiesByAgeRange()).thenReturn(valvAge);
        when(dashboardDiagnosticService.getValvulopathiesByGender()).thenReturn(valvGender);
        when(dashboardDiagnosticService.getValvulopathiesByUnderlyingDiseases()).thenReturn(valvDisease);

        when(dashboardDiagnosticService.isDataComplete(
                normalStatus,
                categoria,
                foco,
                institucion,
                month,
                valvAge,
                valvGender,
                valvDisease)).thenReturn(true);

        when(dashboardDiagnosticService.getTotalRegistros()).thenReturn(5L);
    }

    private void mockHealthyDashboardData() {
        when(dashboardDiagnosticService.hasData()).thenReturn(true);

        Map<String, Long> normalStatus = new LinkedHashMap<>();
        normalStatus.put("NORMAL", 5L);
        normalStatus.put("ANORMAL", 0L);

        Map<String, Long> categoria = new LinkedHashMap<>();
        categoria.put("Arritmia", 0L);

        Map<String, Long> foco = new LinkedHashMap<>();
        foco.put("Aortico", 5L);

        Map<String, Long> institucion = new LinkedHashMap<>();
        institucion.put("Hospital Norte", 5L);

        Map<String, Long> month = new LinkedHashMap<>();
        month.put("2026-01", 5L);

        Map<String, Long> valvAge = new LinkedHashMap<>();
        valvAge.put("0-17", 0L);
        valvAge.put("18-35", 0L);
        valvAge.put("36-59", 0L);
        valvAge.put("60+", 0L);

        Map<String, Long> valvGender = new LinkedHashMap<>();
        valvGender.put("F", 0L);
        valvGender.put("M", 0L);

        Map<String, Long> valvDisease = new LinkedHashMap<>();
        valvDisease.put("CON ENFERMEDAD DE BASE", 0L);
        valvDisease.put("SIN ENFERMEDAD DE BASE", 0L);

        when(dashboardDiagnosticService.getByNormalStatus()).thenReturn(normalStatus);
        when(dashboardDiagnosticService.getByCategoriaAnomalia()).thenReturn(categoria);
        when(dashboardDiagnosticService.getByFoco()).thenReturn(foco);
        when(dashboardDiagnosticService.getByInstitucion()).thenReturn(institucion);
        when(dashboardDiagnosticService.getByMonth()).thenReturn(month);
        when(dashboardDiagnosticService.getValvulopathiesByAgeRange()).thenReturn(valvAge);
        when(dashboardDiagnosticService.getValvulopathiesByGender()).thenReturn(valvGender);
        when(dashboardDiagnosticService.getValvulopathiesByUnderlyingDiseases()).thenReturn(valvDisease);

        when(dashboardDiagnosticService.isDataComplete(
                normalStatus,
                categoria,
                foco,
                institucion,
                month,
                valvAge,
                valvGender,
                valvDisease)).thenReturn(true);

        when(dashboardDiagnosticService.getTotalRegistros()).thenReturn(5L);
    }
}
