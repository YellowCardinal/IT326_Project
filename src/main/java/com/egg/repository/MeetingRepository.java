package com.egg.repository;

import com.egg.model.Meeting;
import java.util.List;
import java.util.Optional;

/**Data access operations for meeting documents in the meeting collection. */
public abstract class MeetingRepository {

    public abstract Meeting save(Meeting meeting);

    public abstract Optional<Meeting> findById(String id);

    public abstract List<Meeting> findAll();

    public abstract void deleteById(String id);
}
