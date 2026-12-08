# Course Waitlist

A Java 17 Spring Boot console application for a single course offering. Open this folder as a Maven project in IntelliJ. Use JDK 17 or newer and Maven 3.6.3 or newer.

## Run

```shell
mvn test
mvn package
java -jar target/course-waitlist-1.0.0.jar --course.capacity=1
```

Alternatively run WaitlistApplication.main in IntelliJ with the same program argument. Capacity defaults to two. Enter one command per line.

```text
qualify alice
qualify bob
qualify chen
enroll alice
enroll bob
enroll chen
revoke bob
drop alice
state
quit
```

The drop should promote chen. The snapshot should show chen enrolled and an empty waitlist. Commands and learner IDs are case-sensitive. Type quit or send EOF to exit.

## Design specification

CourseOffering owns one positive, fixed capacity, a set of learners who have passed the prerequisite, a set of enrolled IDs, and an insertion-ordered waitlist. The Spring console adapter parses commands and prints the service result. IDs are 1–64 ASCII letters, digits, underscores or hyphens.

- **Prerequisite.** A learner starts unqualified. The qualify and revoke commands simulate updates to one prerequisite record. Revoking eligibility leaves existing enrollment intact. Eligibility is checked on admission and again at promotion.
- **Enrollment.** An eligible newcomer takes an available seat or joins the tail. Duplicate requests preserve the original seat or queue position. An enrolled learner gets ALREADY_ENROLLED even after revocation. A revoked waiting learner requesting enrollment gets PREREQUISITE_REQUIRED and retains their position until processed.
- **Drop and promotion.** Only an enrolled learner can drop. A successful drop releases one seat. Starting at the head, remove each ineligible learner permanently until an eligible learner is promoted or the queue is empty. A removed learner can qualify and rejoin at the tail. Requalification before reaching the head preserves the original position.
- **Invariants.** Enrollment stays within capacity. An ID occurs at most once across enrollment and the waitlist. After each operation, a nonempty waitlist implies full enrollment. Invalid requests and unsuccessful drops leave all three sets unchanged.
- **Concurrency.** One monitor guards all operations, including eligibility updates, promotion and snapshot creation. Concurrent arrivals are ordered by successful queue insertion. Readers receive immutable copies. Set operations take expected constant time. Dropping can scan the queue once.
- **Limits.** State lasts for one process. The console trusts its operator to supply prerequisite updates. Multiple instances would each own separate seats. Durable or distributed registration would need shared transactional state.

## Verification

CourseOfferingTest checks seat allocation, duplicate requests, prerequisite failure, skip-and-promote order, an exhausted queue, invalid input, repeated drops and concurrent claims. The example above exercises the packaged application. See AI-USE.md for provenance and review evidence.
