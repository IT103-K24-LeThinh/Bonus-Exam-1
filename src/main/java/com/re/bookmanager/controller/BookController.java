package com.re.bookmanager.controller;

import com.re.bookmanager.model.Book;
import com.re.bookmanager.service.BookService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public String listBooks(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "sort", defaultValue = "title") String sort,
            @RequestParam(name = "dir", defaultValue = "asc") String dir,
            Model model
    ) {
        String normalizedSort = bookService.checkSort(sort);
        String normalizedDir = bookService.checkDir(dir);
        List<Book> books = bookService.getBooks(q, normalizedSort, normalizedDir);

        model.addAttribute("books", books);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("sort", normalizedSort);
        model.addAttribute("dir", normalizedDir);

        return "book/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("book", new Book());
        addFormContext(model, false, "", "title", "asc");
        return "book/form";
    }

    @PostMapping("/create")
    public String createBook(
            @Valid @ModelAttribute("book") Book book,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            addFormContext(model, false, "", "title", "asc");
            return "book/form";
        }

        bookService.create(book);
        return "redirect:/books";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable(name = "id") Long id,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "sort", defaultValue = "title") String sort,
            @RequestParam(name = "dir", defaultValue = "asc") String dir,
            Model model
    ) {
        Book book = bookService.findById(id).orElse(null);
        if (book == null) {
            return "redirect:/books?q=" + q + "&sort=" + sort + "&dir=" + dir;
        }

        model.addAttribute("book", book);
        addFormContext(model, true, q, sort, dir);
        return "book/form";
    }

    @PostMapping("/{id}/edit")
    public String updateBook(
            @PathVariable(name = "id") Long id,
            @Valid @ModelAttribute("book") Book book,
            BindingResult bindingResult,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "sort", defaultValue = "title") String sort,
            @RequestParam(name = "dir", defaultValue = "asc") String dir,
            Model model
    ) {
        String normalizedSort = bookService.checkSort(sort);
        String normalizedDir = bookService.checkDir(dir);

        book.setId(id);
        if (bindingResult.hasErrors()) {
            addFormContext(model, true, q, normalizedSort, normalizedDir);
            return "book/form";
        }

        bookService.update(book);
        return "redirect:/books?q=" + q + "&sort=" + normalizedSort + "&dir=" + normalizedDir;
    }

    @PostMapping("/{id}/delete")
    public String deleteBook(
            @PathVariable(name = "id") Long id,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "sort", defaultValue = "title") String sort,
            @RequestParam(name = "dir", defaultValue = "asc") String dir
    ) {
        String normalizedSort = bookService.checkSort(sort);
        String normalizedDir = bookService.checkDir(dir);

        bookService.delete(id);
        return "redirect:/books?q=" + q + "&sort=" + normalizedSort + "&dir=" + normalizedDir;
    }

    private void addFormContext(Model model, boolean isEdit, String q, String sort, String dir) {
        model.addAttribute("isEdit", isEdit);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("sort", bookService.checkSort(sort));
        model.addAttribute("dir", bookService.checkDir(dir));
    }
}
