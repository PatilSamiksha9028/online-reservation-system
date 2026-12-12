# Online Reservation System

A desktop train-ticket reservation app built with **Java Swing**, **JDBC** and **SQLite**.
Users log in, book tickets (a unique 10-digit PNR is generated), and cancel bookings by PNR.

## Features

- **Login form** with username/password; invalid credentials show "Access Denied"
- **Reservation form**: passenger name, train number, train name (auto-filled from train number), class type, date of journey, source and destination
- **Book Ticket** saves to SQLite and generates a unique PNR, then shows a confirmation dialog
- **Cancellation form**: enter PNR, **Fetch** shows full booking details, **Confirm Cancellation** asks "Are you sure?" and deletes the booking
- **Input validation**: required fields, numeric train number, strict `dd-MM-yyyy` date (no past or impossible dates), source and destination must differ, 10-digit PNR
- **Security**: all SQL uses `PreparedStatement` (SQL injection safe); passwords stored as SHA-256 hashes

## Requirements

- JDK 17 or newer
- Maven 3.8+ (SQLite needs no separate server; the driver is downloaded by Maven)

## Build and run

```bash
mvn clean package
java -jar target/online-reservation-system.jar
```

The database file `reservation.db` is created automatically in the folder you run the app from,
with demo users and trains.

### Demo logins

| Username | Password   |
|----------|------------|
| admin    | admin123   |
| user     | user123    |

### Sample train numbers

`12951` Mumbai Rajdhani, `12301` Howrah Rajdhani, `12002` Bhopal Shatabdi, `12627` Karnataka Express,
`11029` Koyna Express, `12137` Punjab Mail (more are seeded in `Database.java`).

## Project structure

```
src/main/java/com/reservation/
├── Main.java                  # entry point
├── db/Database.java           # SQLite connection, schema, seed data
├── model/Reservation.java     # booking entity
├── dao/                       # JDBC data access (PreparedStatement)
│   ├── UserDao.java
│   ├── TrainDao.java
│   └── ReservationDao.java
├── util/
│   ├── Validator.java         # input validation
│   └── PasswordUtil.java      # SHA-256 hashing
└── ui/                        # Swing GUI
    ├── LoginFrame.java
    ├── MainFrame.java
    ├── ReservationPanel.java
    └── CancellationPanel.java
```

## Database schema

- `users(id, username, password_hash)`
- `trains(train_no, train_name)`
- `reservations(pnr PK, passenger_name, train_no, train_name, class_type, journey_date, source, destination, booked_by, booked_at)`

## Pushing to GitHub

```bash
cd online-reservation-system
git init
git add .
git commit -m "Online Reservation System: Swing + JDBC + SQLite"
git branch -M main
git remote add origin https://github.com/<your-username>/online-reservation-system.git
git push -u origin main
```

## Notes

- To add trains, insert into the `trains` table (or extend `seedTrains` in `Database.java`).
- For production use, replace SHA-256 with a salted slow hash such as bcrypt or PBKDF2.
