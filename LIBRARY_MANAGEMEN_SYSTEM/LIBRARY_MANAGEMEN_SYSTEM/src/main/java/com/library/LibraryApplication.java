package com.library;

import com.library.model.Author;
import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.Role;
import com.library.model.User;
import com.library.service.AuthService;
import com.library.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;
import java.util.Scanner;

@SpringBootApplication
@RequiredArgsConstructor
public class LibraryApplication implements CommandLineRunner {

    private final AuthService authService;
    private final LibraryService libraryService;
    private User loggedInUser = null;
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        SpringApplication.run(LibraryApplication.class, args);
    }

    @Override
    public void run(String... args) {
        // Seed initial admin if necessary
        if (libraryService.getAllUsers().isEmpty()) {
            libraryService.addUser("admin", "admin", Role.ADMIN);
            System.out.println("Seeded initial admin user (admin/admin)");
        }

        System.out.println("======================================");
        System.out.println("  Welcome to Library Management System  ");
        System.out.println("======================================");

        while (true) {
            if (loggedInUser == null) {
                handleLogin();
            } else {
                if (loggedInUser.getRole() == Role.ADMIN) {
                    showAdminMenu();
                } else {
                    showMemberMenu();
                }
            }
        }
    }

    private void handleLogin() {
        System.out.println("\n--- Login ---");
        System.out.println("1. Login");
        System.out.println("2. Exit");
        System.out.print("Choose an option: ");
        String choice = scanner.nextLine();

        if ("1".equals(choice)) {
            System.out.print("Username: ");
            String username = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();

            loggedInUser = authService.login(username, password);
            if (loggedInUser != null) {
                System.out.println("Login successful. Welcome " + loggedInUser.getUsername() + "!");
            } else {
                System.out.println("Invalid credentials.");
            }
        } else if ("2".equals(choice)) {
            System.out.println("Exiting...");
            System.exit(0);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private void showAdminMenu() {
        System.out.println("\n--- Admin Menu ---");
        System.out.println("1. Add Author");
        System.out.println("2. Add Book");
        System.out.println("3. Add User (Member/Admin)");
        System.out.println("4. View All Books");
        System.out.println("5. View All Authors");
        System.out.println("6. View All Users");
        System.out.println("7. View All Issue Records");
        System.out.println("8. Logout");
        System.out.print("Choose an option: ");
        String choice = scanner.nextLine();

        try {
            switch (choice) {
                case "1":
                    System.out.print("Enter Author Name: ");
                    String authorName = scanner.nextLine();
                    libraryService.addAuthor(authorName);
                    System.out.println("Author added.");
                    break;
                case "2":
                    System.out.print("Enter Book Title: ");
                    String title = scanner.nextLine();
                    System.out.print("Enter Author ID: ");
                    Long authorId = Long.parseLong(scanner.nextLine());
                    System.out.print("Enter Number of Copies: ");
                    int copies = Integer.parseInt(scanner.nextLine());
                    libraryService.addBook(title, authorId, copies);
                    break;
                case "3":
                    System.out.print("Enter new username: ");
                    String uname = scanner.nextLine();
                    System.out.print("Enter new password: ");
                    String pwd = scanner.nextLine();
                    System.out.print("Enter Role (ADMIN/MEMBER): ");
                    Role role = Role.valueOf(scanner.nextLine().toUpperCase());
                    libraryService.addUser(uname, pwd, role);
                    System.out.println("User added.");
                    break;
                case "4":
                    libraryService.getAllBooks().forEach(System.out::println);
                    break;
                case "5":
                    libraryService.getAllAuthors().forEach(System.out::println);
                    break;
                case "6":
                    libraryService.getAllUsers().forEach(System.out::println);
                    break;
                case "7":
                    libraryService.getAllIssueRecords().forEach(System.out::println);
                    break;
                case "8":
                    loggedInUser = null;
                    System.out.println("Logged out.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } catch (Exception e) {
            System.out.println("Error processing request: " + e.getMessage());
        }
    }

    private void showMemberMenu() {
        System.out.println("\n--- Member Menu ---");
        System.out.println("1. View All Books");
        System.out.println("2. Issue Book");
        System.out.println("3. Return Book");
        System.out.println("4. Logout");
        System.out.print("Choose an option: ");
        String choice = scanner.nextLine();

        try {
            switch (choice) {
                case "1":
                    List<Book> books = libraryService.getAllBooks();
                    if (books.isEmpty()) {
                        System.out.println("No books available.");
                    } else {
                        books.forEach(System.out::println);
                    }
                    break;
                case "2":
                    System.out.print("Enter Book ID to issue: ");
                    Long bookId = Long.parseLong(scanner.nextLine());
                    libraryService.issueBook(bookId, loggedInUser);
                    break;
                case "3":
                    System.out.print("Enter Issue Record ID to return: ");
                    Long recordId = Long.parseLong(scanner.nextLine());
                    libraryService.returnBook(recordId);
                    break;
                case "4":
                    loggedInUser = null;
                    System.out.println("Logged out.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } catch (Exception e) {
            System.out.println("Error processing request: " + e.getMessage());
        }
    }
}
