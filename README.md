<div align="center">

# Library_MS

**Multi-role Library Management System (Admin · Librarian · Student) — Java 17, Spring Boot, Thymeleaf, Spring Security, MySQL — with SnapDeploy live demo and a recruiter Pages site.**

[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://github.com/rohaan2802/Library_MS)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://github.com/rohaan2802/Library_MS)
[![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://github.com/rohaan2802/Library_MS)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://github.com/rohaan2802/Library_MS)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-Session-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)](https://github.com/rohaan2802/Library_MS)
[![Live Demo](https://img.shields.io/badge/Live%20Demo-SnapDeploy-0F4C81?style=for-the-badge&logo=googlecloud&logoColor=white)](https://libraryms.containers.snapdeploy.app)
[![GitHub Pages](https://img.shields.io/badge/GitHub%20Pages-Site-222?style=for-the-badge&logo=githubpages&logoColor=white)](https://rohaan2802.github.io/Library_MS/)
[![Responsive](https://img.shields.io/badge/UI-Responsive-0F766E?style=for-the-badge&logo=css3&logoColor=white)](https://github.com/rohaan2802/Library_MS)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)](LICENSE)

</div>

---

## Live Links

| What | Link |
|------|------|
| Live application (SnapDeploy) | [https://libraryms.containers.snapdeploy.app](https://libraryms.containers.snapdeploy.app) |
| Repository | [https://github.com/rohaan2802/Library_MS](https://github.com/rohaan2802/Library_MS) |
| GitHub Pages | [https://rohaan2802.github.io/Library_MS/](https://rohaan2802.github.io/Library_MS/) |

---

## Table of Contents

1. [Live Links](#live-links)
2. [Overview](#overview)
3. [Feature Highlights](#feature-highlights)
4. [What's Inside](#whats-inside)
5. [Project Breakdown](#project-breakdown)
6. [Folder Structure](#folder-structure)
7. [Setup & Local Demo](#setup--local-demo)
8. [Results & Verification](#results--verification)
9. [Limitations](#limitations)
10. [Screenshots](#screenshots)
11. [About the Author](#about-the-author)

---

## Overview

Library_MS is a campus-style library portal. Students browse and request titles, librarians run circulation (issue/return, fines, reservations), and admins approve registrations and read operational reports.

**Stack:** Java 17 · Spring Boot 3.5 · Spring MVC + Thymeleaf · Spring Security (session auth) · Spring Data JPA / Hibernate · MySQL 8 · responsive shared CSS/JS.

**Demo design:** three named demo accounts on the login page share password `Demo@1234`. Their sample catalog/loan/fine rows stay **in memory only** and never write into MySQL or appear for real signed-in users.

**Inputs:** datasource settings in `LibraryManagementSystem/LibraryMS/src/main/resources/application.properties` (or cloud env vars), optional SQL under app `docs/` / `DB_BackUP/`, and role actions in the UI.

**Methods:** controllers + services enforce borrowing rules, reservation queues, fine status changes, receipts, and report aggregates; live-updates JS refreshes status while pausing during active interaction.

**Outputs:** role dashboards/tables, receipts, admin reports, SnapDeploy live site, and 24 framed figures in `assets/screenshots/` (1440×900) with matching `assets/thumbs/` previews (960×600) used by both this README and the Pages gallery.

---

## Feature Highlights

- Role-based Student / Librarian / Admin portals
- Catalog search, borrow requests, issue/return, undo-return, renewals
- Reservation queue with fulfill / cancel flows
- Fine lifecycle, adjustments, and receipts
- Admin user management, pending registrations, and reports
- In-memory demo accounts for safe recruiter walkthroughs
- Responsive tables (parent horizontal scroll on mobile)
- `run.bat` / `run-local.ps1` local launcher that opens the browser

---

## What's Inside

| Section | Folder | Contents |
|---------|--------|----------|
| Application | [`LibraryManagementSystem/LibraryMS`](LibraryManagementSystem/LibraryMS) | Maintained Maven project (`pom.xml`), Java sources (including `com.library.demo`), templates, static assets, tests |
| Schema & QA | [`LibraryManagementSystem/LibraryMS/docs`](LibraryManagementSystem/LibraryMS/docs) | SQL schema, ERD images, testing / QA documents |
| DB backup | [`LibraryManagementSystem/DB_BackUP`](LibraryManagementSystem/DB_BackUP) | MySQL dump for restore |
| Final report | [`Final_Project_Report`](Final_Project_Report) | `FinalReport.pdf` |
| Pages site | [`index.html`](index.html), [`assets/`](assets) | Recruiter webpage, CSS/JS, screenshots |
| Local run | [`run.bat`](run.bat), [`run-local.ps1`](run-local.ps1) | Starts the app and opens the default browser |
| Deploy stubs | root `Dockerfile`, `render.yaml`, `docker-entrypoint.sh` | Container / host helpers |

---

## Project Breakdown

### Student portal
Search books, borrow requests, my loans (renew), reservations, fines — `demo.student@library.demo`.

### Librarian portal
Catalog management, borrow approvals, active loans (return / undo), fines desk + receipts, reservation fulfillment — `demo.librarian@library.demo`.

### Admin portal
Pending registrations, all users, reports (fines, overdue, issued, activity) — `demo.admin@library.demo`.

---

## Folder Structure

```
Library_MS/
├── LibraryManagementSystem/
│   ├── LibraryMS/                 # Spring Boot app (pom.xml)
│   │   ├── src/main/java/
│   │   ├── src/main/resources/
│   │   ├── src/test/java/
│   │   ├── docs/
│   │   └── pom.xml
│   └── DB_BackUP/
├── Final_Project_Report/
│   └── FinalReport.pdf
├── assets/
│   ├── css/style.css
│   ├── js/main.js
│   ├── screenshots/               # 24 × 1440×900
│   └── thumbs/                    # 24 × 960×600
├── docs/
├── index.html
├── run.bat
├── run-local.ps1
└── README.md
```

GitHub repository name remains **Library_MS**.

---

## Setup & Local Demo

### Prerequisites
- JDK 17+
- Maven 3.9+
- MySQL 8 database matching your datasource settings

### One-click (Windows)

```powershell
.\run.bat
# or
powershell -File .\run-local.ps1
```

Opens `http://127.0.0.1:8081/login` in your default browser after startup begins.

### Manual

```powershell
cd LibraryManagementSystem\LibraryMS
mvn -DskipTests spring-boot:run "-Dspring-boot.run.jvmArguments=-Dserver.address=0.0.0.0"
```

### Live cloud demo
Use [https://libraryms.containers.snapdeploy.app](https://libraryms.containers.snapdeploy.app) — prefer login demo cards for a guided walkthrough.

### Pages site
Open [`index.html`](index.html) locally or visit the GitHub Pages URL after publishing.

---

## Results & Verification

| Check | Status |
|-------|--------|
| SnapDeploy live URL | Linked for review |
| Local `spring-boot:run` / demo logins | Verified during screenshot capture |
| 24 full screenshots @ 1440×900 | Present |
| 24 thumbs @ 960×600 | Present |
| README ↔ Pages gallery parity | Same files, captions, order |
| `run.bat` / `run-local.ps1` | Included at repo root |

---

## Limitations

- Real persistence needs a working MySQL instance.
- Demo rows are ephemeral by design and will not appear in database dumps.
- Do not commit datasource passwords or encryption secrets.
- Build output under `target/` stays out of Git (see `.gitignore`).

---

## Screenshots

Same set as the [Pages gallery](index.html#gallery). Each figure sits under its own heading — left-aligned, slightly larger.

### 1. Database ERD

<p align="left"><img src="assets/screenshots/01_database_erd.png" alt="Database ERD" width="1000"></p>

### 2. Login with demo accounts

<p align="left"><img src="assets/screenshots/02_login_demo.png" alt="Login with demo accounts" width="1000"></p>

### 3. Student dashboard

<p align="left"><img src="assets/screenshots/03_student_dashboard.png" alt="Student dashboard" width="1000"></p>

### 4. Student search books

<p align="left"><img src="assets/screenshots/04_student_books.png" alt="Student search books" width="1000"></p>

### 5. Student my loans

<p align="left"><img src="assets/screenshots/05_student_my_loans.png" alt="Student my loans" width="1000"></p>

### 6. Student borrow requests

<p align="left"><img src="assets/screenshots/06_student_borrow_requests.png" alt="Student borrow requests" width="1000"></p>

### 7. Student reservations

<p align="left"><img src="assets/screenshots/07_student_reservations.png" alt="Student reservations" width="1000"></p>

### 8. Student fines

<p align="left"><img src="assets/screenshots/08_student_fines.png" alt="Student fines" width="1000"></p>

### 9. Librarian dashboard

<p align="left"><img src="assets/screenshots/09_librarian_dashboard.png" alt="Librarian dashboard" width="1000"></p>

### 10. Librarian catalog

<p align="left"><img src="assets/screenshots/10_librarian_books.png" alt="Librarian catalog" width="1000"></p>

### 11. Librarian borrow requests

<p align="left"><img src="assets/screenshots/11_librarian_borrow_requests.png" alt="Librarian borrow requests" width="1000"></p>

### 12. Librarian active loans

<p align="left"><img src="assets/screenshots/12_librarian_active_loans.png" alt="Librarian active loans" width="1000"></p>

### 13. Librarian fines desk

<p align="left"><img src="assets/screenshots/13_librarian_fines.png" alt="Librarian fines desk" width="1000"></p>

### 14. Librarian reservations

<p align="left"><img src="assets/screenshots/14_librarian_reservations.png" alt="Librarian reservations" width="1000"></p>

### 15. Admin dashboard

<p align="left"><img src="assets/screenshots/15_admin_dashboard.png" alt="Admin dashboard" width="1000"></p>

### 16. Admin all users

<p align="left"><img src="assets/screenshots/16_admin_users.png" alt="Admin all users" width="1000"></p>

### 17. Admin pending registrations

<p align="left"><img src="assets/screenshots/17_admin_pending_registrations.png" alt="Admin pending registrations" width="1000"></p>

### 18. Admin fines report

<p align="left"><img src="assets/screenshots/18_admin_report_fines.png" alt="Admin fines report" width="1000"></p>

### 19. Admin overdue report

<p align="left"><img src="assets/screenshots/19_admin_report_overdue.png" alt="Admin overdue report" width="1000"></p>

### 20. Admin issued books report

<p align="left"><img src="assets/screenshots/20_admin_report_issued.png" alt="Admin issued books report" width="1000"></p>

### 21. DemoAccounts source

<p align="left"><img src="assets/screenshots/21_demo_accounts_source.png" alt="DemoAccounts source" width="1000"></p>

### 22. Mobile login

<p align="left"><img src="assets/screenshots/22_mobile_login.png" alt="Mobile login" width="1000"></p>

### 23. Mobile student navigation

<p align="left"><img src="assets/screenshots/23_mobile_student_nav.png" alt="Mobile student navigation" width="1000"></p>

### 24. Mobile student books

<p align="left"><img src="assets/screenshots/24_mobile_student_books.png" alt="Mobile student books" width="1000"></p>

---

## About the Author

**Mohammad Rohaan**  
BS Computer Science – FAST-NUCES

- GitHub: [@rohaan2802](https://github.com/rohaan2802)
- Email: [m.rohaanarshad@gmail.com](mailto:m.rohaanarshad@gmail.com)

If this project helps your review, a ⭐ on the repository is appreciated.
