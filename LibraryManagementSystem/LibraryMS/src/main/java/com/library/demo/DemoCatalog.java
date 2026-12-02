package com.library.demo;

import com.library.dto.AdminUserAccountView;
import com.library.entity.Book;
import com.library.entity.BookCopy;
import com.library.entity.BorrowRecord;
import com.library.entity.BorrowRequest;
import com.library.entity.Fine;
import com.library.entity.Librarian;
import com.library.entity.Reservation;
import com.library.entity.Student;
import com.library.entity.User;
import com.library.entity.enums.AccountStatus;
import com.library.entity.enums.BorrowRequestStatus;
import com.library.entity.enums.FineStatus;
import com.library.entity.enums.RequestStatus;
import com.library.entity.enums.ReservationStatus;
import com.library.entity.enums.UserRole;
import com.library.service.ReportService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * In-memory sample library data for demo accounts only. Not backed by MySQL.
 */
@Component
public class DemoCatalog {

    private final List<Book> books = new ArrayList<>();
    private final List<BorrowRequest> studentRequests = new ArrayList<>();
    private final List<BorrowRequest> pendingLibrarianRequests = new ArrayList<>();
    private final List<BorrowRecord> activeLoans = new ArrayList<>();
    private final List<BorrowRecord> overdueLoans = new ArrayList<>();
    private final List<Fine> fines = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private final List<AdminUserAccountView> adminUserRows = new ArrayList<>();

    private final User demoStudentUser;
    private final User demoLibrarianUser;
    private final Student demoStudent;
    private final Librarian demoLibrarian;

