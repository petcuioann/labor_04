package com.example.library.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@DiscriminatorValue("MAGAZINE")
@JsonIgnoreProperties(ignoreUnknown = true)
public class MagazineDetails extends Publication {
    @NotBlank(message = "Publisher is required")
    @Size(min = 2, max = 120, message = "Publisher must be between 2 and 120 characters")
    private String publisher;
    @Positive(message = "Issue number must be greater than 0")
    @Column(name = "issue_number")
    private int issueNumber;

    public MagazineDetails() {
    }

    public MagazineDetails(String id, String title, String publisher, int issueNumber) {
        super(id, title);
        this.publisher = publisher;
        this.issueNumber = issueNumber;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        this.issueNumber = issueNumber;
    }
}
