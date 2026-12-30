package com.example.library.controller;

import com.example.library.entity.Author;
import com.example.library.exception.ConflictException;
import com.example.library.security.CurrentUser;
import com.example.library.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
@Tag(name = "Authors")
public class AuthorRestController {

    private static final Logger log =
            LoggerFactory.getLogger(AuthorRestController.class);

    private final AuthorService authorService;

    public AuthorRestController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @Operation(summary = "List authors, optionally filtered by name")
    @GetMapping
    public List<Author> getAuthors(@RequestParam(required = false) String name) {
        log.debug("Listing authors (nameFilter={})", name);
        if (name == null || name.isBlank()) {
            return authorService.getAllAuthors();
        }
        return authorService.searchAuthors(name);
    }

    @Operation(summary = "Get an author by id")
    @GetMapping("/{id}")
    public Author getAuthor(@PathVariable Long id) {
        log.debug("Getting author id={}", id);
        return authorService.getAuthorById(id);
    }

    @Operation(summary = "Create an author (requires login)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Author createAuthor(@Valid @RequestBody Author author) {
        if (authorService.isEmailTaken(author.getEmail(), null)) {
            throw new ConflictException("error.author.emailExists");
        }
        author.setId(null);
        Author saved = authorService.saveAuthor(author);
        log.info("User '{}' created author id={}", CurrentUser.name(), saved.getId());
        return saved;
    }

    @Operation(summary = "Update an author (requires login)")
    @PutMapping("/{id}")
    public Author updateAuthor(@PathVariable Long id,
                               @Valid @RequestBody Author author) {
        Author existing = authorService.getAuthorById(id);

        if (authorService.isEmailTaken(author.getEmail(), id)) {
            throw new ConflictException("error.author.emailExists");
        }

        existing.setName(author.getName());
        existing.setEmail(author.getEmail());
        Author saved = authorService.saveAuthor(existing);
        log.info("User '{}' updated author id={}", CurrentUser.name(), id);
        return saved;
    }

    @Operation(summary = "Delete an author (requires login)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAuthor(@PathVariable Long id) {
        authorService.getAuthorById(id);

        if (authorService.hasBooks(id)) {
            throw new ConflictException("error.author.hasBooks");
        }
        authorService.deleteAuthor(id);
        log.info("User '{}' deleted author id={}", CurrentUser.name(), id);
    }
}
