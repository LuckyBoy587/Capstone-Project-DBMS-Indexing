package org.example.internshiptrainingplacement.dto;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.example.internshiptrainingplacement.entity.RoundType;

@Getter
@Setter
public class DriveRoundResponse {
    private Long roundId;
    private Long driveId;
    private String roundName;
    private RoundType roundType;
    private Integer roundOrder;
    private LocalDateTime scheduledAt;
    private String venueOrLink;
    private String instructions;
}
