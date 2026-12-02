# 🚕 Spritztour
A desktop ride hailing app built with Java Swing that is based in **Cebu, Philippines**. Users can book rides with real time road routing, fare estimation, and simulated trip tracking, or switch to Driver Mode to accept and complete passenger requests.

<p align="center">
  <img width="311" height="176" alt="logo" src="https://github.com/user-attachments/assets/7ab5ba61-1a43-43ba-bfb2-9cff2a6e57b0" />
</p>

> **Geographic Scope & Location Notice:**  
> Spritztour operates **exclusively within Cebu, Philippines**. When booking a ride, please enter **specific landmarks, establishments, or street addresses within Cebu** (e.g., *CIT-U*, *Ayala Center*, *IT Park*, *SM Seaside City*). Broad or vague locations, like provinces or generic region names, may fail geocoding lookup and will not be registered.<img width="311"

---

## Group Members
- **Dylan Brandon V. King**
- **Alfonso Jose C. Menchavez**
- **Charles N. Montehermoso**
- **Jacques Andre W. Ong**

---

## Key Features
- Account registration and login are backed by CSV storage.
- The ability to switch between **Passenger Mode** and **Driver Mode**.
- Live OpenStreetMap tile rendering via `JXMapViewer2` with OSRM road path calculation.
- Distance-based fare calculation for Cars and Motorcycles, animated vehicle movement with directional rotation along the route, and automated trip completion receipts.
- Supports Cash, E-Wallet (11 digit `09#########` validation with account pre-fill), and Credit/Debit Card.
- Automatically caches geocoded coordinates (`locations.csv`) and road routes (`routes.csv`) to minimize external API calls, speed up repeat lookups, and have more flexibility for working offline.
  
<img width="1920" height="1026" alt="login" src="https://github.com/user-attachments/assets/d8c4a347-a1f3-44b3-a4c7-34c1e43c5608" />
<img width="1920" height="1023" alt="User" src="https://github.com/user-attachments/assets/c9ceb848-4041-4995-add1-3d93c33c67d7" />
<img width="1920" height="1028" alt="Driver" src="https://github.com/user-attachments/assets/5638ea6e-90d9-46ca-b89a-ee045765c02c" />

---

