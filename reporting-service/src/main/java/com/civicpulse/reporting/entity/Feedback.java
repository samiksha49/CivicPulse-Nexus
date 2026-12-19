package com.civicpulse.reporting.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
@Entity @Table(name="feedback")
public class Feedback {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID feedbackId;
    private Long citizenId;
    private int rating;
    @Column(length=250) private String remarks;
    private LocalDateTime createdAt;
    protected Feedback() {}
    public Feedback(Long citizenId,int rating,String remarks){this.citizenId=citizenId;this.rating=rating;this.remarks=remarks;this.createdAt=LocalDateTime.now();}
    public UUID getFeedbackId(){return feedbackId;} public Long getCitizenId(){return citizenId;}
    public int getRating(){return rating;} public String getRemarks(){return remarks;} public LocalDateTime getCreatedAt(){return createdAt;}
}
