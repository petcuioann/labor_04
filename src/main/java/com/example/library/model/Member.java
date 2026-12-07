package com.example.library.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity
@Table(name = "members")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Member implements Identifiable {
    @Id
    @Column(name = "id", length = 64)
    private String id;
    @NotBlank(message = "Member name is required")
    @Size(min = 2, max = 100, message = "Member name must be between 2 and 100 characters")
    @Column(nullable = false)
    private String name;
    @NotBlank(message = "Email is required")
    @Email(message = "Email format is invalid")
    @Column(nullable = false)
    private String email;
    @NotBlank(message = "Library must be selected")
    @Column(name = "library_id", length = 64)
    private String libraryId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "library_id", insertable = false, updatable = false)
    @JsonIgnore
    private Library library;
    @OneToMany(mappedBy = "member", fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    private List<Reservation> reservations = new ArrayList<>();
    @OneToMany(mappedBy = "member", fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    private List<Loan> loans = new ArrayList<>();

    public Member() {
    }

    public Member(String id, String name, String email, String libraryId) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.libraryId = libraryId;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLibraryId() {
        return libraryId;
    }

    public void setLibraryId(String libraryId) {
        this.libraryId = libraryId;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations != null ? reservations : new ArrayList<>();
    }

    public List<Loan> getLoans() {
        return loans;
    }

    public void setLoans(List<Loan> loans) {
        this.loans = loans != null ? loans : new ArrayList<>();
    }

    public boolean hasOpenLoans() {
        for (Loan loan : loans) {
            if (!loan.isReturned()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
