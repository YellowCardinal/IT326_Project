package com.egg.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.egg.model.Meeting;
import com.egg.model.MeetingOperations;
import com.egg.model.Transaction;

@ExtendWith(MockitoExtension.class)
class MeetingServiceTest {

    @Mock
    private MeetingOperations meetingOperations;   // fake version of the layer below

    @InjectMocks
    private MeetingService meetingService;         // the real class we are testing

    // Helper: builds a meeting that should pass validation
    private Meeting validMeeting() {
        return new Meeting(
                "m1",
                mock(Transaction.class),
                "Library",
                LocalDateTime.now().plusDays(1),
                "SCHEDULED");
    }

    // ---------- validateMeeting ----------

    @Test
    void validateMeeting_validMeeting_returnsTrue() {
        assertTrue(meetingService.validateMeeting(validMeeting()));
    }

    @Test
    void validateMeeting_nullMeeting_returnsFalse() {
        assertFalse(meetingService.validateMeeting(null));
    }

    @Test
    void validateMeeting_nullLocation_returnsFalse() {
        Meeting meeting = validMeeting();
        meeting.setLocation(null);

        assertFalse(meetingService.validateMeeting(meeting));
    }

    @Test
    void validateMeeting_blankLocation_returnsFalse() {
        Meeting meeting = validMeeting();
        meeting.setLocation("   ");

        assertFalse(meetingService.validateMeeting(meeting));
    }

    @Test
    void validateMeeting_nullDateTime_returnsFalse() {
        Meeting meeting = validMeeting();
        meeting.setDateTime(null);

        assertFalse(meetingService.validateMeeting(meeting));
    }

    @Test
    void validateMeeting_dateTimeInPast_returnsFalse() {
        Meeting meeting = validMeeting();
        meeting.setDateTime(LocalDateTime.now().minusDays(1));

        assertFalse(meetingService.validateMeeting(meeting));
    }

    // ---------- scheduleMeeting ----------

    @Test
    void scheduleMeeting_invalidMeeting_returnsFalseAndNeverCallsOperations() {
        Meeting meeting = validMeeting();
        meeting.setLocation("");

        boolean result = meetingService.scheduleMeeting(meeting);

        assertFalse(result);
        verifyNoInteractions(meetingOperations);
    }

    @Test
    void scheduleMeeting_validMeeting_delegatesToOperations() {
        Meeting meeting = validMeeting();
        when(meetingOperations.scheduleMeeting(meeting)).thenReturn(true);

        boolean result = meetingService.scheduleMeeting(meeting);

        assertTrue(result);
        verify(meetingOperations).scheduleMeeting(meeting);
    }

    @Test
    void scheduleMeeting_operationsFails_returnsFalse() {
        Meeting meeting = validMeeting();
        when(meetingOperations.scheduleMeeting(meeting)).thenReturn(false);

        assertFalse(meetingService.scheduleMeeting(meeting));
    }

    // ---------- rescheduleMeeting ----------

    @Test
    void rescheduleMeeting_validInput_delegatesToOperations() {
        LocalDateTime newTime = LocalDateTime.now().plusDays(2);
        when(meetingOperations.rescheduleMeeting("m1", newTime)).thenReturn(true);

        assertTrue(meetingService.rescheduleMeeting("m1", newTime));
        verify(meetingOperations).rescheduleMeeting("m1", newTime);
    }

    @Test
    void rescheduleMeeting_blankId_returnsFalseAndNeverCallsOperations() {
        assertFalse(meetingService.rescheduleMeeting(" ", LocalDateTime.now().plusDays(2)));
        verifyNoInteractions(meetingOperations);
    }

    @Test
    void rescheduleMeeting_pastTime_returnsFalseAndNeverCallsOperations() {
        assertFalse(meetingService.rescheduleMeeting("m1", LocalDateTime.now().minusDays(1)));
        verifyNoInteractions(meetingOperations);
    }

    // ---------- cancelMeeting ----------

    @Test
    void cancelMeeting_validId_delegatesToOperations() {
        when(meetingOperations.cancelMeeting("m1")).thenReturn(true);

        assertTrue(meetingService.cancelMeeting("m1"));
        verify(meetingOperations).cancelMeeting("m1");
    }

    @Test
    void cancelMeeting_nullId_returnsFalseAndNeverCallsOperations() {
        assertFalse(meetingService.cancelMeeting(null));
        verifyNoInteractions(meetingOperations);
    }
}