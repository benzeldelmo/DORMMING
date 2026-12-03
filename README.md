<div align="center">

# ✦ ᓚᘏᗢ DormMing ✦

### Your Digital Dormmate Companion

₊˚ 🐾 Track · Split · Settle 🪙 ˚₊

**MING Dynasty | Team 3 | IT-2107**  
**OOP 101 — Object-Oriented Programming**  
Instructor: **Ms. Fatima Marie P. Agdon**  
Batangas State University — The National Engineering University  
Alangilan Campus

</div>

---

## 🏠 ┊ About DormMing

DormMing is a web-based dormitory financial management application designed to help students and dormmates manage shared expenses, personal bills, payments, and outstanding balances, with Ming the cat as their digital dormmate companion.

The application integrates a Java Spring Boot backend with a React frontend while demonstrating the practical application of the four pillars of Object-Oriented Programming.

> **Simulated banking only. No real money moves.**

---

## 🪙 ┊ System Features

DormMing provides four main financial functionalities:

1. **Bill Reminders** — Create personal reminders for bills such as internet, water, and rent. Monthly reminders automatically recur after payment.

2. **Add Shared Expenses** — Record expenses paid by a dorm member and automatically divide the cost equally among dorm members.

3. **Record Payments** — Record repayments between dorm members to settle outstanding debts.

4. **View Balances** — Monitor outstanding financial obligations, including who owes you and whom you owe.

Users can register, log in, and create or join a dorm using a six-character invitation code.

---

## ⚙️ ┊ Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming and object-oriented business logic |
| Spring Boot | Backend application framework |
| React | Frontend development |
| JavaScript | Interactive frontend functionality |
| CSS | User interface design and styling |
| Maven | Backend dependency and build management |
| Node.js and npm | Frontend dependency management |
| Vite | Frontend development and build environment |
| PostgreSQL | Optional persistent database storage |
| Docker | Application containerization and deployment |
| Git and GitHub | Version control and team collaboration |

---

## ✦ ┊ OOP Principles Applied

DormMing demonstrates the four pillars of Object-Oriented Programming through its Java backend, particularly within:

`backend/src/main/java/com/dormming/model/`

| OOP Concept | Implementation in DormMing |
|---|---|
| **Encapsulation** | The `Money` class stores monetary values as whole centavos in a private `long` field and provides controlled monetary operations. The `Ledger` class centralizes debt and balance calculations. Constructors validate input to maintain valid object states. |
| **Abstraction** | The abstract `Transaction` class defines common properties and behaviors for financial transactions. The `SplitStrategy` interface establishes a common contract for expense splitting strategies. |
| **Inheritance** | The `DormCreator` class extends `DormMember` and overrides permission-related methods. The `SharedExpense` and `Payment` classes extend the abstract `Transaction` class to inherit common transaction properties and behavior. |
| **Polymorphism** | The `EqualSplit`, `CustomSplit`, and `ItemizedSplit` classes implement the `SplitStrategy` interface and provide different implementations of the `split()` method. `ExpenseService` selects the implementation, and `SharedExpense.create()` invokes the common `split()` method. |

### 1. Encapsulation — protecting and validating data

[`Money.java`](backend/src/main/java/com/dormming/model/Money.java) keeps its monetary value private and immutable:

```java
private final long centavos;

public long centavos() {
    return centavos;
}

public Money plus(Money other) {
    return new Money(Math.addExact(centavos, other.centavos));
}
```

[`Dorm.java`](backend/src/main/java/com/dormming/model/Dorm.java) controls changes to its private name:

```java
private String name;

public void rename(String newName) {
    this.name = checkedName(newName);
}
```

`checkedName()` rejects blank names and names longer than 40 characters. `members()` also returns an unmodifiable copy of the membership list. `Ledger` protects its internal debt map and exposes calculated balances through methods.

### 2. Abstraction — defining a common contract

[`Transaction.java`](backend/src/main/java/com/dormming/model/Transaction.java) defines an abstract financial transaction:

```java
public abstract class Transaction {
    // Selected excerpt; other fields and methods omitted.
    public abstract String describe(Function<UserId, String> nameOf);
}
```

[`Payment.java`](backend/src/main/java/com/dormming/model/Payment.java) supplies the concrete behavior:

```java
@Override
public String describe(Function<UserId, String> nameOf) {
    return nameOf.apply(from) + " paid " + nameOf.apply(to) + " " + amount().format();
}
```

`SharedExpense` implements the same contract with its own expense description. `SplitStrategy` and repository interfaces also abstract calculation and storage details.

