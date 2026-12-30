package br.com.meuportalmei.domain.document;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "document_sequences")
@IdClass(DocumentSequence.Pk.class)
public class DocumentSequence {

    @Id
    @Column(name = "mei_id")
    private UUID meiId;

    @Id
    @Column(name = "doc_type")
    private String docType;

    @Id
    private Integer year;

    @Column(name = "last_number", nullable = false)
    private int lastNumber;

    public UUID getMeiId() { return meiId; }
    public void setMeiId(UUID meiId) { this.meiId = meiId; }
    public String getDocType() { return docType; }
    public void setDocType(String docType) { this.docType = docType; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public int getLastNumber() { return lastNumber; }
    public void setLastNumber(int lastNumber) { this.lastNumber = lastNumber; }

    public static class Pk implements Serializable {
        private UUID meiId;
        private String docType;
        private Integer year;

        public Pk() {}
        public Pk(UUID meiId, String docType, Integer year) {
            this.meiId = meiId;
            this.docType = docType;
            this.year = year;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Pk pk)) return false;
            return Objects.equals(meiId, pk.meiId)
                    && Objects.equals(docType, pk.docType)
                    && Objects.equals(year, pk.year);
        }

        @Override
        public int hashCode() {
            return Objects.hash(meiId, docType, year);
        }
    }
}
