package com.library.demo;

import com.library.entity.enums.UserRole;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Fixed demo portal accounts. Credentials and sample rows live only in memory —
 * they are never inserted into MySQL and never appear for real signed-in users.
 */
public final class DemoAccounts {

    public static final String PASSWORD = "Demo@1234";

    public static final DemoAccount STUDENT =
            new DemoAccount(
                    "demo.student@library.demo",
                    PASSWORD,
                    "Ayesha Khan",
                    "Student",
                    "DEMO-STUDENT-001",
                    UserRole.STUDENT,
                    "Sample books, loans, requests, fines, and reservations.");

    public static final DemoAccount LIBRARIAN =
            new DemoAccount(
                    "demo.librarian@library.demo",
                    PASSWORD,
                    "Bilal Ahmed",
                    "Librarian",
                    "DEMO-LIBRARIAN-001",
                    UserRole.LIBRARIAN,
                    "Sample catalog, borrow requests, active loans, and fines.");

    public static final DemoAccount ADMIN =
            new DemoAccount(
                    "demo.admin@library.demo",
                    PASSWORD,
                    "Sara Malik",
                    "Admin",
                    "DEMO-ADMIN-001",
                    UserRole.ADMIN,
                    "Sample accounts and report summaries for walkthroughs.");

    private static final List<DemoAccount> ALL = List.of(STUDENT, LIBRARIAN, ADMIN);

    private DemoAccounts() {}

    public static List<DemoAccount> all() {
        return ALL;
    }

    public static Optional<DemoAccount> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String key = email.trim().toLowerCase(Locale.ROOT);
        return ALL.stream().filter(a -> a.email().equalsIgnoreCase(key)).findFirst();
    }

    public static boolean matches(DemoAccount account, String rawPassword) {
        return account != null && PASSWORD.equals(rawPassword);
    }

    public static boolean isDemoUserId(String userId) {
        return userId != null && userId.startsWith("DEMO-");
    }
}
