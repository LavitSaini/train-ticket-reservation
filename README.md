# Train Ticket Reservation System

Java Servlets + JDBC + PostgreSQL web app (Maven WAR, Java 8, Tomcat 9). The repository includes a Dockerfile and Render Blueprint for a free demo deployment with Neon.

## Setup

1. Create a PostgreSQL database (Neon works for a hosted demo).
2. In Neon SQL Editor, run `sql/schema.sql` once against the new database. Do not run `sql/upgrade.sql` on a new database.
3. The app reads `DB_URL`, `DB_USER`, and `DB_PASSWORD` from its environment. For local development, `src/main/resources/application.properties` points to PostgreSQL on `localhost:5432`.
4. To build locally, run `mvn clean package`; Maven creates `target/TrainBook.war`.

## Deploy to Render with Neon

1. Push this repository to GitHub with `pom.xml`, `Dockerfile`, and `render.yaml` at the repository root.
2. In Render, choose **New → Blueprint**, connect this GitHub repository, and apply the Blueprint. It creates the Docker web service on Render's free plan in Singapore.
3. When prompted for the database variables, enter values from Neon:
   - `DB_URL`: `jdbc:postgresql://YOUR_NEON_HOST/neondb?sslmode=require`
   - `DB_USER`: the Neon database role shown in the Connect panel
   - `DB_PASSWORD`: the password for that Neon role
4. Let Render build and deploy. Open the service's `onrender.com` URL; `/` redirects to the login page.

The connection URL must use the `jdbc:postgresql://` format. Replace `YOUR_NEON_HOST` and `neondb` with the host and database name shown by Neon if they differ.

Demo admin login: `admin@railway.com` / `admin123`. Customers can register from the login page.

## Structure

- `beans` – TrainBean, UserBean, HistoryBean, TrainException
- `service` – TrainService, UserService, BookingService (JDBC data access + business logic)
- `utility` – DBUtil (connection), Util, Layout
- `servlets` – Login, Register, Logout, Home, Train, Book, Profile, Admin, and reports

## Features

- Ticket cancellation and simulated refund calculation
- Printable e-ticket with transaction id / PNR for each booking
- Admin dashboard and reports
- Train search and availability
- Booking validation and transactional seat updates

Payments are simulated; the app does not charge a payment method or issue real refunds.
