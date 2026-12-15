package com.alzhecare.backend.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alzhecare.backend.dto.response.ReportResponse;
import com.alzhecare.backend.service.ReportService;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/activity")
    public ResponseEntity<ReportResponse> obtenerInforme(
            @RequestParam 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) 
            LocalDate fechaInicio,

            @RequestParam 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) 
            LocalDate fechaFin,

            @RequestParam(required = false) 
            Integer categoriaId) {

        ReportResponse informe = reportService.generarInforme(
                fechaInicio,
                fechaFin,
                categoriaId);

        return ResponseEntity.ok(informe);
    }
}