### 3. Inheritance — reusing and specializing behavior

[`DormMember.java`](backend/src/main/java/com/dormming/model/DormMember.java) defines ordinary member permissions:

```java
public boolean canRename() {
    return false;
}
```

[`DormCreator.java`](backend/src/main/java/com/dormming/model/DormCreator.java) specializes that behavior:

```java
public class DormCreator extends DormMember {
    public DormCreator(UserId userId, Instant joinedAt) {
        super(userId, joinedAt);
    }

    @Override
    public boolean canRename() {
        return true;
    }
    // Other overrides omitted.
}
```

`SharedExpense` and `Payment` also extend `Transaction`, reusing common transaction information and methods.

### 4. Polymorphism — one contract, different implementations

[`SplitStrategy.java`](backend/src/main/java/com/dormming/model/split/SplitStrategy.java) declares the shared method:

```java
Map<UserId, Money> split(Money total, List<UserId> people, UserId payer);
```

| Implementation | Behavior |
|---|---|
| [`EqualSplit`](backend/src/main/java/com/dormming/model/split/EqualSplit.java) | Divides the amount equally and allocates leftover centavos. |
| [`CustomSplit`](backend/src/main/java/com/dormming/model/split/CustomSplit.java) | Validates individually specified amounts against the total. |
| [`ItemizedSplit`](backend/src/main/java/com/dormming/model/split/ItemizedSplit.java) | Calculates receipt-item shares and distributes extras proportionally. |

[`ExpenseService.java`](backend/src/main/java/com/dormming/service/ExpenseService.java) selects the implementation:

```java
SplitStrategy strategy = switch (in.type()) {
    case EQUAL -> new EqualSplit();
    case CUSTOM -> new CustomSplit(in.amounts());
    case ITEMIZED -> new ItemizedSplit(in.items(), in.extras());
};
```

[`SharedExpense.java`](backend/src/main/java/com/dormming/model/SharedExpense.java) invokes it:

```java
Map<UserId, Money> shares = strategy.split(amount, participants, payer);
```

Java dispatches the call to the selected implementation at runtime. The current frontend submits `EQUAL`, while the backend supports all three strategies.

> Code snippets are selected excerpts from the reviewed Java source, not standalone programs.

---

## ▦ ┊ Project Structure

### Backend

```text
backend/src/main/java/com/dormming/
│
├── DormmingApplication.java
│
├── config/
│   └── Application configuration and security
│
├── model/
│   └── split/
│       └── Expense splitting strategies
│
├── repository/
│   └── memory/
│       └── In-memory repository implementations
│
├── service/
│   └── exception/
│       └── Application exceptions
│
├── controller/
│   └── dto/
│       └── API request and response objects
│
└── seed/
    └── Demonstration accounts and data
```

### Frontend

```text
frontend/src/
│
├── main.jsx
├── App.jsx
├── index.css
│
├── pages/
│   ├── Landing.jsx
│   ├── LogIn.jsx
│   ├── SignUp.jsx
│   ├── DormSetup.jsx
│   ├── JoinLink.jsx
│   ├── Home.jsx
│   ├── Expenses.jsx
│   ├── AddExpense.jsx
│   ├── Bills.jsx
│   ├── AddBill.jsx
│   ├── Balances.jsx
│   ├── RecordPayment.jsx
│   ├── Scan.jsx
│   ├── Settings.jsx
│   ├── Help.jsx
│   └── Legal.jsx
│
├── components/
│   └── Reusable user interface components
│
├── lib/
│   └── API utilities and application helpers
│
├── landing/
│   └── Animated landing page demonstration
│
└── stageshow/
    └── kit/
        └── Third-party UI animation kit
```

### Documentation

```text
docs/
├── DEFENSE-GUIDE.md
├── TEAM.md
└── readme-assets/
    ├── login.png
    ├── dashboard.png
    └── uml-diagram.jpg
```

The third-party animation kit is used as a supporting resource and is not claimed as original team-developed code.

---

## ◇ ┊ System Architecture

DormMing follows a layered architecture that separates the user interface, API endpoints, business logic, domain models, and data management.

```text
React Frontend
      │
      ▼
Controller Layer
      │
      ▼
Service Layer
      │
      ├──────────► Repository Layer
      │
      ▼
Domain Model
```

| Layer | Responsibility |
|---|---|
| Frontend | Handles user interactions and displays application data. |
| Controller | Processes API requests and returns responses. |
| Service | Implements application workflows and business logic. |
| Model | Contains domain objects and object-oriented implementations. |
| Repository | Manages data storage and retrieval. |

---

