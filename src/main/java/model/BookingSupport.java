package model;

public class BookingSupport {
    private int supportId;
    private int bookingId;
    private int staffId;
    private PreparationStatus preparationStatus;
    private String note;

    public enum PreparationStatus {
        PREPARING, READY, ISSUE
    }

    public BookingSupport() {}

    public BookingSupport(int supportId, int bookingId, int staffId, PreparationStatus preparationStatus, String note) {
        this.supportId = supportId;
        this.bookingId = bookingId;
        this.staffId = staffId;
        this.preparationStatus = preparationStatus;
        this.note = note;
    }

    public int getSupportId() { return supportId; }
    public void setSupportId(int supportId) { this.supportId = supportId; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getStaffId() { return staffId; }
    public void setStaffId(int staffId) { this.staffId = staffId; }

    public PreparationStatus getPreparationStatus() { return preparationStatus; }
    public void setPreparationStatus(PreparationStatus preparationStatus) { this.preparationStatus = preparationStatus; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