    public DemoCatalog() {
        demoStudentUser = userFrom(DemoAccounts.STUDENT);
        demoLibrarianUser = userFrom(DemoAccounts.LIBRARIAN);
        User demoAdminUser = userFrom(DemoAccounts.ADMIN);

        demoStudent = new Student();
        demoStudent.setUserId(DemoAccounts.STUDENT.userId());
        demoStudent.setStudentId("STU-DEMO-01");
        demoStudent.setUser(demoStudentUser);
        demoStudent.setProgram("Computer Science");
        demoStudent.setEnrollmentDate(LocalDate.now().minusYears(2));
        demoStudent.setMaxBorrowLimit(3);
        demoStudent.setCanBorrow(true);

        demoLibrarian = new Librarian();
        demoLibrarian.setUserId(DemoAccounts.LIBRARIAN.userId());
        demoLibrarian.setEmployeeId("LIB-DEMO-01");
        demoLibrarian.setUser(demoLibrarianUser);
        demoLibrarian.setCanApproveBorrowing(true);

        Book cleanCode = book("DMO01", "Clean Code", "Robert C. Martin", "Software", "9780132350884", 3, 2, 50, 28);
        Book designPatterns = book("DMO02", "Design Patterns", "Gamma et al.", "Software", "9780201633610", 2, 0, 40, 21);
        Book databaseSys = book("DMO03", "Database System Concepts", "Silberschatz", "Databases", "9780078022159", 4, 3, 55, 28);
        Book introAlgo = book("DMO04", "Introduction to Algorithms", "CLRS", "Algorithms", "9780262033848", 2, 1, 60, 14);
        Book pragmatic = book("DMO05", "The Pragmatic Programmer", "Hunt & Thomas", "Software", "9780135957059", 3, 3, 45, 28);
        books.addAll(List.of(cleanCode, designPatterns, databaseSys, introAlgo, pragmatic));

        BookCopy loanCopy = copy("DCOPY1", cleanCode, "9780132350884-C1", 1, false);
        BookCopy overdueCopy = copy("DCOPY2", introAlgo, "9780262033848-C1", 1, false);

        Instant now = Instant.now();

        BorrowRequest approvedReq = request("DREQ01", cleanCode, BorrowRequestStatus.APPROVED, 14, now.minus(10, ChronoUnit.DAYS));
        approvedReq.setReviewedAt(now.minus(9, ChronoUnit.DAYS));
        approvedReq.setDueDate(LocalDate.now().plusDays(5));
        approvedReq.setProcessedBy(demoLibrarian);
        studentRequests.add(approvedReq);

        BorrowRequest pendingMine = request("DREQ02", databaseSys, BorrowRequestStatus.PENDING, 21, now.minus(1, ChronoUnit.DAYS));
        studentRequests.add(pendingMine);
        pendingLibrarianRequests.add(pendingMine);

        BorrowRequest pendingOther = request("DREQ03", pragmatic, BorrowRequestStatus.PENDING, 14, now.minus(2, ChronoUnit.HOURS));
        // Attach a second synthetic student name for librarian queue realism
        Student guest = new Student();
        guest.setUserId("DEMO-GUEST-STU");
        guest.setStudentId("STU-DEMO-02");
        User guestUser = new User();
        guestUser.setUserId("DEMO-GUEST-STU");
        guestUser.setFullName("Hassan Ali (Demo Guest)");
        guestUser.setEmail("guest.demo@library.demo");
        guestUser.setPasswordHash("demo");
        guestUser.setUserRole(UserRole.STUDENT);
        guestUser.setAccountStatus(AccountStatus.active);
        guest.setUser(guestUser);
        guest.setProgram("Software Engineering");
        guest.setMaxBorrowLimit(3);
        guest.setCanBorrow(true);
        pendingOther.setStudent(guest);
        pendingLibrarianRequests.add(pendingOther);

        BorrowRecord active = loan("DLOAN01", approvedReq, cleanCode, loanCopy, LocalDate.now().plusDays(5), 1);
        activeLoans.add(active);

        BorrowRequest overdueReq = request("DREQ04", introAlgo, BorrowRequestStatus.APPROVED, 14, now.minus(30, ChronoUnit.DAYS));
        overdueReq.setDueDate(LocalDate.now().minusDays(4));
        overdueReq.setProcessedBy(demoLibrarian);
        BorrowRecord overdue = loan("DLOAN02", overdueReq, introAlgo, overdueCopy, LocalDate.now().minusDays(4), 0);
        overdueLoans.add(overdue);
        activeLoans.add(overdue);

        Fine unpaid = new Fine();
        unpaid.setFineId("DFINE01");
        unpaid.setBorrowRecord(overdue);
        unpaid.setStudent(demoStudent);
        unpaid.setAmount(new BigDecimal("240.00"));
        unpaid.setDaysLate(4);
        unpaid.setStatus(FineStatus.UNPAID);
        unpaid.setIssuedAt(now.minus(1, ChronoUnit.DAYS));
        unpaid.setNotes("Demo overdue fine for Algorithms");
        unpaid.setWaivedAmount(BigDecimal.ZERO);
        fines.add(unpaid);

        Fine paid = new Fine();
        paid.setFineId("DFINE02");
        paid.setBorrowRecord(active);
        paid.setStudent(demoStudent);
        paid.setAmount(new BigDecimal("100.00"));
        paid.setDaysLate(2);
        paid.setStatus(FineStatus.PAID);
        paid.setIssuedAt(now.minus(40, ChronoUnit.DAYS));
        paid.setResolvedAt(now.minus(38, ChronoUnit.DAYS));
        paid.setResolvedBy(demoLibrarian);
        paid.setNotes("Paid at desk (demo)");
        paid.setWaivedAmount(BigDecimal.ZERO);
        fines.add(paid);

        Reservation waiting = new Reservation();
        waiting.setReservationId("DRES01");
        waiting.setStudent(demoStudent);
        waiting.setBook(designPatterns);
        waiting.setStatus(ReservationStatus.PENDING);
        waiting.setQueuePosition(1);
        waiting.setRequestedDurationDays(14);
        waiting.setCreatedAt(now.minus(3, ChronoUnit.DAYS));
        reservations.add(waiting);

        Reservation ready = new Reservation();
        ready.setReservationId("DRES02");
        ready.setStudent(demoStudent);
        ready.setBook(databaseSys);
        ready.setStatus(ReservationStatus.READY);
        ready.setQueuePosition(1);
        ready.setRequestedDurationDays(21);
        ready.setCreatedAt(now.minus(8, ChronoUnit.DAYS));
        ready.setNotifiedAt(now.minus(1, ChronoUnit.DAYS));
        ready.setExpiresAt(now.plus(2, ChronoUnit.DAYS));
        reservations.add(ready);

        adminUserRows.add(view(demoStudentUser, DemoAccounts.STUDENT.password(), DemoAccounts.STUDENT.userId()));
        adminUserRows.add(view(demoLibrarianUser, DemoAccounts.LIBRARIAN.password(), DemoAccounts.LIBRARIAN.userId()));
        adminUserRows.add(view(demoAdminUser, DemoAccounts.ADMIN.password(), DemoAccounts.ADMIN.userId()));
    }

    public List<Book> books(String query) {
        if (query == null || query.isBlank()) {
            return List.copyOf(books);
        }
        String q = query.trim().toLowerCase(Locale.ROOT);
        return books.stream()
                .filter(
                        b ->
                                contains(b.getTitle(), q)
                                        || contains(b.getAuthor(), q)
                                        || contains(b.getCategory(), q)
                                        || contains(b.getIsbn(), q)
                                        || contains(b.getBookId(), q))
                .collect(Collectors.toList());
    }

    public List<Book> allBooks() {
        return List.copyOf(books);
    }

