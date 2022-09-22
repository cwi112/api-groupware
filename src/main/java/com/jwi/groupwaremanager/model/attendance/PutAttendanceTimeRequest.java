package com.jwi.groupwaremanager.model.attendance;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.time.LocalTime;

@Getter
@Setter
public class PutAttendanceTimeRequest {
    @NotNull
    private LocalTime attendanceTime;
}
