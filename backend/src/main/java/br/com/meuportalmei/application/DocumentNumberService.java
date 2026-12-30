package br.com.meuportalmei.application;

import br.com.meuportalmei.domain.document.DocumentSequence;
import br.com.meuportalmei.domain.document.DocumentSequenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class DocumentNumberService {

    public static final String QUOTE = "QUOTE";
    public static final String RECEIPT = "RECEIPT";

    private final DocumentSequenceRepository repository;

    public DocumentNumberService(DocumentSequenceRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public String nextNumber(UUID meiId, String docType, String prefix) {
        int year = LocalDate.now(PlanLimitService.ZONE).getYear();
        DocumentSequence seq = repository.findForUpdate(meiId, docType, year)
                .orElseGet(() -> {
                    DocumentSequence s = new DocumentSequence();
                    s.setMeiId(meiId);
                    s.setDocType(docType);
                    s.setYear(year);
                    s.setLastNumber(0);
                    return repository.save(s);
                });

        int next = seq.getLastNumber() + 1;
        seq.setLastNumber(next);
        repository.save(seq);
        return String.format("%s-%d-%04d", prefix, year, next);
    }
}
