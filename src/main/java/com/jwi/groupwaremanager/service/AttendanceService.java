package com.jwi.groupwaremanager.service;

import com.jwi.groupwaremanager.entity.Attendance;
import com.jwi.groupwaremanager.entity.Member;
import com.jwi.groupwaremanager.enums.attendance.AttendanceType;
import com.jwi.groupwaremanager.exception.*;
import com.jwi.groupwaremanager.model.attendance.*;
import com.jwi.groupwaremanager.model.common.ListResult;
import com.jwi.groupwaremanager.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;


    // 출근을 찍기 전, memberId를 받고 현재 시간으로 해당 아이디와 기준일이 있는지를 체크 없다면 기본값 세팅되게끔 처리

    public AttendanceTypeResponse getAttendanceDefault(long memberId) {
        Attendance attendance = attendanceRepository.findByDateCriteriaAndMember_Id(LocalDate.now(), memberId)
                .orElse(new Attendance.AttendanceNoneValueBuilder().build());

        return new AttendanceTypeResponse.AttendanceTypeResponseBuilder(attendance).build();
    }

    // 출근처리 메소드
    public void setAttendance(Member member) {
        // "이 회원"의 기준일 값 검사를 사용하는 메소드가 많음을 생각
        Optional<Attendance> findAttendance = attendanceRepository.findByDateCriteriaAndMember_Id(LocalDate.now(), member.getId());
        // member 레코드를 받아서 현재시간 기준으로 "이 회원"의 기준일 데이터가 있는지 확인해
        if (findAttendance.isPresent()) throw new CAlreadyAtWorkException();
        // 만약 데이터가 있다면 해당 예외를 던져
        Attendance attendance = new Attendance.AttendanceBuilder(member).build();
        // 처리 후 출근처리 빌더 실행
        attendanceRepository.save(attendance);
    }

    // 조퇴, 퇴근처리 메소드
    public void putAttendance(long memberId, AttendanceType attendanceType) {
        Optional<Attendance> findAttendance = attendanceRepository.findByDateCriteriaAndMember_Id(LocalDate.now(), memberId);
        // 출근 처리 없을 경우
        if (findAttendance.isEmpty()) throw new CNoCheckWorkException();
        // 중복 퇴근 예외처리
        if (findAttendance.get().getAttendanceType().equals(AttendanceType.LEAVE_WORK)) throw new CAlreadyLeaveWorkException();
        // 퇴근 후에는 다시 출근으로 변경 못한다
        if (attendanceType.equals(AttendanceType.ATTENDANCE)) throw new CAlreadyAtWorkException();
        // 같은 근태상태로 변경 시 예외처리
        if (attendanceType.equals(findAttendance.get().getAttendanceType())) throw new CNoSameDataException();
        // 중복 조퇴 예외처리
        if (findAttendance.get().getAttendanceType().equals(AttendanceType.EARLY_LEAVE_WORK)) throw new CAlreadyEarlyLeaveWorkException();

        Attendance attendance = findAttendance.get();
        attendance.putAttendanceType(attendanceType);
        attendanceRepository.save(attendance);

    }

    // 관리자 - 날짜별 조회
    public ListResult<AttendanceItem> getDateCriteria(long memberId, LocalDate dateCriteriaStart, LocalDate dateCriteriaEnd) {
        LocalDate dateStart = LocalDate.of(
                dateCriteriaStart.getYear(),
                dateCriteriaStart.getMonthValue(),
                dateCriteriaStart.getDayOfMonth()

        );

        LocalDate dateEnd = LocalDate.of(
                dateCriteriaEnd.getYear(),
                dateCriteriaEnd.getMonthValue(),
                dateCriteriaEnd.getDayOfMonth()
        );

        List<Attendance> attendances =
                attendanceRepository.findAllByDateCriteriaGreaterThanEqualAndDateCriteriaLessThanEqualAndMember_IdOrderByIdDesc
                        (dateStart, dateEnd, memberId);
        List<AttendanceItem> result = new LinkedList<>();
        attendances.forEach(attendance -> {
            AttendanceItem attendanceUserItem = new AttendanceItem.AttendanceItemBuilder(attendance).build();
            result.add(attendanceUserItem);
        });
        return ListConvertService.settingResult(result);
    }

    // 관리자 - 이름별 출퇴근 조회
    public ListResult<AttendanceItem> getNameAttendances(String name) {
        List<Attendance> attendances = attendanceRepository.findAllByMember_Name(name);

        if (attendances.isEmpty()) throw new CMissingDataException();

        List<AttendanceItem> result = new LinkedList<>();
        attendances.forEach(attendance -> {
            AttendanceItem attendanceItem = new AttendanceItem.AttendanceItemBuilder(attendance).build();
            result.add(attendanceItem);
        });
        return ListConvertService.settingResult(result);
    }

//    // 관리자가 출근시간 변경
//    public void putAttendanceTime(long memberId, LocalDate dateCriteria, PutAttendanceTimeRequest request) {
//        Attendance attendance = attendanceRepository.findByDateCriteriaAndMember_Id(dateCriteria, memberId).orElseThrow(CMissingDataException::new);
//        attendance.putAttendanceTime(request);
//        attendanceRepository.save(attendance);
//    }
//    // 관리자가 퇴근시간 변경
//    public void putLeaveTime(long memberId, LocalDate dateCriteria, PutLeaveTimeRequest request) {
//        Attendance attendance = attendanceRepository.findByDateCriteriaAndMember_Id(dateCriteria, memberId).orElseThrow(CMissingDataException::new);
//        attendance.putLeaveTime(request);
//        attendanceRepository.save(attendance);
//    }
//
//    // 관리자가 조퇴시간 변경
//    public void putEarlyLeaveTime(long memberId, LocalDate dateCriteria, PutEarlyLeaveTimeRequest request) {
//        Attendance attendance = attendanceRepository.findByDateCriteriaAndMember_Id(dateCriteria, memberId).orElseThrow(CMissingDataException::new);
//        attendance.putEarlyLeaveTime(request);
//        attendanceRepository.save(attendance);
//    }
}
