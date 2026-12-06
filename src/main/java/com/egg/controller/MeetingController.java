package com.egg.controller;

import com.egg.model.Meeting;
import com.egg.service.MeetingService;

import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@RestController 
public class MeetingController {

    private final MeetingService meetingService;

    public MeetingController(MeetingService meeting){
        this.meetingService = meeting;
    }

    // @PostMapping("/meeting/schedule")
    // public boolean scheduleMeeting(@RequestBody Meeting meeting){
    //     return meetingService.scheduleMeeting(meeting);
    // }

    @PutMapping("/meeting/{meetingId}/reschedule")
    public boolean rescheduleMeeting(@PathVariable String meetingId, @RequestParam LocalDateTime newTime) {
        return meetingService.rescheduleMeeting(meetingId, newTime);
    }

    @PatchMapping("/meeting/{meetingId}/cancel")
    public boolean cancelMeeting(@PathVariable String meetingId){
        return meetingService.cancelMeeting(meetingId);
    }
} 
