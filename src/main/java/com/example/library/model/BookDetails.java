package com.example.library.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity
@DiscriminatorValue("BOOK")
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookDetails extends Publication {
    private String isbn;
    @Column(name = "page_count")
    private int pageCount;
    @OneToMany(mappedBy = "book", fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    private List<BookAuthor> bookAuthors = new ArrayList<>();

    public BookDetails() {
    }

    public BookDetails(String id, String title, String isbn, int pageCount) {
        super(id, title);
        this.isbn = isbn;
        this.pageCount = pageCount;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public int getPageCount() {
        return pageCount;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public List<BookAuthor> getBookAuthors() {
        return bookAuthors;
    }

    public void setBookAuthors(List<BookAuthor> bookAuthors) {
        this.bookAuthors = bookAuthors != null ? bookAuthors : new ArrayList<>();
    }
}
