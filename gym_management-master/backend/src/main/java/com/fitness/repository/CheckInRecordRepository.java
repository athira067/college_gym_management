package com.fitness.repository;

import com.fitness.model.CheckInRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface CheckInRecordRepository extends MongoRepository<CheckInRecord, String> {
    List<CheckInRecord> findByStatus(String status);
    Optional<CheckInRecord> findFirstByMemberIdAndStatusOrderByInTimeDesc(String memberId, String status);
}
