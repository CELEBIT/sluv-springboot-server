package com.sluv.api.migration.json;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sluv.domain.notice.enums.NoticeType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class JavaJsonRequest {
    @NotBlank
    private String name;

    @Min(1)
    private Integer quantity = 1;

    @JsonProperty("isVisible")
    private Boolean isVisible = true;

    private LocalDateTime scheduledAt;
    private String note;
    private NoticeType type;
}
