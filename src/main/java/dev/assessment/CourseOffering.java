package dev.assessment;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CourseOffering {

    private final int capacity;
    private final Set<String> qualified = new HashSet<>();
    private final Set<String> enrolled = new LinkedHashSet<>();
    private final Set<String> waiting = new LinkedHashSet<>();

    public CourseOffering(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("Capacity must be positive");
        this.capacity = capacity;
    }

    private boolean valid(String id) {
        return id != null && id.matches("[A-Za-z0-9_-]{1,64}");
    }

    public synchronized RegistrationStatus prerequisite(String id, boolean met) {
        if (!valid(id)) return RegistrationStatus.INVALID_ID;
        if (met) qualified.add(id);
        else qualified.remove(id);
        return met ? RegistrationStatus.QUALIFIED : RegistrationStatus.REVOKED;
    }

    public synchronized RegistrationStatus enroll(String id) {
        if (!valid(id)) return RegistrationStatus.INVALID_ID;
        if (enrolled.contains(id)) return RegistrationStatus.ALREADY_ENROLLED;
        if (!qualified.contains(id)) return RegistrationStatus.PREREQUISITE_REQUIRED;
        if (waiting.contains(id)) return RegistrationStatus.ALREADY_WAITING;
        if (enrolled.size() < capacity) {
            enrolled.add(id);
            return RegistrationStatus.ENROLLED;
        }
        waiting.add(id);
        return RegistrationStatus.WAITLISTED;
    }

    public synchronized Drop drop(String id) {
        if (!valid(id)) return new Drop(RegistrationStatus.INVALID_ID, null);
        if (!enrolled.remove(id)) return new Drop(RegistrationStatus.NOT_ENROLLED, null);
        var queue = waiting.iterator();
        while (queue.hasNext()) {
            String next = queue.next();
            queue.remove();
            if (qualified.contains(next)) {
                enrolled.add(next);
                return new Drop(RegistrationStatus.DROPPED, next);
            }
        }
        return new Drop(RegistrationStatus.DROPPED, null);
    }

    public synchronized State state() {
        return new State(capacity, List.copyOf(enrolled), List.copyOf(waiting));
    }
}
