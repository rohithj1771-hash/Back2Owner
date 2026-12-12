package com.back2owner.model;

import java.time.LocalDate;

public final class Models {
    private Models() {}
    public enum Role { USER, ADMIN }
    public record User(long id, String name, String email, Role role) {}
    public record Item(long id, String kind, String reporter, String category, String name, String description,
                       String date, String location, String storage, String status, String image) {
        public String emoji() { return switch (category.toLowerCase()) { case "electronics" -> "🎧"; case "id cards & keys" -> "🪪"; case "bags" -> "🎒"; case "books & stationery" -> "📚"; case "clothing" -> "🧥"; case "water bottles" -> "🧴"; default -> "📦"; }; }
        public String prettyDate() { try { return LocalDate.parse(date).toString(); } catch (Exception e) { return date; } }
    }
    public record Match(long id, long lostId, long foundId, int score, String reasons, String status) {}
    public record Claim(long id, long foundId, String itemName, String claimant, String email, String evidence,
                        String status, String note, String response, String date) {}
}
