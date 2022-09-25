package com.jwi.groupwaremanager.controller;

import com.jwi.groupwaremanager.entity.Attendance;
import com.jwi.groupwaremanager.entity.HolidayUpload;
import com.jwi.groupwaremanager.entity.Member;
import com.jwi.groupwaremanager.enums.attendance.AttendanceType;
import com.jwi.groupwaremanager.model.attendance.*;
import com.jwi.groupwaremanager.model.common.CommonResult;
import com.jwi.groupwaremanager.model.common.ListResult;
import com.jwi.groupwaremanager.model.common.SingleResult;
import com.jwi.groupwaremanager.repository.AttendanceRepository;
import com.jwi.groupwaremanager.service.AttendanceService;
import com.jwi.groupwaremanager.service.ListConvertService;
import com.jwi.groupwaremanager.service.MemberService;
import com.jwi.groupwaremanager.service.ResponseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;


@Api(tags = "출결 관리")
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/attendance")
public class AttendanceController {
   private final AttendanceService attendanceService;
   private final MemberService memberService;


   // 관리자

   @ApiOperation(value = "관리자가 날짜별 조회")
   @GetMapping("/get-date-criteria")
   public ListResult<AttendanceItem> getDateCriteria(
           @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd")LocalDate dateStart,
           @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd")LocalDate dateEnd
           ) {
       if (dateStart != null && dateEnd != null) {
           return ResponseService.getListResult(attendanceService.getDateCriteria(dateStart, dateEnd), true);
       } else return ResponseService.getListResult(attendanceService.getListAttendance(), true);
   }

   @ApiOperation(value = "관리자가 이름별 조회")
   @GetMapping("/name-all")
   public ListResult<AttendanceItem> getNameAttendance(String name) {
       return ResponseService.getListResult(attendanceService.getNameAttendances(name), true);
   }

    @ApiOperation(value = "전체 출퇴근 리스트 조회 (관리자용)")
    @GetMapping("/list-all")
    public ListResult<AttendanceItem> getListAttendance() {
        return ResponseService.getListResult(attendanceService.getListAttendance(), true);
    }

    // 직원용
   @ApiImplicitParams({
           @ApiImplicitParam(name = "memberId", value = "직원 등록번호", required = true)
   })
   @ApiOperation(value = "이달의 근무일수 확인(년, 월 줘야함)")
   @GetMapping("/month-work-day/{memberId}")
   public long getMonthWorkDay(@PathVariable long memberId, int year, int month) {
       Member member = memberService.getMemberId(memberId);
       return attendanceService.getMonthWork(member, year, month);
   }

    @ApiImplicitParams({
            @ApiImplicitParam(name = "memberId", value = "직원 등록번호", required = true)
    })
    @ApiOperation(value = "이달의 근무일수 확인(년, 월 안 줌)")
    @GetMapping("/month-work-day-copy/{memberId}")
    public long getMonthWorkDay(@PathVariable long memberId) {
        Member member = memberService.getMemberId(memberId);
        return attendanceService.getMonthWorkCopy(member);
    }

    @ApiOperation(value = "오늘의 출퇴근 시간 확인 (직원용)")
    @GetMapping("/today-user/{memberId}")
    public SingleResult<AttendanceUserItem> getTodayAttendance(@PathVariable long memberId) {
       return ResponseService.getSingleResult(attendanceService.getTodayAttendance(memberId));
    }

    // 출퇴근
    @ApiImplicitParams({
            @ApiImplicitParam(name = "memberId", value = "사원 등록번호", required = true)
    })
    @ApiOperation(value = "출근 전")
    @GetMapping("/default/{memberId}")
    public SingleResult<AttendanceTypeResponse> getAttendanceDefault(@PathVariable long memberId) {
        Member member = memberService.getMemberId(memberId);
        return ResponseService.getSingleResult(attendanceService.getAttendanceDefault(member.getId()));
    }

    @ApiOperation(value = "출근 등록")
    @PostMapping("/attendance/{memberId}")
    public CommonResult setAttendance(@PathVariable long memberId) {
        Member member = memberService.getMemberId(memberId);
        attendanceService.setAttendance(member);

        return ResponseService.getSuccessResult();
    }

    @ApiImplicitParams({
            @ApiImplicitParam(name = "memberId", value = "사원 등록번호", required = true)
    })
    @ApiOperation(value = "퇴근 및 조퇴")
    @PutMapping("/put-attendance/{memberId}")
    public CommonResult putAttendance(@PathVariable long memberId, AttendanceType attendanceType) {
        Member member = memberService.getMemberId(memberId);
        attendanceService.putAttendance(memberId, attendanceType);

        return ResponseService.getSuccessResult();
    }
}
