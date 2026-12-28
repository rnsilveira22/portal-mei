package br.com.meuportalmei.api.mei;

import br.com.meuportalmei.api.mei.dto.MeiResponse;
import br.com.meuportalmei.api.mei.dto.MeiUpdateRequest;
import br.com.meuportalmei.application.MeiService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mei")
public class MeiController {

    private final MeiService meiService;

    public MeiController(MeiService meiService) {
        this.meiService = meiService;
    }

    @GetMapping
    public MeiResponse get() {
        return meiService.getCurrent();
    }

    @PutMapping
    public MeiResponse update(@Valid @RequestBody MeiUpdateRequest request) {
        return meiService.updateCurrent(request);
    }
}
