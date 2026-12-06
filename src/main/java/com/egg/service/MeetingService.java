package com.egg.service;

import com.egg.model.Meeting;
import com.egg.operations.MeetingOperations;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

@Service 
public class MeetingService {

    private MeetingOperations meetingOperations; 

    public MeetingService(MeetingOperations meetingOperations){
        this.meetingOperations = meetingOperations;
    }

    /**
     * Validates meeting, makes sure it's made "correctly"
     * 
     * @param meeting
     * @return - boolean
    */
    public boolean validateMeeting(Meeting meeting){
        
        // if meeting is non-existent
        if (meeting == null){
            return false;
        }
        // if meeting is null or is not filled (blanck space)
        if(meeting.getLocation() == null || meeting.getLocation().isBlank()){
            return false;
        }
        // if meeting time is null or if it's after the set meeting time 
        if(meeting.getDateTime() == null || !meeting.getDateTime().isAfter(LocalDateTime.now())){
            return false;
        }

        // Other validations we may need
        // is there a meeting for this transaction? (May need to add transactionId look up in repo)
        // Meeting existing = meetingRepository.findByTransactionId(meeting.getTransaction().getTransactionID)
        // if(existing != null || !"CANCELLED".equals(meeting.getStatus())) return false;
        
        return true;
    }

    public boolean scheduleMeeting(Meeting meeting){
       if(!validateMeeting(meeting)){
        return false;
       }
        return meetingOperations.scheduleMeeting(meeting);
    }

    public boolean rescheduleMeeting(String meetingId, LocalDateTime newTime){
        if(meetingId == null || meetingId.isBlank()) return false;
        if(newTime == null || !newTime.isAfter(LocalDateTime.now())) return false;
        return meetingOperations.rescheduleMeeting(meetingId, newTime);
    }

    /** Changes the location and time of a meeting, including one that was cancelled. */
    public boolean updateMeeting(String meetingId, String location, LocalDateTime newTime){
        if(meetingId == null || meetingId.isBlank()) return false;
        if(location == null || location.isBlank()) return false;
        if(newTime == null || !newTime.isAfter(LocalDateTime.now())) return false;
        return meetingOperations.updateMeeting(meetingId, location, newTime);
    }

    public boolean cancelMeeting(String meetingId){
        if(meetingId == null || meetingId.isBlank()) return false;
        return meetingOperations.cancelMeeting(meetingId);
    }
}
