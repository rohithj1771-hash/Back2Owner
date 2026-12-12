# Back2Owner — Campus Lost & Found

Back2Owner is a small Java 21 desktop demo for a campus lost-and-found desk. The app opens its own JavaFX window and displays local HTML/CSS screens in JavaFX WebView. Reports, accounts, private claims, staff review, and handovers are persisted in a local SQLite database.

## Run locally on Windows

### 1. Install and check Java 21

Install a Java 21 JDK (not only a JRE), then open **PowerShell** and check:

```powershell
java -version
```

The output should say version `21`. If PowerShell says `java` is not recognized, add the JDK's `bin` directory to your Windows `PATH`, reopen PowerShell, and try again.

### 2. Open the project folder

In File Explorer, open the folder containing `pom.xml`. Or in PowerShell, change to the folder where you saved/cloned Back2Owner, for example:

```powershell
cd "$HOME\OneDrive\Desktop\Desktop\Back2Owner"
```

Use your actual folder path if it is different. Confirm that `pom.xml` and `mvnw.cmd` are in the current folder:

```powershell
Get-ChildItem pom.xml, mvnw.cmd
```

### 3. Start the desktop app

The easiest option is to double-click **`run.bat`**. Alternatively, from PowerShell in the project folder run:

```powershell
.\mvnw.cmd javafx:run
```

On first launch, the included `mvnw.cmd` downloads Apache Maven 3.9.9 into your user Maven cache. Maven then downloads JavaFX, SQLite JDBC, and the other project dependencies. This requires an internet connection and can take a few minutes. Later launches reuse these downloads. The application opens in its own JavaFX window; it does not launch a browser.

Keep the command window open while using the app. Close the Back2Owner window to stop it. If Windows asks whether to allow network access, Maven needs internet access on first run to fetch dependencies.

### Troubleshooting

- **`java` is not recognized:** install a Java 21 JDK, add its `bin` folder to `PATH`, and restart PowerShell.
- **The app says JavaFX runtime components are missing:** start it with `run.bat` or `mvnw.cmd javafx:run`; do not launch the JAR by double-clicking it.
- **Maven/dependency download fails:** check your internet connection or proxy settings, then rerun the launch command. Maven keeps completed downloads in `%USERPROFILE%\.m2` and can continue resolving missing dependencies on the next attempt.
- **The app window does not appear:** run the command from PowerShell and read any error printed there. Confirm that you are using a desktop Windows session and a Java 21 JDK.

To build the project without opening the app, run:

```powershell
.\mvnw.cmd -DskipTests compile
```

Build a packaged application JAR with:

```powershell
.\mvnw.cmd clean package
```

The shaded JAR contains the application and JDBC dependencies. JavaFX native runtime libraries are platform-specific, so launch the desktop window with the Maven JavaFX plugin command above. The application database is stored at `%USERPROFILE%\.back2owner\back2owner.db`. Removing this database resets local demo accounts and data; exit the app before removing it.

## Demo accounts

The first launch seeds a few sample accounts and a plausible headphones lost/found pair. The matcher calculates reasons such as shared details, same category, nearby dates, and campus area. Matches are leads for staff, never automatic decisions.

| Role | Email | Password |
|---|---|---|
| Student | `maya@campus.edu` | `student123` |
| Student | `arjun@campus.edu` | `student123` |
| Campus staff | `desk@campus.edu` | `admin123` |

## Walk through the demo

1. Open **Found items** while signed out. The sample headphones appear without their exact holding room.
2. Sign in as Maya and open **My reports & claims**. Her lost headphones report is marked **Possible Match**.
3. From the public listing, submit a claim with private identifying evidence, such as the blue sticker on the left ear cup.
4. Sign out and sign in as Campus Desk. Open **Staff review**. The match reasons and private evidence are visible to staff for review.
5. Approve the claim with the staff review button. A match score never approves a claim.
6. Enter the in-person identity check and collection confirmation, then record the handover. The claim and found item become **Collected**, and linked lost reports become **Resolved**.

Staff can instead request more information or reject a claim with a short reason. Decisions and handovers ask for confirmation in the staff interface.

## Project layout

```text
src/main/java/com/back2owner/
  app/         JavaFX entry point
  controller/ WebView JavaScript bridge
  database/   SQLite initialization and connection
  dao/        JDBC persistence
  model/      Shared records and role model
  service/    Validation, matching, and workflow rules
  util/       Session management
src/main/resources/
  views/      Local HTML and JavaScript screens
  css/        Responsive campus interface
```

## Security and demo scope

- Passwords are stored as BCrypt hashes.
- SQLite stays on one computer; this is not a multi-device service.
- Exact item storage locations are only included in staff data. Public browsing never receives them.
- Claim evidence is returned to the interface only for staff; a claimant sees a private-evidence placeholder in their status page.
- All claim approval/rejection and handover operations enforce staff role checks in the Java service. Handovers require an approved claim.
- Photo uploads are omitted from this first version. Image path columns are available for a later local-file feature.
- The app loads its styling locally and does not require a browser. It uses system fonts and emoji so it remains usable offline.