## ▦ ┊ UML Class Diagram

The UML class diagram presents the simplified core model of DormMing, including selected classes, attributes, methods, interfaces, and relationships. It illustrates the four OOP principles within dormitory and financial management.

<div align="center">
  <img src="docs/readme-assets/uml-diagram.png" alt="DormMing UML Class Diagram" width="850">
</div>

[View the full UML class diagram](docs/readme-assets/uml-diagram.png)

---

## ▶ ┊ How to Run the Program

### Requirements

- Java 21 or newer
- Maven
- Node.js 22 or newer
- npm

### Backend

Start the backend on port `8080`:

```bash
cd backend
mvn spring-boot:run
```

### Frontend

In a second terminal, start the frontend on port `5180`:

```bash
cd frontend
npm install
npm run dev
```

Open:

https://localhost:5180

The development server uses a self-signed certificate to allow camera access for QR scanning. A browser certificate warning may appear on the verified local development server.

The `/api` requests go through the same address.

### Running Tests

Backend tests:

```bash
cd backend
mvn test
```

Frontend tests:

```bash
cd frontend
npx vitest run
```

---

## 🐱 ┊ Demo Accounts

Every restart reloads the demo data when the application runs with in-memory storage.

Changes made during the demonstration are not retained after restarting the server.

**Demo password:** `dormming123`

| Email | Account Description |
|---|---|
| `benzel@demo.ph` | Created the dorm Mabini Hall 3B. Sydney owes him ₱1,000, and he owes Vinz ₱900. |
| `vinz@demo.ph` | Dorm member who paid ₱2,700 for groceries shared by all three members. |
| `sydney@demo.ph` | Dorm member with outstanding balances owed to Benzel and Vinz. |

These accounts are intended for demonstration purposes only.

---

## 📱 ┊ Mobile Accessibility

Phones connected to the same Wi-Fi network can access DormMing through:

```text
https://<laptop-ip>:5180
```

For a full-screen application experience on iOS:

1. Open DormMing in Safari.
2. Tap Share.
3. Select **Add to Home Screen**.
4. Launch DormMing using the newly created application icon.

The laptop's IP address can be found in System Settings under Wi-Fi Details.

Screens refresh every five seconds, allowing changes made on one device to appear on other connected devices.

---

## 📱 ┊ Sample Screenshots and Highlights

These screenshots show the supplied DormMing interface in dark and light themes.

| Login Screen | Home Dashboard |
|:---:|:---:|
| <img src="docs/readme-assets/login.png" alt="Login screen" width="270"> | <img src="docs/readme-assets/dashboard.png" alt="Empty-state home dashboard" width="270"> |
| Login and account registration access with Ming the cat. | Mars Dorm dashboard showing ₱0 owed and ₱0 to collect, with no recent expenses yet. |

### 🪙 Illustrative sample output

Suppose a dorm member pays ₱900 for groceries shared equally by three members. Each member's share is ₱300. Each of the other two members owes the payer ₱300. If one of them records a repayment of ₱100, that member's remaining debt to the payer becomes ₱200.

| Item | Amount |
|---|---:|
| Shared expense | ₱900 |
| Share per member | ₱300 |
| One member's repayment | ₱100 |
| That member's remaining debt | ₱200 |

This is an illustrative calculation, not a recorded application test result.

---

## 📣 ┊ Instagram and Facebook Carousel

A seven-slide showcase post (1080 × 1350) made from real DormMing screens, set in SF Pro Rounded to match the app on iPhone.

| | | |
|:---:|:---:|:---:|
| <img src="docs/readme-assets/carousel/01-cover.jpg" alt="Cover: Split dorm costs. Skip the awkward talk." width="250"> | <img src="docs/readme-assets/carousel/02-at-a-glance.jpg" alt="Who owes what, in one look" width="250"> | <img src="docs/readme-assets/carousel/03-add-expense.jpg" alt="Split ₱1,200 three ways" width="250"> |
| Cover | At a glance | Add an expense |
| <img src="docs/readme-assets/carousel/04-bills.jpg" alt="Never miss a due date" width="250"> | <img src="docs/readme-assets/carousel/05-balances.jpg" alt="Debts cancel out" width="250"> | <img src="docs/readme-assets/carousel/06-settle-up.jpg" alt="Pay back in one tap" width="250"> |
| Bills | Balances | Settle up |
| <img src="docs/readme-assets/carousel/07-under-the-hood.jpg" alt="Built mobile-first, from scratch" width="250"> | | |
| Under the hood | | |

---

## ₱ ┊ Financial Rules

DormMing follows these financial and business rules:

