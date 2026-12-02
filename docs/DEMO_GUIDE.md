# Library_MS — demo guide

## Live
- Live app (SnapDeploy): https://libraryms.containers.snapdeploy.app
- Repository: https://github.com/rohaan2802/Library_MS
- GitHub Pages: https://rohaan2802.github.io/Library_MS/

## Local
1. Configure MySQL in `LibraryManagementSystem/LibraryMS/src/main/resources/application.properties`.
2. Double-click `run.bat` (or run `run-local.ps1`).
3. Browser opens `http://127.0.0.1:8081/login`.

## Demo accounts (in-memory)
| Role | Email | Password |
|------|-------|----------|
| Student | demo.student@library.demo | Demo@1234 |
| Librarian | demo.librarian@library.demo | Demo@1234 |
| Admin | demo.admin@library.demo | Demo@1234 |

Suggested path: Student books → loans → Librarian approvals/returns/fines → Admin users/reports.
