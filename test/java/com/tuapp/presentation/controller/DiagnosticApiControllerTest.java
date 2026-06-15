package com.tuapp.presentation.controller;

import com.tuapp.application.usecase.ConfirmValvulopatiaUseCase;
import com.tuapp.application.usecase.CreateDiagnosticUseCase;
import com.tuapp.application.usecase.GetDiagnosticsByCreatorUseCase;
import com.tuapp.infrastructure.persistence.entity.DiagnosticEntity;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DiagnosticApiControllerTest {

    @Test
    void shouldExposeDiagnosticsByCreatorAliasRoute() throws Exception {
                GetDiagnosticsByCreatorUseCase getDiagnosticsByCreatorUseCase = new GetDiagnosticsByCreatorUseCase(null) {
                        @Override
                        public java.util.List<DiagnosticEntity> execute(Long creatorId) {
                                return Collections.emptyList();
                        }
                };

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new DiagnosticApiController(
                                                null,
                        getDiagnosticsByCreatorUseCase,
                                                null))
                .build();

        mockMvc.perform(get("/api/diagnostics/usuario/7")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Diagnósticos agrupados por usuario creador"))
                .andExpect(jsonPath("$.filtroUsuarioCreaId").value(7));
    }
}