- Every shared expense is divided among dorm members.
- Monetary amounts are displayed in Philippine pesos and stored as whole centavos.
- When an expense cannot be divided evenly, the extra centavos are assigned to members other than the payer.
- Debts between two members are offset against each other.
- A recorded payment cannot exceed the outstanding amount owed.
- Members cannot leave a dorm while they owe money or are owed money.
- An expense cannot be deleted once a member included in that expense has left the dorm.
- Bill reminders are personal and can only be viewed by their owner.
- Paying a monthly bill moves its due date to the corresponding day of the following month.

### Example

If you owe Vinz ₱300 and Vinz owes you ₱100, the resulting outstanding balance is ₱200 owed to Vinz.

---

## 🚀 ┊ Deployment

In production, a single Spring Boot JAR serves both the React frontend and the backend API from the same address.

Plain HTTP requests are redirected to HTTPS when the appropriate configuration is enabled.

### Without Docker

For hosts that support Java 21:

```bash
./scripts/build-jar.sh

LOCAL_JWT_SECRET='<at least 32 random characters>' REQUIRE_HTTPS=true \
  java -jar backend/target/backend-0.0.1-SNAPSHOT.jar
```

### With Docker

For platforms such as Render, Railway, and Fly.io:

```bash
docker build -t dormming .

docker run -p 8080:8080 \
  -e LOCAL_JWT_SECRET='<at least 32 random characters>' dormming
```

### Environment Configuration

| Setting | Description | Default |
|---|---|---|
| `LOCAL_JWT_SECRET` | Signs authentication tokens. Use a unique secret containing at least 32 characters for production. | Development value |
| `REQUIRE_HTTPS` | Redirects HTTP requests to HTTPS and enables HSTS when set to true. | `false` locally, `true` in Docker |
| `PORT` | Specifies the application server port. | `8080` |
| `DORMMING_SEED` | Loads the three demonstration accounts when enabled. | `true` locally, `false` in Docker and with the PostgreSQL profile |
| `SPRING_PROFILES_ACTIVE` | Set to `postgres` to enable persistent PostgreSQL database storage. | Not set (in-memory storage) |
| `SPRING_DATASOURCE_URL` | PostgreSQL database connection URL. | None |
| `SPRING_DATASOURCE_USERNAME` | PostgreSQL database username. | None |
| `SPRING_DATASOURCE_PASSWORD` | PostgreSQL database password. | None |

Example PostgreSQL connection URL:

```text
jdbc:postgresql://<host>:5432/postgres?sslmode=require
```

Database credentials and production secrets must be configured through the hosting platform's environment settings and must not be committed to the repository.

Without the `postgres` profile, the application stores data in memory. Restarting the server resets the data, which is suitable for classroom demonstrations.

The `render.yaml` file enables the PostgreSQL profile for Render deployment.

---

## ⚑ ┊ Project Limitations

- DormMing is a simulated financial management application and does not transfer real money.
- In-memory data is reset after the application restarts.
- Persistent storage requires an appropriate PostgreSQL configuration.
- The current frontend supports equal expense splitting, while the backend supports additional splitting strategies.

---

## 🐾 ┊ Meet the Developers

**MING Dynasty — Team 3**

| Member | Assigned Role | Assigned Responsibilities |
|---|---|---|
| **Benzel — Member 1** | Frontend Development and System Integration | Spring Boot application initialization, frontend architecture, application routing, reusable UI components, landing page, dashboard, settings, API integration, global styling, and project documentation. |
| **Vinz — Member 2** | Backend Development and Authentication | Backend configuration, repository interfaces and implementations, user and dorm models, authentication, dorm membership and permissions, dorm management services and controllers, login, registration, and dorm setup screens. |
| **Sydney — Member 3** | Financial Management and Business Logic | Money handling, expense splitting strategies, transaction models, shared expense management, bill reminders, payment recording, ledger, debt calculations, balance management, financial services and controllers, and corresponding frontend screens. |

### ᓚᘏᗢ Member 1 — Benzel

**Application Foundation, Frontend, and System Integration**

Assigned responsibilities:

- Spring Boot application initialization
- Frontend application architecture and routing
- Reusable user interface components
- Shared API utilities
- Landing page and dashboard
- Settings interface
- Global styling
- Frontend and backend integration
- Project documentation

Assigned files and directories:

```text
backend/src/main/java/com/dormming/
└── DormmingApplication.java

frontend/src/
├── main.jsx
├── App.jsx
├── index.css
├── components/
├── lib/
├── landing/
└── pages/
    ├── Landing.jsx
    ├── Home.jsx
    └── Settings.jsx

README.md
docs/
```

