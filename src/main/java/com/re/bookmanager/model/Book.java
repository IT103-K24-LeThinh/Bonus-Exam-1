package com.re.bookmanager.model;

import jakarta.validation.constraints.*;

public class Book {
    private long id;

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(min = 5, max = 150, message = "Tiêu đề phải từ 5 đến 150 ký tự")
    private String title;

    @NotBlank(message = "Tác giả ko được để trống")
    @Size(min = 2, max = 100, message = "Tác giả phải từ 2 đến 100 ký tự")
    private String author;

    @NotBlank(message = "ISBN không được để trống")
    @Pattern(regexp = "\\d{13}", message = "ISBN phải gồm đúng 13 chữ số")
    private String isbn;

    @NotNull(message = "Năm xuất bản không được để trống")
    @Min(value = 1900, message = "Năm xuất bản phải từ 1900 trở lên")
    @Max(value = 2026, message = "Năm xuất bản không được lớn hơn năm hiện tại")
    private Integer publicationYear;

    @NotNull(message = "Giá bán không được để trôngs")
    @DecimalMin(value = "1000", message = "Giá bán phải từ 1.000 đến 1.000.000 VNĐ")
    @DecimalMax(value = "1000000", message = "Giá bán phải từ 1.000 đến 1.000.000 VNĐ")
    private Double price;


    public Book(long id, String title, String author, String isbn, Integer publicationYear, Double price) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publicationYear = publicationYear;
        this.price = price;
    }


    public Book() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
