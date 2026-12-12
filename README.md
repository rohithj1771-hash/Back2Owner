# Back2Owner — Campus Lost & Found

Back2Owner is a small Java 21 desktop demo for a campus lost-and-found desk. The app opens its own JavaFX window and displays local HTML/CSS screens in JavaFX WebView. Reports, accounts, private claims, staff review, and handovers are persisted in a local SQLite database.

## Run locally on Windows

### One-command launch

Install a Java 21 JDK first. Then open the Back2Owner project folder in File Explorer and enter `powershell` in the address bar to open a terminal in that folder. Run this single command:

```powershell
.\start.ps1
```

You can also double-click `run.bat`; it starts the same launcher. `start.ps1` locates and selects an installed Java 21 JDK (even if another JDK is first on `PATH` or in `JAVA_HOME`), then runs Maven and opens the JavaFX desktop window. It does not launch a browser.

On first launch, an internet connection is needed. The included `mvnw.cmd` downloads Apache Maven 3.9.9 into your user Maven cache. Maven then downloads JavaFX, SQLite JDBC, and the other project dependencies. This can take a few minutes. Later launches reuse those downloads. Keep the terminal window open while the app runs; close the Back2Owner window to stop it.

### Java requirement

Install a Java 21 **JDK**, then verify in PowerShell:

```powershell
java -version
```

The output should report version `21`. If PowerShell says `java` is not recognized, add the JDK's `bin` directory to Windows `PATH`, reopen PowerShell, and run `java -version` again. The launcher checks the version and explains the requirement if it detects a different one.

### Troubleshooting

- **Maven or dependency download fails:** check the internet connection or proxy settings, then rerun `.\start.ps1`. Completed downloads are kept in `%USERPROFILE%\.m2`.
- **The app window does not appear:** run `.\start.ps1` in PowerShell and read the error printed there. Confirm that you are in a desktop Windows session.
- **PowerShell blocks the launcher:** run it with `powershell -NoProfile -ExecutionPolicy Bypass -File .\start.ps1` from the project folder.

To compile the project without opening the app, run `.\mvnw.cmd -DskipTests compile`.

Build a packaged application JAR with:

```powershell
.\mvnw.cmd clean package
```

The shaded JAR contains the application and JDBC dependencies. JavaFX native runtime libraries are platform-specific, so launch the desktop window with the Maven JavaFX plugin command above. The application database is stored at `%USERPROFILE%\.back2owner\back2owner.db`. Removing this database resets local demo accounts and data; exit the app before removing it.

### Build a Windows executable

To create a self-contained Windows desktop app image with a bundled Java/JavaFX runtime, run this from PowerShell in the project folder:

```powershell
.\package-windows.ps1
```

When packaging completes, launch `target\windows-app\Back2Owner\Back2Owner.exe`. Keep the entire `Back2Owner` folder together when copying or zipping the app; the `.exe` uses files beside it. Packaging requires Windows, a Java 21 JDK with `jpackage`, and internet access the first time. `run.bat` remains the quick source-project launcher and does not create this packaged app image.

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
3. From the public listing, submit a claim with private identifying evidence, such as the blue sticker on the left ear cup. Its **Pending Review** status means the claim is waiting for staff; it does not expire or clear itself.
4. Sign out and sign in as Campus Desk (`desk@campus.edu` / `admin123`). Open **Staff review**. Staff can read the private evidence and choose **Approve**, **Reject**, or **Ask for info**. A match score never approves a claim.
5. If staff asks for information, sign back in as the claimant and open **My reports & claims**. The staff note and a private reply box appear. Send the requested details; the claim returns to **Pending Review** for staff to decide.
6. Once staff approves the claim, sign in as Campus Desk again. Verify the claimant in person, enter the collection confirmation, and record the handover. The claim and found item become **Collected**, and linked lost reports become **Resolved**.

**Clearing Pending Review:** only campus staff can clear it by approving or rejecting the claim in **Staff review**. If the status remains pending, sign in with the staff account and process the claim. Claimants can see this explanation and the next required action on their status page.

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
