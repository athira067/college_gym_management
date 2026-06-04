package com.fitness.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "checkin_records")
public class CheckInRecord {
    @Id
    private String id;
    private String memberId;
    private String memberName;
    private String role;
    private LocalDateTime inTime;
    private LocalDateTime outTime;
    private LocalDateTime expectedOut;
    private String status; // "Inside", "Checked Out"
    private String registrationId;
}
