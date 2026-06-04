package com.fitness.service;

import com.fitness.model.CheckInRecord;
import com.fitness.model.Member;
import com.fitness.repository.CheckInRecordRepository;
import com.fitness.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class CheckInService {

    @Autowired
    private CheckInRecordRepository checkInRecordRepository;

    @Autowired
    private MemberRepository memberRepository;

    public CheckInRecord checkIn(String memberId) {
        // If member is already checked in, return the existing active record
        Optional<CheckInRecord> activeRecord = checkInRecordRepository
                .findFirstByMemberIdAndStatusOrderByInTimeDesc(memberId, "Inside");
        if (activeRecord.isPresent()) {
            return activeRecord.get();
        }

        // Find or create Member
        Member member = memberRepository.findByMemberId(memberId)
                .orElseGet(() -> {
                    Member newMember = new Member();
                    newMember.setMemberId(memberId);
                    newMember.setName("Member " + memberId);
                    newMember.setRole("Student");
                    newMember.setEmail(memberId.toLowerCase() + "@fitness.com");
                    return memberRepository.save(newMember);
                });

        // Create new CheckInRecord
        CheckInRecord record = new CheckInRecord();
        record.setMemberId(memberId);
        record.setMemberName(member.getName());
        record.setRole(member.getRole());
        record.setRegistrationId(member.getRegistrationId());
        record.setInTime(LocalDateTime.now());
        record.setExpectedOut(LocalDateTime.now().plusHours(2)); // default 2 hour session
        record.setStatus("Inside");

        return checkInRecordRepository.save(record);
    }

    public CheckInRecord checkOut(String memberId) {
        // Find active record
        CheckInRecord record = checkInRecordRepository
                .findFirstByMemberIdAndStatusOrderByInTimeDesc(memberId, "Inside")
                .orElseThrow(() -> new IllegalArgumentException("Member is not currently checked in."));

        record.setOutTime(LocalDateTime.now());
        record.setStatus("Checked Out");

        return checkInRecordRepository.save(record);
    }
}
