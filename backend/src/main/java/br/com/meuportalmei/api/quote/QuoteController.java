package br.com.meuportalmei.api.quote;

import br.com.meuportalmei.api.quote.dto.QuoteCreateRequest;
import br.com.meuportalmei.api.quote.dto.QuoteResponse;
import br.com.meuportalmei.application.QuoteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/quotes")
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @PostMapping
    public QuoteResponse create(@Valid @RequestBody QuoteCreateRequest request) {
        return quoteService.create(request);
    }

    @GetMapping
    public Page<QuoteResponse> list(@RequestParam(required = false) String status, Pageable pageable) {
        return quoteService.list(status, pageable);
    }

    @GetMapping("/{id}")
    public QuoteResponse get(@PathVariable UUID id) {
        return quoteService.get(id);
    }

    @PatchMapping("/{id}/status")
    public QuoteResponse updateStatus(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        return quoteService.updateStatus(id, body.get("status"));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable UUID id) {
        byte[] content = quoteService.pdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=orcamento.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(content);
    }
}
