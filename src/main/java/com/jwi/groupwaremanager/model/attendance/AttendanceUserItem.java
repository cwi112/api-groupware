package com.jwi.groupwaremanager.model.attendance;

import com.jwi.groupwaremanager.entity.Attendance;
import com.jwi.groupwaremanager.interfaces.CommonModelBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AttendanceUserItem {
    @ApiModelProperty(value = "출근시간")
    private LocalTime attendanceTime;

    @ApiModelProperty(value = "퇴근시간")
    private LocalTime leaveTime;

    @ApiModelProperty(value = "조퇴시간")
    private LocalTime earlyLeaveTime;

    private AttendanceUserItem(AttendanceUserItemBuilder builder) {
        this.attendanceTime = builder.attendanceTime;
        this.leaveTime = builder.leaveTime;
        this.earlyLeaveTime = builder.earlyLeaveTime;
    }

    public static class AttendanceUserItemBuilder implements CommonModelBuilder<AttendanceUserItem> {

        private final LocalTime attendanceTime;
        private final LocalTime leaveTime;
        private final LocalTime earlyLeaveTime;

        public AttendanceUserItemBuilder(Attendance attendance) {
            this.attendanceTime = attendance.getAttendanceTime();
            this.leaveTime = attendance.getLeaveTime();
            this.earlyLeaveTime = attendance.getEarlyLeaveTime();
        }

        @Override
        public AttendanceUserItem build() {
            return new AttendanceUserItem(this);
        }
    }
}
