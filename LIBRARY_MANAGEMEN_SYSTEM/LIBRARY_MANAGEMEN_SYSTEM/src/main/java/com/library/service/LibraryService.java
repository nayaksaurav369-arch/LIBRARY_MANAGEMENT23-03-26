package com.library.service;

import com.library.model.*;
import com.library.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LibraryService {
    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final IssueRecordRepository issueRecordRepository;

    public void addAuthor(String name) {
        authorRepository.save(Author.builder().name(name).build());
    }

    public void addBook(String title, Long authorId, int copies) {
        Optional<Author> authorOpt = authorRepository.findById(authorId);
        if (authorOpt.isPresent()) {
            Book book = Book.builder()
                    .title(title)
                    .author(authorOpt.get())
                    .availableCopies(copies)
                    .build();
            bookRepository.save(book);
        } else {
            System.out.println("Author not found.");
        }
    }

    public void addUser(String username, String password, Role role) {
        if (userRepository.findByUsername(username).isPresent()) {
            System.out.println("User already exists.");
            return;
        }
        userRepository.save(User.builder()
                .username(username)
                .password(password)
                .role(role)
                .build());
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Author> getAllAuthors() {
        return authorRepository.findAll();
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public List<IssueRecord> getAllIssueRecords() {
        return issueRecordRepository.findAll();
    }

    @Transactional
    public void issueBook(Long bookId, User user) {
        Optional<Book> bookOpt = bookRepository.findById(bookId);
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            if (book.getAvailableCopies() > 0) {
                book.setAvailableCopies(book.getAvailableCopies() - 1);
                bookRepository.save(book);

                IssueRecord record = IssueRecord.builder()
                        .book(book)
                        .user(user)
                        .issueDate(LocalDate.now())
                        .status("ISSUED")
                        .build();
                issueRecordRepository.save(record);
                System.out.println("Book issued successfully!");
            } else {
                System.out.println("No copies available for this book.");
            }
        } else {
            System.out.println("Book not found.");
        }
    }

    @Transactional
    public void returnBook(Long issueRecordId) {
        Optional<IssueRecord> recordOpt = issueRecordRepository.findById(issueRecordId);
        if (recordOpt.isPresent()) {
            IssueRecord record = recordOpt.get();
            if ("RETURNED".equals(record.getStatus())) {
                System.out.println("Book is already returned.");
                return;
            }
            record.setStatus("RETURNED");
            record.setReturnDate(LocalDate.now());
            issueRecordRepository.save(record);

            Book book = record.getBook();
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            bookRepository.save(book);
            System.out.println("Book returned successfully!");
        } else {
            System.out.println("Issue record not found.");
        }
    }
}
