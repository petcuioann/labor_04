package com.example.library.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Entity
@Table(name = "readable_items")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReadableItem implements Identifiable {
    public enum Status {
        AVAILABLE, BORROWED, RESERVED
    }

    @Id
    @Column(name = "id", length = 64)
    private String id;
    @NotBlank(message = "Publication must be selected")
    @Column(name = "publication_id", length = 64, nullable = false)
    private String publicationId;
    @Column(name = "library_id", length = 64)
    private String libraryId;
    @NotBlank(message = "Barcode is required")
    @Size(min = 2, max = 50, message = "Barcode must be between 2 and 50 characters")
    @Column(nullable = false)
    private String barcode;
    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.AVAILABLE;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publication_id", insertable = false, updatable = false)
    @JsonIgnore
    private Publication publication;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "library_id", insertable = false, updatable = false)
    @JsonIgnore
    private Library library;

    public ReadableItem() {
    }

    public ReadableItem(String id, String publicationId, String barcode) {
        this.id = id;
        this.publicationId = publicationId;
        this.barcode = barcode;
        this.status = Status.AVAILABLE;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public void setId(String id) {
        this.id = id;
    }

    public String getPublicationId() {
        return publicationId;
    }

    public void setPublicationId(String publicationId) {
        this.publicationId = publicationId;
    }

    public String getLibraryId() { return libraryId; }

    public void setLibraryId(String libraryId) { this.libraryId = libraryId; }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status != null ? status : Status.AVAILABLE;
    }

    @JsonIgnore
    public boolean isAvailable() {
        return status == Status.AVAILABLE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReadableItem that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
