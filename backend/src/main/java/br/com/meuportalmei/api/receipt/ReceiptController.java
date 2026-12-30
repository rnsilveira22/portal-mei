package br.com.meuportalmei.api.receipt;

import br.com.meuportalmei.api.receipt.dto.ReceiptCreateRequest;
import br.com.meuportalmei.api.receipt.dto.ReceiptResponse;
import br.com.meuportalmei.application.ReceiptService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/receipts")
public class ReceiptController {

    private final ReceiptService receiptService;

    public ReceiptController(ReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    @PostMapping
    public ReceiptResponse create(@Valid @RequestBody ReceiptCreateRequest request) {
        return receiptService.create(request);
    }

    @GetMapping
    public Page<ReceiptResponse> list(Pageable pageable) {
        return receiptService.list(pageable);
    }

    @GetMapping("/{id}")
    public ReceiptResponse get(@PathVariable UUID id) {
        return receiptService.get(id);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable UUID id) {
        byte[] content = receiptService.pdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=recibo.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(content);
    }
}
