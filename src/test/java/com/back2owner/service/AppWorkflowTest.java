package com.back2owner.service;

import com.back2owner.database.Database;
import com.back2owner.model.Models.*;
import com.back2owner.util.Session;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

class AppWorkflowTest {
    @TempDir static Path temporaryHome;
    private AppService app;

    @BeforeAll static void configureDatabaseLocation() { System.setProperty("user.home", temporaryHome.toString()); }

    @BeforeEach void setup() {
        Database.initialize();
        try (Connection connection = Database.open(); var statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM handovers");
            statement.executeUpdate("DELETE FROM claims");
            statement.executeUpdate("DELETE FROM matches");
            statement.executeUpdate("DELETE FROM lost_reports");
            statement.executeUpdate("DELETE FROM found_reports");
            statement.executeUpdate("DELETE FROM users");
        } catch (SQLException e) { throw new IllegalStateException(e); }
        app = new AppService();
        Session.signOut();
    }

    @AfterEach void cleanup() { Session.signOut(); }

    @Test void registrationLoginMatchingClaimReviewAndHandoverWorkEndToEnd() {
        User student = app.register("Subhash Student", "subhash@campus.edu", "securepass123");
        assertEquals(Role.USER, student.role());
        Session.signOut();
        assertEquals(student.id(), app.login("SUBHASH@campus.edu", "securepass123").id());
        assertThrows(IllegalArgumentException.class, () -> app.login("subhash@campus.edu", "wrongpass"));

        String localizedDate = LocalDate.now().minusDays(1).format(DateTimeFormatter.ofPattern("M/d/yyyy"));
        long lostId = app.report(false, "Electronics", "Black Realme earbuds", "Black Realme earbuds with a large scratch on the back case.", localizedDate, "Main Library", "");
        long foundId = app.report(true, "Electronics", "Realme wireless earbuds", "Black Realme earbuds case with a large scratch on the back.", LocalDate.now().toString(), "Main Library", "Campus Desk Room A104");
        assertTrue(lostId > 0);
        assertTrue(foundId > 0);
        assertTrue(app.workflow.matches().stream().anyMatch(m -> m.lostId() == lostId && m.foundId() == foundId && m.score() > 0));
        assertTrue(app.items.forUser(student.id()).stream().anyMatch(i -> i.id() == foundId && i.storage().isEmpty()));

        app.claim(foundId, "There is a deep scratch on the back of the case and one earbud has a red tip.");
        Claim privateClaim = app.workflow.claimsForUser(student.id()).getFirst();
        assertEquals("Pending Review", privateClaim.status());
        assertFalse(privateClaim.evidence().contains("deep scratch"));
        assertThrows(IllegalStateException.class, () -> app.review(privateClaim.id(), "Approved", ""));

        Session.signOut();
        User staff = app.login("desk@campus.edu", "admin123");
        assertEquals(Role.ADMIN, staff.role());
        Claim staffClaim = app.workflow.claims().stream().filter(c -> c.id() == privateClaim.id()).findFirst().orElseThrow();
        assertTrue(staffClaim.evidence().contains("deep scratch"));
        assertThrows(IllegalArgumentException.class, () -> app.handover(privateClaim.id(), "Premature collection"));
        assertThrows(IllegalArgumentException.class, () -> app.review(privateClaim.id(), "More Information Requested", ""));
        app.review(staffClaim.id(), "More Information Requested", "Please confirm the red earbud tip.");
        assertEquals("More Information Requested", app.workflow.claims().getFirst().status());
        Session.signOut();
        app.login("subhash@campus.edu", "securepass123");
        app.respondToRequest(staffClaim.id(), "The right earbud has a small red silicone tip.");
        assertEquals("Pending Review", app.workflow.claimsForUser(student.id()).getFirst().status());
        assertEquals("Please confirm the red earbud tip.", app.workflow.claimsForUser(student.id()).getFirst().note());
        assertTrue(app.workflow.claimsForUser(student.id()).getFirst().response().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> app.respondToRequest(privateClaim.id(), "second reply"));
        Session.signOut();
        staff = app.login("desk@campus.edu", "admin123");
        staffClaim = app.workflow.claims().stream().filter(c -> c.id() == privateClaim.id()).findFirst().orElseThrow();
        assertEquals("The right earbud has a small red silicone tip.", staffClaim.response());
        app.review(staffClaim.id(), "Approved", "Evidence verified in person.");
        assertEquals("Approved", app.workflow.claims().getFirst().status());
        app.handover(staffClaim.id(), "Student ID checked; item collected at desk.");
        assertTrue(app.items.allFound().stream().noneMatch(i -> i.id() == foundId));
        assertTrue(app.items.forUser(student.id()).stream().anyMatch(i -> i.id() == lostId && i.status().equals("Resolved")));
        assertEquals("Collected", app.workflow.claims().getFirst().status());
    }

    @Test void localizedAndIsoDatesAreAcceptedAndFutureDatesRejected() {
        LocalDate today = LocalDate.now();
        assertEquals(today, AppService.parseReportDate(today.toString()));
        assertEquals(today, AppService.parseReportDate(today.format(DateTimeFormatter.ofPattern("M/d/yyyy"))));
        assertThrows(IllegalArgumentException.class, () -> AppService.parseReportDate("not a date"));

        User student = app.register("Date User", "date@campus.edu", "securepass123");
        assertThrows(IllegalArgumentException.class, () -> app.report(false, "Other", "Future item", "A future date test item.", LocalDate.now().plusDays(1).toString(), "Library", ""));
        assertTrue(app.items.forUser(student.id()).isEmpty());
    }

    @Test void validationAndDuplicateAccountsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> app.register(" ", "bad-email", "short"));
        app.register("Existing User", "existing@campus.edu", "securepass123");
        Session.signOut();
        assertThrows(IllegalArgumentException.class, () -> app.register("Duplicate User", "EXISTING@campus.edu", "securepass123"));
        assertEquals("existing@campus.edu", app.login(" EXISTING@campus.edu ", "securepass123").email());
    }

    @Test void staffCanRejectAClaimWithAReason() {
        User student = app.register("Claimant Student", "claimant@campus.edu", "securepass123");
        long foundId = app.report(true, "Other", "Green notebook", "Green notebook with a torn back cover.", LocalDate.now().toString(), "Student Center", "Campus Desk Room A104");
        app.claim(foundId, "The last page has my handwritten timetable and initials.");
        long claimId = app.workflow.claimsForUser(student.id()).getFirst().id();

        Session.signOut();
        app.login("desk@campus.edu", "admin123");
        assertThrows(IllegalArgumentException.class, () -> app.review(claimId, "Rejected", "no"));
        app.review(claimId, "Rejected", "The details did not match the item.");
        Claim result = app.workflow.claims().stream().filter(c -> c.id() == claimId).findFirst().orElseThrow();
        assertEquals("Rejected", result.status());
        assertEquals("The details did not match the item.", result.note());
    }
}
