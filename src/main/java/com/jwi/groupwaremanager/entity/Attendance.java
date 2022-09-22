package com.jwi.groupwaremanager.entity;

import com.jwi.groupwaremanager.enums.attendance.AttendanceType;
import com.jwi.groupwaremanager.interfaces.CommonModelBuilder;
import com.jwi.groupwaremanager.model.attendance.AttendanceUserRequest;
import com.jwi.groupwaremanager.model.attendance.PutAttendanceTimeRequest;
import com.jwi.groupwaremanager.model.attendance.PutEarlyLeaveTimeRequest;
import com.jwi.groupwaremanager.model.attendance.PutLeaveTimeRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty(value = "직원 등록번호", required = true)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "memberId")
    private Member member;

    @ApiModelProperty(value = "근태상태")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AttendanceType attendanceType;

    @ApiModelProperty(value = "출근시간")
    @Column(nullable = false)
    private LocalTime attendanceTime;

    @ApiModelProperty(value = "기준일")
    @Column(nullable = false)
    private LocalDate dateCriteria;

    @ApiModelProperty(value = "퇴근시간")
    private LocalTime leaveTime;

    @ApiModelProperty(value = "조퇴시간")
    private LocalTime earlyLeaveTime;

    @Column(nullable = false)
    private LocalDateTime dateUpdate;

    public void putEarlyLeaveTime(PutEarlyLeaveTimeRequest request) {
        this.earlyLeaveTime = request.getEarlyLeaveTime();
        this.dateUpdate = LocalDateTime.now();
    }

    public void putLeaveTime(PutLeaveTimeRequest request) {
        this.leaveTime = request.getLeaveTime();
        this.dateUpdate = LocalDateTime.now();
    }

    public void putAttendanceTime(PutAttendanceTimeRequest request) {
        this.attendanceTime = request.getAttendanceTime();
        this.dateUpdate = LocalDateTime.now();
    }

    public void putAttendanceType(AttendanceType attendanceType) {
        this.attendanceType = attendanceType;

        switch (attendanceType) {
            case EARLY_LEAVE_WORK -> this.earlyLeaveTime = LocalTime.now();
            case LEAVE_WORK -> this.leaveTime = LocalTime.now();
        }
        this.dateUpdate = LocalDateTime.now();
    }

    private Attendance(AttendanceBuilder builder) {
        this.member = builder.member;
        this.attendanceType = builder.attendanceType;
        this.attendanceTime = builder.attendanceTime;
        this.dateCriteria = builder.dateCriteria;
        this.dateUpdate = builder.dateUpdate;
    }
    // 출근버튼을 누르게 될 경우 로직
    public static class AttendanceBuilder implements CommonModelBuilder<Attendance> {

        private final Member member;
        private final AttendanceType attendanceType;
        private final LocalTime attendanceTime;
        private final LocalDate dateCriteria;

        private final LocalDateTime dateUpdate;

        public AttendanceBuilder(Member member) {
            this.member = member;
            this.attendanceType = AttendanceType.ATTENDANCE;
            this.attendanceTime = LocalTime.now();
            this.dateCriteria = LocalDate.now();
            this.dateUpdate = LocalDateTime.now();
        }

        @Override
        public Attendance build() {
            return new Attendance(this);
        }
    }

    private Attendance(AttendanceNoneValueBuilder builder) {
        this.attendanceType = builder.attendanceType;
    }

    // 상태없음을 구현하기 위한 빌더
    public static class AttendanceNoneValueBuilder implements CommonModelBuilder<Attendance> {

        private final AttendanceType attendanceType;

        public AttendanceNoneValueBuilder() {
            this.attendanceType = AttendanceType.NONE;
        }

        @Override
        public Attendance build() {
            return new Attendance(this);
        }
    }
}
