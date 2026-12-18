# Automated Ad Email Forwarder (Time-Gapped, Anti-Spam by Design)

A Spring Boot 3 web app that **automatically forwards one ad email at a time**, to **one due recipient**
from a managed contact list, with:

- A **global pacing gap** (minimum minutes between ANY two outgoing emails), and
- A **per-recipient cooldown** (minimum hours before the SAME person can get another ad)

so the same inbox can never be flooded — it's a slow drip, not a burst.

---

## 1. Requirements

- Java 17 or newer
- Maven 3.8+ (or use the included `mvnw` wrapper if you generate one via `mvn -N io.takari:maven:wrapper`)
- A Gmail account (or any SMTP provider)

## 2. Project Structure

```
ad-email-sender/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/example/ademailsender/
    │   ├── AdEmailSenderApplication.java
    │   ├── model/            (AdTemplate, Recipient, EmailLog, CampaignSettings)
    │   ├── repository/       (Spring Data JPA repositories)
    │   ├── service/          (EmailService, CampaignSchedulerService, DataSeeder)
    │   ├── controller/       (REST controllers)
    │   └── config/           (AsyncConfig)
    └── resources/
        ├── application.properties
        └── static/index.html   (single-page UI, Bootstrap 5 + vanilla JS)
```

## 3. Gmail App Password Setup (required to actually send mail)

Gmail will reject plain-password SMTP logins. You need an **App Password**:

1. Go to your Google Account → **Security**.
2. Turn on **2-Step Verification** if it isn't already on.
3. Once 2-Step Verification is on, go to **Security → App passwords**
   (direct link: https://myaccount.google.com/apppasswords).
4. Choose "Mail" as the app (or "Other" and name it "Ad Email Sender").
5. Google generates a **16-character App Password** (e.g. `abcd efgh ijkl mnop`).
6. Copy it (remove spaces) and paste it into `application.properties`:

```properties
spring.mail.username=your.address@gmail.com
spring.mail.password=abcdefghijklmnop
```

Never use your real Gmail login password here — only the App Password.

## 4. How to Run

```bash
cd ad-email-sender
mvn spring-boot:run
```

Maven will automatically download every dependency listed in `pom.xml`
(Spring Web, Spring Data JPA, Spring Boot Mail, H2, Lombok) from Maven Central —
you don't need to download any jars by hand. The first run may take a minute
while Maven fetches them.

Then open:

- App UI: http://localhost:8080
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:addb`
  - User: `sa`, Password: *(blank)*

## 5. Using the App

1. **Ad Templates tab** — 4 sample ads are pre-loaded. Add/remove/toggle as needed.
2. **Recipients tab** — add the email addresses you're allowed to send ads to (your own
   list/customers — not random people). Each one can be paused (unsubscribed) anytime.
3. **Scheduler tab**:
   - Set **"gap between any two emails"** (minutes) — e.g. `5` for testing, higher for production.
   - Set **"cooldown before same recipient gets another ad"** (hours) — e.g. `24`.
   - Flip **"Enable automatic sending"** ON.
4. The backend wakes up every 30 seconds (`campaign.check-interval-ms`), checks the gap and
   cooldown rules, and if someone is due, sends them exactly **one** random active ad.
5. **Sent Logs tab** — shows recipient, which ad was sent, timestamp, and Success/Failed status.

## 6. Safety Notes

- The gap and cooldown fields have a hard minimum of 1 (minute/hour respectively) enforced
  server-side, so the UI can't be used to configure rapid repeat sends to one address.
- Only add recipients who expect to receive these emails. Sending unsolicited bulk email
  can violate your mail provider's terms and anti-spam laws (e.g. CAN-SPAM, GDPR).
- Consider adding a real unsubscribe link in your ad template bodies for production use.
