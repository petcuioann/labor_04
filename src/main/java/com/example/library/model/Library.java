package com.example.library.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity
@Table(name = "libraries")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Library implements Identifiable {
    @Id
    @Column(name = "id", length = 64)
    private String id;
    @NotBlank(message = "Library name is required")
    @Size(min = 2, max = 120, message = "Library name must be between 2 and 120 characters")
    @Column(nullable = false)
    private String name;
    @NotBlank(message = "Address is required")
    @Size(min = 3, max = 200, message = "Address must be between 3 and 200 characters")
    @Column(nullable = false)
    private String address;
    @OneToMany(mappedBy = "library", fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    private List<Member> members = new ArrayList<>();
    @OneToMany(mappedBy = "library", fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    private List<ReadableItem> readableItems = new ArrayList<>();

    public Library() {
    }

    public Library(String id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<Member> getMembers() {
        return members;
    }

    public void setMembers(List<Member> members) {
        this.members = members != null ? members : new ArrayList<>();
    }

    public List<ReadableItem> getReadableItems() {
        return readableItems;
    }

    public void setReadableItems(List<ReadableItem> readableItems) {
        this.readableItems = readableItems != null ? readableItems : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Library that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
