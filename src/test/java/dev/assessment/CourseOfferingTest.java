package dev.assessment;

import static dev.assessment.RegistrationStatus.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;

class CourseOfferingTest {
    final CourseOffering course = new CourseOffering(1);

    void qualify(String... ids) {
        for (String id : ids) course.prerequisite(id, true);
    }

    @Test void oneSeatAndOneQueueEntryPerLearner() {
        qualify("A", "B");
        assertEquals(ENROLLED, course.enroll("A"));
        assertEquals(ALREADY_ENROLLED, course.enroll("A"));
        assertEquals(WAITLISTED, course.enroll("B"));
        assertEquals(ALREADY_WAITING, course.enroll("B"));
        assertEquals(List.of("B"), course.state().waiting());
    }

    @Test void skipsRevokedHeadAndPreservesFifo() {
        qualify("A", "B", "C", "D");
        for (String id : List.of("A","B","C","D")) course.enroll(id);
        course.prerequisite("B", false);
        assertEquals(new Drop(DROPPED,"C"), course.drop("A"));
        assertEquals(List.of("C"), course.state().enrolled());
        assertEquals(List.of("D"), course.state().waiting());
        qualify("B");
        assertEquals(WAITLISTED, course.enroll("B"));
        assertEquals("D", course.drop("C").promoted());
        assertEquals("B", course.drop("D").promoted());
    }

    @Test void prerequisiteRequiredAndExhaustedQueueLeavesFreeSeat() {
        assertEquals(PREREQUISITE_REQUIRED, course.enroll("A"));
        qualify("A","B");
        course.enroll("A");
        course.enroll("B");
        course.prerequisite("B", false);
        assertEquals(new Drop(DROPPED,null), course.drop("A"));
        assertEquals(new State(1,List.of(),List.of()), course.state());
    }

    @Test void invalidAndRepeatedDropsPreserveState() {
        qualify("A","B");
        course.enroll("A");
        course.enroll("B");
        var before = course.state();
        assertEquals(INVALID_ID, course.drop(" ").status());
        assertEquals(INVALID_ID, course.enroll(null));
        assertEquals(INVALID_ID, course.prerequisite("bad id",true));
        assertEquals(NOT_ENROLLED, course.drop("B").status());
        assertEquals("INVALID_COMMAND", WaitlistApplication.execute(course,"drop A B"));
        assertEquals(before, course.state());
        course.drop("A");
        var after = course.state();
        assertEquals(NOT_ENROLLED, course.drop("A").status());
        assertEquals(after, course.state());
    }

    @Test void twoRequestsCompeteForLastSeat() throws Exception {
        qualify("A","B");
        var pool = Executors.newFixedThreadPool(2);
        var start = new CyclicBarrier(2);
        try {
            Callable<RegistrationStatus> first = () -> { start.await(5,TimeUnit.SECONDS); return course.enroll("A"); };
            var a = pool.submit(first);
            var b = pool.submit(() -> { start.await(5,TimeUnit.SECONDS); return course.enroll("B"); });
            assertEquals(java.util.Set.of(ENROLLED,WAITLISTED),
                java.util.Set.of(a.get(10,TimeUnit.SECONDS), b.get(10,TimeUnit.SECONDS)));
            assertEquals(1, course.state().enrolled().size());
            assertEquals(1, course.state().waiting().size());
        } finally {
            pool.shutdownNow();
        }
    }
}