## Technologies & APIs Used
- Java (JDK 17+)
- Java Swing UI Designer
- [FlatLaf](https://www.formdev.com/flatlaf/)
- [JXMapViewer2](https://github.com/msteiger/jxmapviewer2)
- [OpenStreetMap (Nominatim)](https://www.openstreetmap.org/#map=5/13.02/121.77)
- [Open Source Routing Machine (OSRM)](https://project-osrm.org/)

---

## How to Run
1. **Clone or download** the repository and open the project in **IntelliJ IDEA** (or your preferred Java IDE).
2. Ensure all required libraries (`flatlaf`, `jxmapviewer2`, and dependencies) are linked in your project classpath.
3. Locate **`Main.java`** inside the `src` folder.
4. Right-click **`Main.java`** and select **Run 'Main.main()'**.

---

## Object-Oriented Programming Principles

**Encapsulation**
- Classes (`User`, `Driver`, `Ride`, `Location`, `Payment`) keep fields `private` and enforce validation rules inside constructors and setters (e.g., Location validates latitude and longitude coordinate bounds and EwalletPayment enforces the 09######### phone format").

**Inheritance**
- `Driver` extends `User` to inherit core account attributes while adding vehicle type, plate number, and availability status. `CarRide` and `MotorRide` extend `Ride`, while `CardPayment`, `EwalletPayment`, and `CashPayment` extend `Payment`.

**Polymorphism**
- `MainpageUser` and `MainpageDriver` interact with `Ride` and `Payment` references uniformly; fare rates, trip durations, vehicle icons, and payment validation execute dynamically based on the concrete subclass instantiated at runtime.

**Abstraction**
- Abstract classes (`Ride`, `Payment`) define shared contracts and workflows while hiding subclass-specific pricing formulas and validation rules behind clean method calls.

---

## Design Patterns Used

### 1. Creational Pattern — Abstract Factory Method
- **Where it's used:** `PaymentFactory` and `User.bookRide()`
- **How it works:** `PaymentFactory` instantiates a `CashPayment`, `CardPayment`, or `EwalletPayment` depending on the user's chosen payment method. Similarly, `User.bookRide()` returns either a `CarRide` or `MotorRide` based on the user's selected vehicle type.

### 2. Structural Pattern — Decorator
- **Where it's used:** Custom route overlays on `JXMapViewer` and scrollable ride card containers (`spAvailableRides`).
- **How it works:** `JScrollPane` wraps `pnlRideList` to dynamically add vertical scrolling behavior without altering the underlying `JPanel` layout. Furthermore, custom `Painter<JXMapViewer>` layers route polylines, pickup/dropoff pins, and rotated vehicle sprites on top of the base map component.

### 3. Structural Pattern — Facade
- **Where it's used:** `MainpageUser.handleBookRide()` (calling `searchLocation()` and `getRoadRoute()`).
- **How it works:** Instead of forcing the booking workflow to manage CSV file readers, HTTP connections to OpenStreetMap Nominatim, OSRM routing endpoints, and JSON parsing directly, `searchLocation()` and `getRoadRoute()` act as facades, checking local CSV caches (`locations.csv`, `routes.csv`) first, falling back to the external APIs when needed, and returning clean `Location` and `GeoPosition` objects.

---

## UML Class Diagram

```mermaid
classDiagram
    class PaymentGateway {
        <<interface>>
        +processPayment() boolean
        +getPaymentMethodName() String
    }

    class Payment {
        <<abstract>>
        -double amount
        -String status
        +markPaid() void
        +getStatus() String
        +getAmount() double
        +setAmount(double amount) void
    }

    class CashPayment {
        +processPayment() boolean
        +getPaymentMethodName() String
    }

    class CardPayment {
        -String cardNumber
        +processPayment() boolean
        +getPaymentMethodName() String
    }

    class EwalletPayment {
        -String accountNumber
        +processPayment() boolean
        +getPaymentMethodName() String
    }

    class PaymentFactory {
        +createPayment(String method, double amount, String accountDetails)$ Payment
    }

    class User {
        -String name
        -String email
        -String contactNum
        -Ride activeRide
        +bookRide(Location pickup, Location dropoff, boolean isCar) Ride
        +getName() String
        +getContactNum() String
        +getEmail() String
        +setActiveRide(Ride activeRide) void
    }

    class Driver {
        -String vehicleType
        -String plateNumber
        -boolean isAvailable
        +acceptRide(Ride ride) void
        +getVehicleType() String
        +getPlateNumber() String
        +isAvailable() boolean
        +setVehicleType(String vehicleType) void
        +setPlateNumber(String plateNumber) void
        +setAvailable(boolean available) void
    }

    class Location {
        -String address
        -double longitude
        -double latitude
        +getDistanceTo(Location other) double
        +getAddress() String
        +getLongitude() double
        +getLatitude() double
        +setAddress(String address) void
        +setLongitude(double longitude) void
        +setLatitude(double latitude) void
    }

    class Ride {
        <<abstract>>
        -User passenger
        -Driver driver
        -Location pickUpLoc
        -Location dropOffLoc
        -double distanceKm
        -double fareAmount
        -String status
        +calculateFare()* double
        +getTripDuration()* int
        +getVehicleStepMs()* int
        +startRide() void
        +getDriver() Driver
        +getPassenger() User
        +getPickUpLoc() Location
        +getDropOffLoc() Location
        +getDistanceKm() double
        +getFareAmount() double
        +getStatus() String
        +setDriver(Driver driver) void
        +setDistanceKm(double distanceKm) void
        +setFareAmount(double fareAmount) void
        +setStatus(String status) void
    }

    class CarRide {
        -double BASE_FARE
        -double RATE_PER_KM$
        +calculateFare() double
        +getTripDuration() int
        +getVehicleStepMs() int
    }

    class MotorRide {
        -double BASE_FARE
        -double RATE_PER_KM$
        +calculateFare() double
        +getTripDuration() int
        +getVehicleStepMs() int
    }

    class InvalidLocationException {
        <<exception>>
    }

    class InvalidPaymentException {
        <<exception>>
    }

    PaymentGateway <|.. Payment
    Payment <|-- CashPayment
    Payment <|-- CardPayment
    Payment <|-- EwalletPayment
    PaymentFactory ..> Payment : creates

    User <|-- Driver
    Ride <|-- CarRide
    Ride <|-- MotorRide

    User "1" --> "*" Ride : books
    User "1" --> "0..1" Ride : activeRide
    Driver "1" --> "0..1" Ride : accepts
    Ride "1" --> "2" Location : pickup / dropoff
    Ride "1" ..> "1" PaymentGateway : paid via
    Ride ..> InvalidLocationException : throws
    Location ..> InvalidLocationException : throws
    Driver ..> InvalidLocationException : throws
    Payment ..> InvalidPaymentException : throws
```

---

## Project Structure

```text
src/
├── Main.java                         # Application entry point
├── data/                             # Local CSV storage
│   ├── locations.csv
│   ├── routes.csv
│   └── users.csv
├── login/                            # Login/signin screens
│   ├── Login.java / .form
│   └── SignIn.java / .form
├── mainpage/                         # Passenger & driver views
│   ├── MainpageDriver.java / .form
│   └── MainpageUser.java / .form
├── resources/                        # Icons, sprites, and FlatLaf theme
│   ├── car.png
│   ├── FlatDarkLaf.properties
│   ├── logo.png
│   ├── motorcycle.png
│   └── user.png
└── shared/                           # Classes, factory & exceptions
    ├── CardPayment.java
    ├── CarRide.java
    ├── CashPayment.java
    ├── Driver.java
    ├── EwalletPayment.java
    ├── InvalidLocationException.java
    ├── InvalidPaymentException.java
    ├── Location.java
    ├── MotorRide.java
    ├── Payment.java
    ├── PaymentFactory.java
    ├── PaymentGateway.java
    ├── Ride.java
    └── User.java
```

---

## Sample Test Data
- **Sample Cebu Locations:** CIT-U, Cebu City, Ayala Center Cebu, Cebu IT Park, SM Seaside City Cebu, Colon Street, Cebu City
- **Test E-Wallet Number:** 09123456789
- **Test Card Number:** 4111 1111 1111 1111
- **Plate Formats:** ABC-1234 (Car) | A123BC or AB-1234 (Motorcycle)
