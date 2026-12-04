<div align="center">

<img src="docs/readme-assets/lockup.png" alt="DormMing" width="320">

₊˚ 🐾 Track · Split · Settle 🪙 ˚₊

**MING Dynasty | Team 3 | IT-2107**  
**OOP 101 — Object-Oriented Programming**  
Instructor: **Ms. Fatima Marie P. Agdon, MCMS**  
Batangas State University — The National Engineering University  
Alangilan Campus

</div>

---

<details open>
<summary><h2>🏠 ┊ About DormMing</h2></summary>

DormMing is a web-based dormitory financial management application designed to help students and dormmates manage shared expenses, personal bills, payments, and outstanding balances, with Ming the cat as their digital dormmate companion.

The application integrates a Java Spring Boot backend with a React frontend while demonstrating the practical application of the four pillars of Object-Oriented Programming.

> **Simulated banking only. No real money moves.**

| | | |
|:---:|:---:|:---:|
| <img src="docs/readme-assets/carousel/01-cover.jpg" alt="Split dorm costs. Skip the awkward talk." width="250"> | <img src="docs/readme-assets/carousel/02-at-a-glance.jpg" alt="Who owes what, in one look" width="250"> | <img src="docs/readme-assets/carousel/03-add-expense.jpg" alt="Split ₱1,200 three ways" width="250"> |
| <img src="docs/readme-assets/carousel/04-bills.jpg" alt="Never miss a due date" width="250"> | <img src="docs/readme-assets/carousel/05-balances.jpg" alt="Debts cancel out" width="250"> | <img src="docs/readme-assets/carousel/06-settle-up.jpg" alt="Pay back in one tap" width="250"> |

</details>

---

<details open>
<summary><h2>🪙 ┊ System Features</h2></summary>

DormMing provides four main financial functionalities:

1. **Bill Reminders** — Create personal reminders for bills such as internet, water, and rent. Monthly reminders automatically recur after payment.

2. **Add Shared Expenses** — Record expenses paid by a dorm member and automatically divide the cost equally among dorm members.

3. **Record Payments** — Record repayments between dorm members to settle outstanding debts.

4. **View Balances** — Monitor outstanding financial obligations, including who owes you and whom you owe.

Users can register, log in, and create or join a dorm using a six-character invitation code.

</details>

---

<details open>
<summary><h2>⚙️ ┊ Technologies Used</h2></summary>

| Backend | Frontend | Deployment |
|---|---|---|
| <img src="https://cdn.simpleicons.org/openjdk" width="18" height="18"> Java 21 | <img src="https://cdn.simpleicons.org/react" width="18" height="18"> React | <img src="https://cdn.simpleicons.org/docker" width="18" height="18"> Docker |
| <img src="https://cdn.simpleicons.org/spring" width="18" height="18"> Spring Boot | <img src="https://cdn.simpleicons.org/javascript" width="18" height="18"> JavaScript | <img src="https://cdn.simpleicons.org/render" width="18" height="18"> Render |
| <img src="https://cdn.simpleicons.org/apachemaven" width="18" height="18"> Maven | <img src="https://cdn.simpleicons.org/vite" width="18" height="18"> Vite | <img src="https://cdn.simpleicons.org/vercel" width="18" height="18"> Vercel |
| <img src="https://cdn.simpleicons.org/postgresql" width="18" height="18"> PostgreSQL | <img src="https://cdn.simpleicons.org/tailwindcss" width="18" height="18"> Tailwind CSS | <img src="https://cdn.simpleicons.org/git" width="18" height="18"> Git |
|  | <img src="https://cdn.simpleicons.org/nodedotjs" width="18" height="18"> Node.js | <img src="https://cdn.simpleicons.org/github" width="18" height="18"> GitHub |

</details>

---

<details>
<summary><h2>✦ ┊ OOP Principles Applied</h2></summary>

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

</details>

---

<details>
<summary><h2>▦ ┊ Project Structure</h2></summary>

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
├── TEAM.md
└── readme-assets/
    ├── carousel/
    ├── screens/
    └── uml-diagram.png
