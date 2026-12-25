
package com.example.library.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.HashSet;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{book.title.required}")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "{book.isbn.required}")
    @Column(nullable = false, unique = true)
    private String isbn;

    @NotNull(message = "{book.year.required}")
    @Min(value = 1450, message = "{book.year.min}")
    @Max(value = 2100, message = "{book.year.max}")
    private int publicationYear;

    @Column(name = "cover_image_path")
    private String coverImagePath;

    @NotNull(message = "{book.author.required}")
    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @ManyToMany
    @JoinTable(
            name = "book_categories",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Category> categories = new HashSet<>();
}
