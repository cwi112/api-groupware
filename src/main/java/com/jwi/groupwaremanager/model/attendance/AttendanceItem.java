package com.jwi.groupwaremanager.model.attendance;

import com.jwi.groupwaremanager.entity.Attendance;
import com.jwi.groupwaremanager.interfaces.CommonModelBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@NoArgsConstructor
public class AttendanceItem {
    @ApiModelProperty(notes = "출결 등록번호")
    private Long attendanceId;

    @ApiModelProperty(notes = "이름")
    private String memberName;

    @ApiModelProperty(notes = "출퇴근 여부")
    private String attendanceType;

    @ApiModelProperty(notes = "출근시간")
    private LocalTime dateAttendance;

    @ApiModelProperty(notes = "퇴근시간")
    private LocalTime dateLeave;

    private LocalTime earlyLeaveTime;

    @ApiModelProperty(notes = "기준일자")
    private LocalDate dateBase;


    private AttendanceItem(AttendanceItemBuilder builder) {
        this.attendanceId = builder.attendanceId;
        this.memberName = builder.memberName;
        this.attendanceType = builder.attendanceType;
        this.dateAttendance = builder.dateAttendance;
        this.dateLeave = builder.dateLeave;
        this.earlyLeaveTime = builder.earlyLeaveTime;
        this.dateBase = builder.dateBase;
    }

    public static class AttendanceItemBuilder implements CommonModelBuilder<AttendanceItem> {

        private final Long attendanceId;
        private final String memberName;
        private final String attendanceType;
        private final LocalTime dateAttendance;
        private final LocalTime dateLeave;
        private final LocalTime earlyLeaveTime;
        private final LocalDate dateBase;

        public AttendanceItemBuilder(Attendance attendance) {
            this.attendanceId = attendance.getId();
            this.memberName = attendance.getMember().getName();
            this.attendanceType = attendance.getAttendanceType().getName();
            this.dateAttendance = attendance.getAttendanceTime();
            this.dateLeave = attendance.getLeaveTime();
            this.earlyLeaveTime = attendance.getEarlyLeaveTime();
            this.dateBase = attendance.getDateCriteria();
    }

        @Override
        public AttendanceItem build() {
            return new AttendanceItem(this);
        }
    }
}
