package com.jwi.groupwaremanager.controller;

import com.jwi.groupwaremanager.entity.Attendance;
import com.jwi.groupwaremanager.entity.Member;
import com.jwi.groupwaremanager.enums.attendance.AttendanceType;
import com.jwi.groupwaremanager.model.attendance.*;
import com.jwi.groupwaremanager.model.common.CommonResult;
import com.jwi.groupwaremanager.model.common.ListResult;
import com.jwi.groupwaremanager.model.common.SingleResult;
import com.jwi.groupwaremanager.service.AttendanceService;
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


@Api(tags = "출결 관리")
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/attendance")
public class AttendanceController {
   private final AttendanceService attendanceService;
   private final MemberService memberService;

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

   @ApiImplicitParams({
           @ApiImplicitParam(name = "memberId", value = "직원 등록번호", required = true)
   })
   @ApiOperation(value = "관리자가 날짜별 조회")
   @GetMapping("/get-date-criteria/{memberId}")
   public ListResult<AttendanceItem> getDateCriteria(
           @PathVariable long memberId,
           @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd")LocalDate dateStart,
           @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd")LocalDate dateEnd
           ) {
       return ResponseService.getListResult(attendanceService.getDateCriteria(memberId, dateStart, dateEnd), true);
   }

   @ApiOperation(value = "관리자가 이름별 조회")
   @GetMapping("/name-all")
   public ListResult<AttendanceItem> getNameAttendance(String name) {
       return ResponseService.getListResult(attendanceService.getNameAttendances(name), true);
   }

//   @ApiOperation(value = "관리자가 출근시간 변경")
//   @PutMapping("/attendance/{memberId}")
//   public CommonResult putAttendanceTime(
//           @PathVariable long memberId,
//           @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateCriteria,
//           @RequestBody @Valid PutAttendanceTimeRequest request) {
//       Member member = memberService.getMemberId(memberId);
//       attendanceService.putAttendanceTime(member.getId(), dateCriteria, request);
//
//       return ResponseService.getSuccessResult();
//   }
//
//    @ApiOperation(value = "관리자가 퇴근시간 변경")
//    @PutMapping("/leave/{memberId}")
//    public CommonResult putLeaveTime(
//            @PathVariable long memberId,
//            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateCriteria,
//            @RequestBody @Valid PutLeaveTimeRequest request) {
//        Member member = memberService.getMemberId(memberId);
//        attendanceService.putLeaveTime(member.getId(), dateCriteria, request);
//
//        return ResponseService.getSuccessResult();
//    }
//
//    @ApiOperation(value = "관리자가 조퇴시간 변경")
//    @PutMapping("/early-leave/{memberId}")
//    public CommonResult putEarlyLeaveTime(
//            @PathVariable long memberId,
//            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateCriteria,
//            @RequestBody @Valid PutEarlyLeaveTimeRequest request) {
//        Member member = memberService.getMemberId(memberId);
//        attendanceService.putEarlyLeaveTime(member.getId(), dateCriteria, request);
//
//        return ResponseService.getSuccessResult();
//    }
}