### ᓚᘏᗢ Member 2 — Vinz

**Backend Infrastructure, Authentication, and Dorm Management**

Assigned responsibilities:

- Backend application configuration
- Authentication and account management
- Repository interfaces and implementations
- User and dorm domain models
- Dorm membership and administrative permissions
- Authentication and dorm management services
- Authentication and dorm API endpoints
- Login, registration, and dorm setup interfaces

Assigned files and directories:

```text
backend/src/main/java/com/dormming/
├── config/
├── repository/
├── model/
│   ├── User.java
│   ├── Dorm.java
│   ├── DormMember.java
│   └── DormCreator.java
├── service/
│   ├── AuthService.java
│   └── DormService.java
├── controller/
│   └── Authentication, account, and dorm controllers
└── seed/
    └── Assigned demonstration data

frontend/src/pages/
├── LogIn.jsx
├── SignUp.jsx
└── DormSetup.jsx
```

### ᓚᘏᗢ Member 3 — Sydney

**Expense Management, Bills, Payments, and Financial Business Logic**

Assigned responsibilities:

- Monetary value handling and calculations
- Expense splitting strategies
- Financial transaction models
- Shared expense management
- Personal bill reminders
- Payment recording
- Ledger and debt calculations
- Financial balance management
- Financial business logic and API endpoints
- Financial management interfaces

Assigned files and directories:

```text
backend/src/main/java/com/dormming/
├── model/
│   ├── Money.java
│   ├── Transaction.java
│   ├── SharedExpense.java
│   ├── Bill.java
│   ├── Payment.java
│   ├── Ledger.java
│   ├── Debt.java
│   └── split/
│       ├── SplitStrategy.java
│       ├── EqualSplit.java
│       ├── CustomSplit.java
│       ├── ItemizedSplit.java
│       ├── ReceiptItem.java
│       └── SplitType.java
├── service/
│   ├── ExpenseService.java
│   ├── BillService.java
│   ├── PaymentService.java
│   └── BalanceService.java
└── controller/
    ├── ExpenseController.java
    ├── BillController.java
    ├── PaymentController.java
    └── BalanceController.java

frontend/src/pages/
├── Expenses.jsx
├── AddExpense.jsx
├── Bills.jsx
├── AddBill.jsx
├── Balances.jsx
└── RecordPayment.jsx
```

### OOP Concepts and Defense Responsibilities

| Member | Concepts and Implementation |
|---|---|
| **Benzel** | Application architecture, separation of concerns, reusable components, system initialization, and API integration. |
| **Vinz** | Inheritance, method overriding, repository interfaces, encapsulation, authentication, and dorm membership permissions. |
| **Sydney** | Encapsulation, abstraction, inheritance, polymorphism, expense splitting strategies, monetary precision, and debt calculations. |

The assignments above describe each member's agreed scope of responsibility. Individual authorship is based on the work actually performed, reviewed, and contributed by each member.

See [Defense Guide](docs/DEFENSE-GUIDE.md) for supplementary project defense materials.

---

## ♡ ┊ Development and Collaboration

DormMing is a collaborative academic project developed using Git and GitHub for version control, component integration, documentation, and project maintenance.

Each member is responsible for reviewing, integrating, testing, and maintaining their assigned project components.

The `fresh-start` branch records the integration of assigned project components, while the original project history is preserved.

AI-assisted development was used during the project and is acknowledged as part of the development process. Integration commits do not necessarily represent independent authorship of every line of the existing implementation.

For additional collaboration information, refer to:

- [Team Guide](docs/TEAM.md)
- [Defense Guide](docs/DEFENSE-GUIDE.md)
- [Team Scripts](scripts/team/)

---

## ♡ ┊ Acknowledgment

We sincerely thank our instructor, **Ms. Fatima Marie P. Agdon**, for the guidance and opportunity to apply Object-Oriented Programming through this project. We also thank Batangas State University and our teammates for their support and collaboration throughout development.

We acknowledge the open-source technologies, frameworks, third-party resources (including the UI animation kit), and AI-assisted development tools used in creating DormMing.

---

## 💌 ┊ Thank You Message

<div align="center">

### Thank you!

### ᓚᘏᗢ

**Better dorm living, one paw at a time.**

₊˚⊹ 🐾 ── ✦ ── 🪙 ⊹˚₊

**Developed by MING Dynasty | Team 3**  
IT-2107 — OOP 101  
Batangas State University — Alangilan Campus  
**Academic Year 2026–2027**

</div>
