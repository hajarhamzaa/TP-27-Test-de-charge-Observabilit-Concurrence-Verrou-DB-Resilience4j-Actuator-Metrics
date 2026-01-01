package com.example.book.service;

import com.example.book.entity.Book;
import com.example.book.repository.BookRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private PricingServiceClient pricingServiceClient;
    
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
    
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }
    
    public Book createBook(Book book) {
        return bookRepository.save(book);
    }
    
    @Transactional
    public BorrowResult borrowBook(Long id) {
        Optional<Book> bookOpt = bookRepository.findByIdForUpdate(id);
        
        if (bookOpt.isEmpty()) {
            throw new RuntimeException("Book not found with id: " + id);
        }
        
        Book book = bookOpt.get();
        
        if (book.getStock() <= 0) {
            return new BorrowResult(false, book.getStock(), 0.0, "No stock available");
        }
        
        // Decrement stock
        book.setStock(book.getStock() - 1);
        bookRepository.save(book);
        
        // Get price from pricing service
        double price = pricingServiceClient.getPrice(id);
        
        return new BorrowResult(true, book.getStock(), price, "Book borrowed successfully");
    }
    
    public static class BorrowResult {
        private boolean success;
        private int stockLeft;
        private double price;
        private String message;
        
        public BorrowResult(boolean success, int stockLeft, double price, String message) {
            this.success = success;
            this.stockLeft = stockLeft;
            this.price = price;
            this.message = message;
        }
        
        // Getters
        public boolean isSuccess() { return success; }
        public int getStockLeft() { return stockLeft; }
        public double getPrice() { return price; }
        public String getMessage() { return message; }
    }
}
