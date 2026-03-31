package model;

import java.sql.Timestamp;

public class Feedback {
    private int feedbackId;
    private int bookingId;
    private int rating;
    private String comment;
    private Timestamp createdAt;

    public Feedback() {}

    public Feedback(int feedbackId, int bookingId, int rating, String comment, Timestamp createdAt) {
        this.feedbackId = feedbackId;
        this.bookingId = bookingId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public int getFeedbackId() { return feedbackId; }
    public void setFeedbackId(int feedbackId) { this.feedbackId = feedbackId; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
