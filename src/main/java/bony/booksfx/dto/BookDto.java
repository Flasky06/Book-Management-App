package bony.booksfx.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BookDto {
    private UUID isbn;
    private String title;
    private String author;
    private String description;
    private String status; // AVAILABLE, BORROWED, RESERVED

    // Constructors
    public BookDto() {}

    public BookDto(String title, String author, String description, String status) {
        this.title = title;
        this.author = author;
        this.description = description;
        this.status = status;
    }

    // Getters and Setters
    public UUID getIsbn() { return isbn; }
    public void setIsbn(UUID isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return title + " by " + author;
    }
}