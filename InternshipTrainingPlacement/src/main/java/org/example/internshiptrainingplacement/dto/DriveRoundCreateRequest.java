package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.example.internshiptrainingplacement.entity.RoundType;

@Getter
@Setter
public class DriveRoundCreateRequest {

    @NotBlank(message = "Round name is required")
    private String roundName;

    @NotNull(message = "Round type is required")
    private RoundType roundType;

    private Integer roundOrder;
    private LocalDateTime scheduledAt;
    private String venueOrLink;
    private String instructions;
}
