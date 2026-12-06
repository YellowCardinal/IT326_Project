package com.egg.operations;

import java.time.LocalDateTime;
import java.util.UUID;

import com.egg.model.Meeting;
import com.egg.repository.MeetingRepository;

import org.springframework.stereotype.Component;
// import org.springframework.stereotype.Service;

@Component 
public class MeetingOperations {
    
    private final String SCHEDULED = "Scheduled";
    private final String RESCHEDULED = "Rescheduled";
    private final String CANCELLED = "Cancelled";

    private MeetingRepository meetingRepository;
    
    /**
     * Constructor
     * 
     * @param meetingRepository
     */
    public MeetingOperations(MeetingRepository meetingRepository){
        this.meetingRepository = meetingRepository;
    }

    /**
     * Schedules a meeting 
     * 
     * @param meeting
     * @return
     */
    public boolean scheduleMeeting(Meeting meeting){
        if(meeting.getMeetingId() == null){
            meeting.setMeetingId(UUID.randomUUID().toString());
        }
        meeting.setStatus(SCHEDULED);
        return meetingRepository.save(meeting) != null;
    }

    /**
     * Reschdeules an existing meeting
     * 
     * @param meetingId 
     * @param newTime
     * @return - true if meeting was succesfully rescheduled
     */
    public boolean rescheduleMeeting(String meetingId, LocalDateTime newTime){
        Meeting meeting = meetingRepository.findById(meetingId).orElse(null);
        
        // checks before we reschdeule meeting
        if(meeting == null) return false;
        if(CANCELLED.equals(meeting.getStatus())) return false;
        if(newTime == null || !newTime.isAfter(LocalDateTime.now())) return false;

        // sets meeting
        meeting.setDateTime(newTime);
        meeting.setStatus(RESCHEDULED);

        return meetingRepository.save(meeting) != null;
    }

    /**
     * Changes the location and time of an existing meeting. Unlike rescheduleMeeting,
     * this also works on a cancelled meeting: the same record is reused and its status
     * goes back to Rescheduled, so a transaction never ends up with two meetings.
     * 
     * @param meetingId
     * @param location
     * @param newTime
     * @return - true if the meeting was updated
     */
    public boolean updateMeeting(String meetingId, String location, LocalDateTime newTime){
        Meeting meeting = meetingRepository.findById(meetingId).orElse(null);

        if(meeting == null) return false;
        if(location == null || location.isBlank()) return false;
        if(newTime == null || !newTime.isAfter(LocalDateTime.now())) return false;

        meeting.setLocation(location);
        meeting.setDateTime(newTime);
        meeting.setStatus(RESCHEDULED);

        return meetingRepository.save(meeting) != null;
    }

    /**
     * cancels an existing meeting (the meeting still exsists within 
     * the database we just updated the status). "Soft cancel", use deleteById if hardcancel
     * 
     * @param meetingId
     * @return - true if meeting was succesfully cancelled
     */
    public boolean cancelMeeting(String meetingId){
        Meeting meeting = meetingRepository.findById(meetingId).orElse(null);

        // checks if cancelable
        if(meeting == null) return false;
        if(CANCELLED.equals(meeting.getStatus())) return false;

        meeting.setStatus(CANCELLED);

        return meetingRepository.save(meeting) != null;
    }
}
