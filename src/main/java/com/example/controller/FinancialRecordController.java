package com.example.controller;


import com.example.dto.DashboardSummary;
import com.example.dto.FinancialRecordDto;
import com.example.dto.PagedResponse;
import com.example.entity.FinancialRecord.RecordType;
import com.example.service.FinancialRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class FinancialRecordController {

    private final FinancialRecordService recordService;

    @GetMapping
    public PagedResponse<FinancialRecordDto.Response> getAll(
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @PageableDefault(size = 20, sort = "date") Pageable pageable) {
        return recordService.getRecords(type, from, to, pageable);
    }

    @GetMapping("/{id}")
    public FinancialRecordDto.Response getOne(@PathVariable Long id) {
        return recordService.getRecord(id);
    }

    @PostMapping
    public ResponseEntity<FinancialRecordDto.Response> create(
            @Valid @RequestBody FinancialRecordDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recordService.createRecord(request));
    }

    @PutMapping("/{id}")
    public FinancialRecordDto.Response update(@PathVariable Long id,
                                               @Valid @RequestBody FinancialRecordDto.Request request) {
        return recordService.updateRecord(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        recordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dashboard")
    public DashboardSummary getDashboard() {
        return recordService.getDashboardSummary();
    }
}