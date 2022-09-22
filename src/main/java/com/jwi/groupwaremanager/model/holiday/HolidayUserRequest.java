package com.jwi.groupwaremanager.model.holiday;

import com.jwi.groupwaremanager.enums.holiday.HolidayType;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Getter
@Setter
public class HolidayUserRequest {
    @NotNull
    @Length(min = 5, max = 20)
    private String title;

    @NotNull
    @Length(min = 1, max = 50)
    private String content;

    @NotNull
    @Enumerated(EnumType.STRING)
    private HolidayType holidayType;

    @NotNull
    private LocalDateTime startHoliday;

    @NotNull
    private LocalDateTime endHoliday;

    @NotNull
    private Float useHoliday;
}
