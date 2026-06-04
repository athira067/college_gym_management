package com.fitness;

import com.fitness.model.CheckInRecord;
import com.fitness.model.Member;
import com.fitness.repository.CheckInRecordRepository;
import com.fitness.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private CheckInRecordRepository checkInRecordRepository;

    @Override
    public void run(String... args) throws Exception {
        // Only seed if database is empty
        if (memberRepository.count() == 0) {
            // Seed members
            Member m1 = new Member(null, "M101", "Joyal Saji", "Student", "joyal@fitness.com", "22MCA004");
            Member m2 = new Member(null, "M102", "Basil Lal", "Staff", "basil@fitness.com", "22MCA004");
            Member m3 = new Member(null, "M103", "Arjun GK", "Student", "arjun@fitness.com", "22MCA004");
            Member m4 = new Member(null, "M104", "Dewang Krishna", "Student", "dewang@fitness.com", "22MCA004");

            memberRepository.save(m1);
            memberRepository.save(m2);
            memberRepository.save(m3);
            memberRepository.save(m4);

            // To make sure total members is exactly 1,248 (matching the UI card)
            for (int i = 5; i <= 1248; i++) {
                Member dummy = new Member(null, "M" + i, "Member " + i, "Student", "member" + i + "@fitness.com", "22MCA004");
                memberRepository.save(dummy);
            }

            // Seed today's checkin records to match the screenshot
            LocalDate today = LocalDate.now();

            // Joyal Saji: In 08:15 AM, Expected Out 10:15 AM, Status: Inside
            CheckInRecord r1 = new CheckInRecord(
                    null,
                    "M101",
                    "Joyal Saji",
                    "Student",
                    LocalDateTime.of(today, LocalTime.of(8, 15)),
                    null,
                    LocalDateTime.of(today, LocalTime.of(10, 15)),
                    "Inside",
                    "22MCA004"
            );

            // Basil Lal: In 07:30 AM, Out 09:30 AM, Status: Checked Out
            CheckInRecord r2 = new CheckInRecord(
                    null,
                    "M102",
                    "Basil Lal",
                    "Staff",
                    LocalDateTime.of(today, LocalTime.of(7, 30)),
                    LocalDateTime.of(today, LocalTime.of(9, 30)),
                    LocalDateTime.of(today, LocalTime.of(9, 30)),
                    "Checked Out",
                    "22MCA004"
            );

            // Arjun GK: In 09:00 AM, Expected Out 11:00 AM, Status: Inside
            CheckInRecord r3 = new CheckInRecord(
                    null,
                    "M103",
                    "Arjun GK",
                    "Student",
                    LocalDateTime.of(today, LocalTime.of(9, 0)),
                    null,
                    LocalDateTime.of(today, LocalTime.of(11, 0)),
                    "Inside",
                    "22MCA004"
            );

            // Dewang Krishna: In 06:00 AM, Out 08:00 AM, Status: Checked Out
            CheckInRecord r4 = new CheckInRecord(
                    null,
                    "M104",
                    "Dewang Krishna",
                    "Student",
                    LocalDateTime.of(today, LocalTime.of(6, 0)),
                    LocalDateTime.of(today, LocalTime.of(8, 0)),
                    LocalDateTime.of(today, LocalTime.of(8, 0)),
                    "Checked Out",
                    "22MCA004"
            );

            checkInRecordRepository.save(r1);
            checkInRecordRepository.save(r2);
            checkInRecordRepository.save(r3);
            checkInRecordRepository.save(r4);

            // To match stats: Check-ins = 342, Currently Inside = 48, Overdue = 3
            // Currently Inside target: 48 (we have 2: Joyal, Arjun) -> need 46 more.
            // Overdue target: 3 (we have 0) -> need 3. So 3 of the 46 Inside records will be overdue.

            // 1. Seed 3 overdue check-ins (expected out is in the past, still inside)
            for (int i = 1; i <= 3; i++) {
                CheckInRecord overdueRecord = new CheckInRecord(
                        null,
                        "M" + (i + 10),
                        "Overdue Member " + i,
                        "Student",
                        LocalDateTime.now().minusHours(3),
                        null,
                        LocalDateTime.now().minusHours(1),
                        "Inside",
                        "22MCA004"
                );
                checkInRecordRepository.save(overdueRecord);
            }

            // 2. Seed 43 more active (Inside) checkins (expected out is in the future)
            for (int i = 1; i <= 43; i++) {
                CheckInRecord insideRecord = new CheckInRecord(
                        null,
                        "M" + (i + 20),
                        "Active Member " + i,
                        "Student",
                        LocalDateTime.now().minusMinutes(30),
                        null,
                        LocalDateTime.now().plusHours(1).plusMinutes(30),
                        "Inside",
                        "22MCA004"
                );
                checkInRecordRepository.save(insideRecord);
            }

            // Total Inside = 2 (initial) + 3 (overdue) + 43 (active) = 48 (Matches currentlyInside = 48)
            // Total checkins so far = 4 + 3 + 43 = 50.
            // Today checkins target: 342 -> need 342 - 50 = 292 checked out records.
            for (int i = 1; i <= 292; i++) {
                CheckInRecord checkedOutRecord = new CheckInRecord(
                        null,
                        "M" + (i + 100),
                        "CheckedOut Member " + i,
                        "Student",
                        LocalDateTime.now().minusHours(5),
                        LocalDateTime.now().minusHours(3),
                        LocalDateTime.now().minusHours(3),
                        "Checked Out",
                        "22MCA004"
                );
                checkInRecordRepository.save(checkedOutRecord);
            }

            System.out.println(">> Database successfully seeded with exact UI metrics matching the screenshot!");
        }
    }
}
