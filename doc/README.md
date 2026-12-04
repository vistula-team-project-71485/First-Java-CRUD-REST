# Screenshots

| File | What it shows |
|------|---------------|
| `01-app-running.png` | Application started locally (console log "Started FirstJavaCrudRestApplication") and the GUI at http://localhost:8080 |
| `02-get-all.png` | `GET /api/customers` → 200 OK |
| `03-get-by-id.png` | `GET /api/customers/1` → 200 OK |
| `04-post.png` | `POST /api/customers` → 201 Created |
| `05-put.png` | `PUT /api/customers/1` → 200 OK |
| `06-delete.png` | `DELETE /api/customers/2` → 204 No Content |
| `07-filter.png` | `GET /api/customers?name=John` → 200 OK, filtered list |
| `08-error-404.png` | `GET /api/customers/999` → 404 Not Found |
| `09-error-400.png` | `POST /api/customers` with invalid data → 400 Bad Request |
| `10-info.png` | `GET /api/info` → 200 OK |
| `11-statistics.png` | `GET /api/customers/statistics` → 200 OK (partner's endpoint) |
| `12-tests.png` | All tests passing (`mvn test` or IntelliJ test runner) |
