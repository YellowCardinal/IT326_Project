package com.egg.model;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "meetings")
public class Meeting {
    @Id
    private String meetingId;
    private String transactionId;
    private String location;
    private LocalDateTime dateTime;
    private String status;

    /**
     * No-args constructor for Spring
     */
    public Meeting() {}

    /**
     * Constructor
     * 
     * @param meetingId
     * @param transaction
     * @param location
     * @param dateTime
     * @param status
     */
    public Meeting(String meetingId, String transactionId, String location, LocalDateTime dateTime, String status){
        this.meetingId = meetingId;
        this.transactionId = transactionId;
        this.location = location;
        this.dateTime = dateTime;
        this.status = status;
    }

    // setters pertaining meeting
    public void setMeetingId(String meetingId){
        this.meetingId = meetingId;
    }

    public void setTransactionId(String transactionId){
        this.transactionId = transactionId;
    }

    public void setLocation(String location){
        this.location = location;
    }

    public void setDateTime(LocalDateTime dateTime){
        this.dateTime = dateTime;
    }

    public void setStatus(String status){
        this.status = status;
    }

    // getters pertaining meeting
    public String getMeetingId(){
        return this.meetingId;
    }
    
    public String getTransactionId(){
        return this.transactionId;
    }

    public String getLocation(){
        return this.location;
    }

    public LocalDateTime getDateTime(){
        return this.dateTime;
    }

    public String getStatus(){
        return this.status;
    }
}
