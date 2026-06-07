# Concert Ticketing System

A Spring Boot application for managing concert ticket sales with JWT authentication and QR code generation via OpenFeign.

## Features

- **JWT Authentication**: Stateless authentication with access tokens (15 min) and refresh tokens (7 days)
- **Token Revocation**: Database-based token revocation tracking
- **Stream API**: All data processing uses Java Stream API (no arrays or traditional loops in services)
- **OpenFeign Integration**: External QR code generation service with fallback handling
- **Ticket Management**: View available tickets grouped by concert
- **Booking System**: Checkout with automatic QR code generation

## Technology Stack

- Spring Boot 4.0.6
- Spring Security
- Spring Data JPA
- MySQL
- OpenFeign
- JWT (jjwt)
- Lombok
- Java 17

## Database Schema

- `fan_account`: User accounts with email, password, full name, and role
- `auth_session`: Refresh token tracking with revocation status
- `concert`: Concert information (name, date, location)
- `ticket_category`: Ticket categories with pricing and availability
- `booking_order`: Order records with QR code URLs and status
- `booking_item`: Individual ticket items within orders

## API Endpoints

### Authentication
- `POST /api/concert/auth/login` - Login and receive tokens
- `POST /api/concert/auth/refresh` - Refresh access token
- `POST /api/concert/auth/logout` - Revoke all tokens for current user

### Tickets
- `GET /api/concert/tickets/available` - Get available tickets grouped by concert

### Bookings (Requires Authentication)
- `POST /api/concert/bookings/checkout` - Create booking and generate QR code

## Configuration

Update `src/main/resources/application.properties`:
- Database URL, username, and password
- JWT secret key
- Token expiration times

## Running the Application

1. Ensure MySQL is running and create the database:
```sql
CREATE DATABASE concert_ticketing;
```

2. Update database credentials in `application.properties`

3. Run the application:
```bash
./gradlew bootRun
```

The application will start on port 8080.

## Sample Usage

### Login
```bash
curl -X POST http://localhost:8080/api/concert/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"fan@example.com","password":"password"}'
```

### Get Available Tickets
```bash
curl http://localhost:8080/api/concert/tickets/available
```

### Checkout (Requires Bearer Token)
```bash
curl -X POST http://localhost:8080/api/concert/bookings/checkout \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access_token>" \
  -d '{"items":[{"ticketCategoryId":1,"quantity":2}]}'
```

## Stream API Usage

All service layer operations use Java Stream API:
- Filtering available tickets
- Grouping tickets by concert
- Calculating total order amounts
- Processing booking items
- Revoking tokens on logout

## OpenFeign Fallback

If the QR code generation service fails, the booking is still created with status `PENDING_QR` and `qrCodeUrl` set to null. The order can be retried later.
