package com.egg.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.egg.repository.MeetingRepository;

@ExtendWith(MockitoExtension.class)
class MeetingOperationsTest {

    @Mock
    private MeetingRepository meetingRepository;   // fake database layer

    @InjectMocks
    private MeetingOperations meetingOperations;    // the real class we are testing

    private Meeting meetingWithStatus(String status) {
        return new Meeting(
                "m1",
                mock(Transaction.class),
                "Milner Library",
                LocalDateTime.now().plusDays(1),
                status);
    }

    // ---------- scheduleMeeting ----------

    @Test
    void scheduleMeeting_noId_generatesIdAndSetsScheduledStatus() {
        Meeting meeting = meetingWithStatus(null);
        meeting.setMeetingId(null);
        when(meetingRepository.save(any(Meeting.class))).thenAnswer(inv -> inv.getArgument(0));

        boolean result = meetingOperations.scheduleMeeting(meeting);

        assertTrue(result);
        ArgumentCaptor<Meeting> captor = ArgumentCaptor.forClass(Meeting.class);
        verify(meetingRepository).save(captor.capture());
        assertNotNull(captor.getValue().getMeetingId());
        assertEquals("SCHEDULED", captor.getValue().getStatus());
    }

    @Test
    void scheduleMeeting_existingId_keepsId() {
        Meeting meeting = meetingWithStatus(null);   // id is "m1"
        when(meetingRepository.save(any(Meeting.class))).thenAnswer(inv -> inv.getArgument(0));

        meetingOperations.scheduleMeeting(meeting);

        assertEquals("m1", meeting.getMeetingId());
    }

    @Test
    void scheduleMeeting_saveReturnsNull_returnsFalse() {
        when(meetingRepository.save(any(Meeting.class))).thenReturn(null);

        assertFalse(meetingOperations.scheduleMeeting(meetingWithStatus(null)));
    }

    // ---------- rescheduleMeeting ----------

    @Test
    void rescheduleMeeting_meetingNotFound_returnsFalseAndDoesNotSave() {
        when(meetingRepository.findById("m1")).thenReturn(Optional.empty());

        boolean result = meetingOperations.rescheduleMeeting("m1", LocalDateTime.now().plusDays(2));

        assertFalse(result);
        verify(meetingRepository, never()).save(any());
    }

    @Test
    void rescheduleMeeting_cancelledMeeting_returnsFalseAndDoesNotSave() {
        when(meetingRepository.findById("m1")).thenReturn(Optional.of(meetingWithStatus("CANCELLED")));

        boolean result = meetingOperations.rescheduleMeeting("m1", LocalDateTime.now().plusDays(2));

        assertFalse(result);
        verify(meetingRepository, never()).save(any());
    }

    @Test
    void rescheduleMeeting_pastTime_returnsFalseAndDoesNotSave() {
        when(meetingRepository.findById("m1")).thenReturn(Optional.of(meetingWithStatus("SCHEDULED")));

        boolean result = meetingOperations.rescheduleMeeting("m1", LocalDateTime.now().minusDays(1));

        assertFalse(result);
        verify(meetingRepository, never()).save(any());
    }

    @Test
    void rescheduleMeeting_validRequest_updatesTimeAndStatusAndSaves() {
        Meeting meeting = meetingWithStatus("SCHEDULED");
        LocalDateTime newTime = LocalDateTime.now().plusDays(5);
        when(meetingRepository.findById("m1")).thenReturn(Optional.of(meeting));
        when(meetingRepository.save(meeting)).thenReturn(meeting);

        boolean result = meetingOperations.rescheduleMeeting("m1", newTime);

        assertTrue(result);
        assertEquals(newTime, meeting.getDateTime());
        assertEquals("RESCHEDULED", meeting.getStatus());
        verify(meetingRepository).save(meeting);
    }

    // ---------- cancelMeeting ----------

    @Test
    void cancelMeeting_meetingNotFound_returnsFalseAndDoesNotSave() {
        when(meetingRepository.findById("m1")).thenReturn(Optional.empty());

        assertFalse(meetingOperations.cancelMeeting("m1"));
        verify(meetingRepository, never()).save(any());
    }

    @Test
    void cancelMeeting_alreadyCancelled_returnsFalseAndDoesNotSave() {
        when(meetingRepository.findById("m1")).thenReturn(Optional.of(meetingWithStatus("CANCELLED")));

        assertFalse(meetingOperations.cancelMeeting("m1"));
        verify(meetingRepository, never()).save(any());
    }

    @Test
    void cancelMeeting_validRequest_setsCancelledAndSaves() {
        Meeting meeting = meetingWithStatus("SCHEDULED");
        when(meetingRepository.findById("m1")).thenReturn(Optional.of(meeting));
        when(meetingRepository.save(meeting)).thenReturn(meeting);

        boolean result = meetingOperations.cancelMeeting("m1");

        assertTrue(result);
        assertEquals("CANCELLED", meeting.getStatus());
        verify(meetingRepository).save(meeting);
    }
}