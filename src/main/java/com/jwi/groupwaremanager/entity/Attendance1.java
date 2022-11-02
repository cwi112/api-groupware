//package com.jwi.groupwaremanager.entity;
//
//import com.jwi.groupwaremanager.enums.attendance.AttendanceType;
//import com.jwi.groupwaremanager.interfaces.CommonModelBuilder;
//import io.swagger.annotations.ApiModelProperty;
//import lombok.AccessLevel;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//
//import javax.persistence.*;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//
//@Entity
//@Getter
//@NoArgsConstructor(access = AccessLevel.PROTECTED)
//public class Attendance1 {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ApiModelProperty(notes = "직원 등록번호")
//    @Column(nullable = false)
//    private Long memberId;
//
//    @ApiModelProperty(notes = "근태상태")
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false, length = 16)
//    private AttendanceType attendanceType;
//
//    @ApiModelProperty(notes = "출근시간")
//    @Column(nullable = false)
//    private LocalTime dateAttendance;
//
//    @ApiModelProperty(value = "기준일")
//    @Column(nullable = false)
//    private LocalDate dateBase;
//
//    @ApiModelProperty(value = "퇴근시간")
//    private LocalTime leaveTime;
//
//    @ApiModelProperty(value = "조퇴시간")
//    private LocalTime earlyLeaveTime;
//
//    @Column(nullable = false)
//    private LocalDateTime dateUpdate;
//
//    public void putAttendanceType(AttendanceType attendanceType) {
//        this.attendanceType = attendanceType;
//
//        switch (attendanceType) {
//            case EARLY_LEAVE_WORK -> this.earlyLeaveTime = LocalTime.now();
//            case LEAVE_WORK -> this.leaveTime = LocalTime.now();
//        }
//        this.dateUpdate = LocalDateTime.now();
//    }
//
//    private Attendance1(AttendanceBuilder builder) {
//        this.memberId = builder.memberId;
//        this.attendanceType = builder.attendanceType;
//        this.dateAttendance = builder.dateAttendance;
//        this.dateBase = builder.dateBase;
//        this.dateUpdate = builder.dateUpdate;
//    }
//    // 출근버튼을 누르게 될 경우 로직
//    public static class AttendanceBuilder implements CommonModelBuilder<Attendance1> {
//
//        private final Long memberId;
//        private final AttendanceType attendanceType;
//        private final LocalTime dateAttendance;
//        private final LocalDate dateBase;
//        private final LocalDateTime dateUpdate;
//
//        public AttendanceBuilder(Long memberId) {
//            this.memberId = memberId;
//            this.attendanceType = AttendanceType.ATTENDANCE;
//            this.dateAttendance = LocalTime.now();
//            this.dateBase = LocalDate.now();
//            this.dateUpdate = LocalDateTime.now();
//        }
//
//        @Override
//        public Attendance1 build() {
//            return new Attendance1(this);
//        }
//    }
//
//    private Attendance1(AttendanceNoneValueBuilder builder) {
//        this.attendanceType = builder.attendanceType;
//    }
//
//    // 상태없음을 구현하기 위한 빌더
//    public static class AttendanceNoneValueBuilder implements CommonModelBuilder<Attendance1> {
//
//        private final AttendanceType attendanceType;
//
//        public AttendanceNoneValueBuilder() {
//            this.attendanceType = AttendanceType.NONE;
//        }
//
//        @Override
//        public Attendance1 build() {
//            return new Attendance1(this);
//        }
//    }
//}