    public List<BorrowRequest> studentRequests() {
        return List.copyOf(studentRequests);
    }

    public List<BorrowRequest> pendingLibrarianRequests() {
        return List.copyOf(pendingLibrarianRequests);
    }

    public List<BorrowRecord> activeLoans() {
        return List.copyOf(activeLoans);
    }

    public List<BorrowRecord> overdueLoans() {
        return List.copyOf(overdueLoans);
    }

    public List<Fine> finesForStudent() {
        return List.copyOf(fines);
    }

    public List<Fine> finesByFilter(String filter) {
        if ("all".equalsIgnoreCase(filter)) {
            return List.copyOf(fines);
        }
        return fines.stream().filter(f -> f.getStatus() == FineStatus.UNPAID).collect(Collectors.toList());
    }

    public List<Reservation> reservationsForStudent() {
        return List.copyOf(reservations);
    }

    public List<Reservation> reservationsByFilter(String filter) {
        String f = filter == null ? "ready" : filter.toLowerCase(Locale.ROOT);
        if ("all".equals(f)) {
            return List.copyOf(reservations);
        }
        if ("expired".equals(f)) {
            return reservations.stream()
                    .filter(r -> r.getStatus() == ReservationStatus.EXPIRED)
                    .collect(Collectors.toList());
        }
        return reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.READY)
                .collect(Collectors.toList());
    }

    public List<AdminUserAccountView> adminUserRows() {
        return List.copyOf(adminUserRows);
    }

    public ReportService.FineReport fineReport() {
        return new ReportService.FineReport(
                1,
                0,
                1,
                0,
                0,
                new BigDecimal("240.00"),
                BigDecimal.ZERO,
                new BigDecimal("100.00"),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                new BigDecimal("100.00"),
                BigDecimal.ZERO);
    }

    public ReportService.ActivityReport activityReport() {
        return new ReportService.ActivityReport(3, activeLoans.size() - overdueLoans.size(), 12, overdueLoans.size());
    }

    private static boolean contains(String value, String q) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(q);
    }

    private static User userFrom(DemoAccount account) {
        User u = new User();
        u.setUserId(account.userId());
        u.setFullName(account.fullName());
        u.setEmail(account.email());
        u.setPasswordHash("demo-in-memory");
        u.setUserRole(account.role());
        u.setAccountStatus(AccountStatus.active);
        return u;
    }

    private static AdminUserAccountView view(User user, String password, String plainId) {
        return new AdminUserAccountView(user, password, plainId, RequestStatus.approved, Instant.now().minus(30, ChronoUnit.DAYS), null);
    }

    private Book book(
            String id,
            String title,
            String author,
            String category,
            String isbn,
            int total,
            int available,
            int fine,
            int maxDays) {
        Book b = new Book();
        b.setBookId(id);
        b.setTitle(title);
        b.setAuthor(author);
        b.setCategory(category);
        b.setIsbn(isbn);
        b.setTotalCopies(total);
        b.setAvailableCopies(available);
        b.setFinePerDayPkr(fine);
        b.setFinePerDay(BigDecimal.valueOf(fine));
        b.setMaxBorrowDays(maxDays);
        b.setCreatedAt(Instant.now().minus(60, ChronoUnit.DAYS));
        b.setUpdatedAt(Instant.now().minus(2, ChronoUnit.DAYS));
        return b;
    }

    private static BookCopy copy(String id, Book book, String isbnCode, int number, boolean available) {
        BookCopy c = new BookCopy();
        c.setCopyId(id);
        c.setBook(book);
        c.setIsbnCode(isbnCode);
        c.setCopyNumber(number);
        c.setAvailable(available);
        return c;
    }

    private BorrowRequest request(
            String id, Book book, BorrowRequestStatus status, int days, Instant requestedAt) {
        BorrowRequest r = new BorrowRequest();
        r.setRequestId(id);
        r.setBook(book);
        r.setStudent(demoStudent);
        r.setStatus(status);
        r.setRequestedAt(requestedAt);
        r.setRequestedDurationDays(days);
        return r;
    }

    private BorrowRecord loan(
            String id, BorrowRequest request, Book book, BookCopy copy, LocalDate due, int renewCount) {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(id);
        record.setBorrowRequest(request);
        record.setBook(book);
        record.setCopy(copy);
        record.setStudent(demoStudent);
        record.setIssuedBy(demoLibrarian);
        record.setIssuedAt(Instant.now().minus(20, ChronoUnit.DAYS));
        record.setDueDate(due);
        record.setRenewCount(renewCount);
        if (renewCount > 0) {
            record.setOriginalDueDate(due.minusDays(14));
            record.setLastRenewedAt(Instant.now().minus(6, ChronoUnit.DAYS));
        }
        return record;
    }
}
