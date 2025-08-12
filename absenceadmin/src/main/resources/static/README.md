# AbsenceAdmin

AbsenceAdmin is a Spring Boot application for managing employee absence requests, approvals, and tracking.  
It provides RESTful APIs for employees and managers, and a simple frontend for interacting with the system.

---

## Features

- Employee vacation/absence request submission
- Manager approval/rejection of requests
- Absence balance tracking
- Role-based access control (Employee/Manager)
- OpenAPI (Swagger) documentation
- Simple HTML frontend for API testing

---

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+

### Setup

1. **Clone the repository:**
   ```sh
   git clone https://github.com/nsuku0/absenceadmin.git
   cd absenceadmin
   ```

2. **Build and run the application:**
   ```sh
   mvn spring-boot:run
   ```
   The app will start on [http://localhost:8080](http://localhost:8080).

---

## API Documentation

- **Swagger UI:**  
  Visit [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)  
  or [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)  
  to explore and test the APIs interactively.

---

## Testing the APIs via Frontend

The project includes simple HTML files under `src/main/resources/static` for manual API testing:

- **home.html**: Shows user info and remaining absence days.
- **my-requests.html**: View and filter your absence requests.

### How to Use

1. **Start the application** (see Setup above).
2. **Open your browser** and go to:
   - [http://localhost:8080/home.html](http://localhost:8080/home.html)
   - [http://localhost:8080/my-requests.html](http://localhost:8080/my-requests.html)
3. **Login/Register** as needed (use `/api/auth/register` endpoint or your own login page).
4. **Interact** with the UI to test API features:
   - Submit requests, view balances, filter requests, and logout.

> **Note:** The HTML files use JavaScript to call the backend APIs. Make sure you are authenticated to access protected endpoints.

---

## Running Tests

To run all backend unit and integration tests:
```sh
mvn test
```

---

## Technologies

- Spring Boot
- Spring Security
- Spring Data JPA
- H2 Database (default, for development)
- springdoc-openapi (Swagger UI)
- HTML/CSS/JavaScript (for static frontend)

---

## License

MIT

---

## Contact

For questions or contributions, open an issue or pull request on the repository.