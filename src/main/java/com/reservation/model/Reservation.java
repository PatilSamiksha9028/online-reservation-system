package com.reservation.model;

/** A single ticket booking. */
public class Reservation {
    private String pnr;
    private String passengerName;
    private int trainNo;
    private String trainName;
    private String classType;
    private String journeyDate;   // dd-MM-yyyy
    private String source;
    private String destination;
    private String bookedAt;

    public Reservation() {}

    public Reservation(String passengerName, int trainNo, String trainName, String classType,
                       String journeyDate, String source, String destination) {
        this.passengerName = passengerName;
        this.trainNo = trainNo;
        this.trainName = trainName;
        this.classType = classType;
        this.journeyDate = journeyDate;
        this.source = source;
        this.destination = destination;
    }

    public String getPnr() { return pnr; }
    public void setPnr(String pnr) { this.pnr = pnr; }
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    public int getTrainNo() { return trainNo; }
    public void setTrainNo(int trainNo) { this.trainNo = trainNo; }
    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }
    public String getClassType() { return classType; }
    public void setClassType(String classType) { this.classType = classType; }
    public String getJourneyDate() { return journeyDate; }
    public void setJourneyDate(String journeyDate) { this.journeyDate = journeyDate; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getBookedAt() { return bookedAt; }
    public void setBookedAt(String bookedAt) { this.bookedAt = bookedAt; }

    /** Multi-line text used in the confirmation and cancellation dialogs. */
    public String toDisplayText() {
        return "PNR Number      : " + pnr + "\n"
             + "Passenger Name  : " + passengerName + "\n"
             + "Train           : " + trainNo + " - " + trainName + "\n"
             + "Class           : " + classType + "\n"
             + "Date of Journey : " + journeyDate + "\n"
             + "From            : " + source + "\n"
             + "To              : " + destination + "\n"
             + (bookedAt != null ? "Booked At       : " + bookedAt + "\n" : "");
    }
}