```

The third-party animation kit is used as a supporting resource and is not claimed as original team-developed code.

</details>

---

<details>
<summary><h2>◇ ┊ System Architecture</h2></summary>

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

</details>

---

<details>
<summary><h2>▦ ┊ UML Class Diagram</h2></summary>

The UML class diagram presents the simplified core model of DormMing, including selected classes, attributes, methods, interfaces, and relationships. It illustrates the four OOP principles within dormitory and financial management.

<div align="center">
  <img src="docs/readme-assets/uml-diagram.png" alt="DormMing UML Class Diagram" width="850">
</div>

[View the full UML class diagram](docs/readme-assets/uml-diagram.png)

</details>

---

<details>
<summary><h2>▶ ┊ How to Run the Program</h2></summary>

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

</details>

---

<details>
<summary><h2>🐱 ┊ Demo Accounts</h2></summary>

Every restart reloads the demo data when the application runs with in-memory storage.

Changes made during the demonstration are not retained after restarting the server.

**Demo password:** `dormming123`

| Email | Account Description |
|---|---|
| `benzel@demo.ph` | Created the dorm Mabini Hall 3B. Sydney owes him ₱1,000, and he owes Vinz ₱900. |
| `vinz@demo.ph` | Dorm member who paid ₱2,700 for groceries shared by all three members. |
| `sydney@demo.ph` | Dorm member with outstanding balances owed to Benzel and Vinz. |

These accounts are intended for demonstration purposes only.

</details>

---

<details>
<summary><h2>📱 ┊ Mobile Accessibility</h2></summary>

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

</details>

---

<details open>
<summary><h2>📱 ┊ Sample Screenshots and Highlights</h2></summary>

Real DormMing screens on an iPhone.

| Splash | Find Your Dorm | Dorm Ready |
|:---:|:---:|:---:|
| <img src="docs/readme-assets/screens/01-splash.jpg" alt="Splash" width="250"> | <img src="docs/readme-assets/screens/02-find-dorm.jpg" alt="Find Your Dorm" width="250"> | <img src="docs/readme-assets/screens/03-dorm-ready.jpg" alt="Dorm Ready" width="250"> |
| The wordmark on the green cutting mat. | Join with a QR scan or a 6-character code. | Share the QR or invite code with dormmates. |
| Home Dashboard | Quick Actions | Add Expense |
| <img src="docs/readme-assets/screens/04-home.jpg" alt="Home Dashboard" width="250"> | <img src="docs/readme-assets/screens/05-quick-actions.jpg" alt="Quick Actions" width="250"> | <img src="docs/readme-assets/screens/06-add-expense.jpg" alt="Add Expense" width="250"> |
| Ming says what needs attention; owed and owing at a glance. | Add an expense, pay back, set a reminder or scan QR. | Built-in number pad; the split updates as you type. |
| Expenses | Bills | Settings |
| <img src="docs/readme-assets/screens/07-expenses.jpg" alt="Expenses" width="250"> | <img src="docs/readme-assets/screens/08-bills.jpg" alt="Bills" width="250"> | <img src="docs/readme-assets/screens/09-settings.jpg" alt="Settings" width="250"> |
| Spending this month by category, with search. | Due-soon bills turn orange; monthly ones come back. | Rename the dorm, see members, share the invite code. |

### 🪙 Illustrative sample output

Suppose a dorm member pays ₱900 for groceries shared equally by three members. Each member's share is ₱300. Each of the other two members owes the payer ₱300. If one of them records a repayment of ₱100, that member's remaining debt to the payer becomes ₱200.

| Item | Amount |
|---|---:|
| Shared expense | ₱900 |
| Share per member | ₱300 |
| One member's repayment | ₱100 |
| That member's remaining debt | ₱200 |

This is an illustrative calculation, not a recorded application test result.

</details>

---

<details>
<summary><h2>₱ ┊ Financial Rules</h2></summary>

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

</details>

---

<details>
<summary><h2>🚀 ┊ Deployment</h2></summary>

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

</details>

---

<details>
<summary><h2>⚑ ┊ Project Limitations</h2></summary>

- DormMing is a simulated financial management application and does not transfer real money.
- In-memory data is reset after the application restarts.
- Persistent storage requires an appropriate PostgreSQL configuration.
- The current frontend supports equal expense splitting, while the backend supports additional splitting strategies.

</details>

---

<details open>
<summary><h2>🐾 ┊ Meet the Developers</h2></summary>

**MING Dynasty — Team 3**

| Member | Assigned Role |
|---|---|
| **Benzel Delmo** | Full Stack Development, Frontend Development and System Integration |
| **Vinz Alwyn B. Del Campo** | Backend Development and Authentication |
| **Sydney Loraine Mianel P. Guevarra** | Financial Management and Business Logic |

### ᓚᘏᗢ Benzel Delmo

**Full Stack Development, Frontend, and System Integration**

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

### ᓚᘏᗢ Vinz Alwyn B. Del Campo

**Backend Infrastructure, Authentication, and Dorm Management**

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

### ᓚᘏᗢ Sydney Loraine Mianel P. Guevarra

**Expense Management, Bills, Payments, and Financial Business Logic**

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

</details>

---

<details>
<summary><h2>♡ ┊ Acknowledgment</h2></summary>

We sincerely thank our instructor, **Ms. Fatima Marie P. Agdon, MCMS**, for the guidance and opportunity to apply Object-Oriented Programming through this project. We also thank Batangas State University and our teammates for their support and collaboration throughout development.

We acknowledge the open-source technologies, frameworks, third-party resources (including the UI animation kit), and AI-assisted development tools used in creating DormMing.

</details>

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
