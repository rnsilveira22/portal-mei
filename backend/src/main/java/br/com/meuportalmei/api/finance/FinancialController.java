package br.com.meuportalmei.api.finance;

import br.com.meuportalmei.api.finance.dto.FinancialEntryRequest;
import br.com.meuportalmei.api.finance.dto.FinancialEntryResponse;
import br.com.meuportalmei.api.finance.dto.FinancialSummaryResponse;
import br.com.meuportalmei.application.FinancialService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class FinancialController {

    private final FinancialService financialService;

    public FinancialController(FinancialService financialService) {
        this.financialService = financialService;
    }

    @PostMapping("/financial-entries")
    public FinancialEntryResponse create(@Valid @RequestBody FinancialEntryRequest request) {
        return financialService.create(request);
    }

    @GetMapping("/financial-entries")
    public Page<FinancialEntryResponse> list(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Pageable pageable) {
        return financialService.list(type, from, to, pageable);
    }

    @GetMapping("/financial-entries/{id}")
    public FinancialEntryResponse get(@PathVariable UUID id) {
        return financialService.get(id);
    }

    @PutMapping("/financial-entries/{id}")
    public FinancialEntryResponse update(@PathVariable UUID id, @Valid @RequestBody FinancialEntryRequest request) {
        return financialService.update(id, request);
    }

    @DeleteMapping("/financial-entries/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        financialService.delete(id);
    }

    @GetMapping("/financial-summary")
    public FinancialSummaryResponse summary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return financialService.summary(from, to);
    }
}
