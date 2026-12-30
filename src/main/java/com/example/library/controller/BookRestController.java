package com.example.library.controller;

import com.example.library.entity.Book;
import com.example.library.entity.Category;
import com.example.library.exception.BadRequestException;
import com.example.library.exception.ConflictException;
import com.example.library.security.CurrentUser;
import com.example.library.service.AuthorService;
import com.example.library.service.BookService;
import com.example.library.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books")
public class BookRestController {

    private static final Logger log =
            LoggerFactory.getLogger(BookRestController.class);

    private final BookService bookService;
    private final AuthorService authorService;
    private final CategoryService categoryService;

    public BookRestController(
            BookService bookService,
            AuthorService authorService,
            CategoryService categoryService) {

        this.bookService = bookService;
        this.authorService = authorService;
        this.categoryService = categoryService;
    }

    @Operation(summary = "List books, optionally filtered by title")
    @GetMapping
    public List<Book> getBooks(@RequestParam(required = false) String title) {
        log.debug("Listing books (titleFilter={})", title);
        if (title == null || title.isBlank()) {
            return bookService.getAllBooks();
        }
        return bookService.searchBooks(title);
    }

    @Operation(summary = "Get a book by id")
    @GetMapping("/{id}")
    public Book getBook(@PathVariable Long id) {
        log.debug("Getting book id={}", id);
        return bookService.getBookById(id);
    }

    @Operation(summary = "Create a book (requires login). "
            + "Send author as {\"id\":1} and categories as [{\"id\":1}]")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book createBook(@Valid @RequestBody Book book) {
        if (bookService.isIsbnTaken(book.getIsbn(), null)) {
            throw new ConflictException("error.book.isbnExists");
        }

        Book newBook = new Book();
        copyFields(book, newBook);
        Book saved = bookService.saveBook(newBook);
        log.info("User '{}' created book id={} isbn={}",
                CurrentUser.name(), saved.getId(), saved.getIsbn());
        return saved;
    }

    @Operation(summary = "Update a book (requires login)")
    @PutMapping("/{id}")
    public Book updateBook(@PathVariable Long id,
                           @Valid @RequestBody Book book) {
        Book existing = bookService.getBookById(id);

        if (bookService.isIsbnTaken(book.getIsbn(), id)) {
            throw new ConflictException("error.book.isbnExists");
        }

        copyFields(book, existing);
        Book saved = bookService.saveBook(existing);
        log.info("User '{}' updated book id={}", CurrentUser.name(), id);
        return saved;
    }

    @Operation(summary = "Delete a book (requires login)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        log.info("User '{}' deleted book id={}", CurrentUser.name(), id);
    }

    // Copies request fields into the entity and loads author/categories by id
    private void copyFields(Book from, Book to) {
        if (from.getAuthor() == null || from.getAuthor().getId() == null) {
            throw new BadRequestException("error.book.authorIdRequired");
        }

        Set<Category> categories = new HashSet<>();
        if (from.getCategories() != null) {
            for (Category c : from.getCategories()) {
                if (c.getId() == null) {
                    throw new BadRequestException("error.book.categoryIdRequired");
                }
                categories.add(categoryService.getCategoryById(c.getId()));
            }
        }

        to.setTitle(from.getTitle());
        to.setIsbn(from.getIsbn());
        to.setPublicationYear(from.getPublicationYear());
        to.setAuthor(authorService.getAuthorById(from.getAuthor().getId()));
        to.setCategories(categories);
    }
}
