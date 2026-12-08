# AI assistance and verification

## Prompt and scope

The applicant supplied the assessment and job description to Codex and asked, “Please have a look on the assingmnet and also the Job description and create a Seprate project and it should be in java spring boot.” Local file paths and personal details are omitted here.

## Response and disposition in this implementation

Codex drafted the implementation, tests and documentation. It selected the assessment's in-memory fallback because no course starter accompanied the request.

| Suggestion | Disposition and affected work | Verification |
| --- | --- | --- |
| Keep one offering in a Spring-managed service with a thin CLI. | Used in CourseOffering and WaitlistApplication. | Packaged and launched the executable JAR. |
| Preserve insertion order while preventing duplicate entries. | Used LinkedHashSet and a synchronized drop operation in CourseOffering. | Tests check repeated requests, FIFO order and concurrent seat claims. |
| Recheck eligibility when a seat opens and discard each revoked learner encountered. | Used in drop and documented in README. | The queue test verifies that a discarded learner can requalify and rejoin at the tail. |

## Observed results

Codex ran Maven 3.9.11 with JDK 22, targeting Java 17. The initial offline package attempt found missing build dependencies. Running Maven package with dependency resolution enabled succeeded. Surefire reported five tests, zero failures, zero errors and zero skipped.

A separate invocation of the packaged JAR processed the README transcript with capacity one. It returned `Drop[status=DROPPED, promoted=chen]` and `State[capacity=1, enrolled=[chen], waiting=[]]`.

These are AI-run checks. The candidate's independent review and any resulting edits or decisions remain to be recorded by the candidate. The scorecard named in the assessment was not included with the supplied materials.

## Follow-up AI-assisted decisions

| Applicant prompt | Decision and files affected | Verification |
| --- | --- | --- |
| “Can you check the Enum and create as seprate from the class and use in the class whenever needed.” | Codex extracted the nested status enum into `RegistrationStatus.java` and updated `CourseOffering.java` and `CourseOfferingTest.java` to use it. | Maven compiled the change and all five tests passed. |
| “Can we create seprate record class or find to use in the existing java class.?” | Codex initially recommended keeping the records nested. Following the applicant's request, it extracted them into `Drop.java` and `State.java`, kept their names and components, and updated the offering and its tests. | A fresh build from the POM and source compiled five production files. All five tests passed, and the packaged application produced the documented drop and state results. |

## Evidence for the AI-Assisted scorecard

The assessment names `Course-Registration-Rubric-Score.md`. Its official criteria and scale are pending receipt of that file. The entries below identify evidence against the PDF acceptance criteria for the single-offering CLI.

| PDF criterion | Evidence and verification status |
| --- | --- |
| 1. Available seat and prerequisite | Verified by JUnit for one seat. In a separate packaged run at the default capacity of two, eligible A and B both enrolled. |
| 2. Waitlist and duplicates | Verified by `oneSeatAndOneQueueEntryPerLearner`, which checks both duplicate statuses and the exact waiting list. |
| 3. Earliest eligible promotion | Verified by `skipsRevokedHeadAndPreservesFifo`, which asserts the promoted learner and the remaining order. |
| 4. Ineligibility policy | The README defines removal when an ineligible learner reaches the head. Tests cover removal and rejoining at the tail. The packaged run also verified that requalification before processing preserves priority. |
| 5. Invalid requests and repeated drops | Verified by `invalidAndRepeatedDropsPreserveState` using returned results and before/after snapshots. |
| 6. Focused tests and concurrency | Five JUnit tests passed, including two simultaneous requests for the last seat. Multi-seat behavior was exercised through the packaged CLI. Automated coverage for capacity greater than one remains a gap. |
| 7. Responsible AI use | Prompts, decisions, affected files, and AI-run checks are recorded above. Independent candidate verification is pending. |

For candidate verification, run the README example at capacity one. Before running it, record which learner you expect to be promoted and why. Afterward, add the command, observed result, and your decision about the implementation. When the official scorecard is available, map this evidence to its applicable rows and use its stated rating scale.
