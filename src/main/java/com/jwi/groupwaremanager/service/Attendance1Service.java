//package com.jwi.groupwaremanager.service;
//
//import com.jwi.groupwaremanager.entity.Attendance;
//import com.jwi.groupwaremanager.entity.Member;
//import com.jwi.groupwaremanager.enums.attendance.AttendanceType;
//import com.jwi.groupwaremanager.exception.*;
//import com.jwi.groupwaremanager.model.attendance.*;
//import com.jwi.groupwaremanager.model.common.ListResult;
//import com.jwi.groupwaremanager.repository.AttendanceRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDate;
//import java.util.Calendar;
//import java.util.LinkedList;
//import java.util.List;
//import java.util.Optional;
//
//@Service
//@RequiredArgsConstructor
//public class AttendanceService {
//    private final AttendanceRepository attendanceRepository;
//
//
//    // 출근을 찍기 전, memberId를 받고 현재 시간으로 해당 아이디와 기준일이 있는지를 체크 없다면 기본값 세팅되게끔 처리
//
//    public AttendanceTypeResponse getAttendanceDefault(long memberId) {
//        Attendance attendance = attendanceRepository.findByDateBaseAndMember_Id(LocalDate.now(), memberId)
//                .orElse(new Attendance.AttendanceNoneValueBuilder().build());
//
//        return new AttendanceTypeResponse.AttendanceTypeResponseBuilder(attendance).build();
//    }
//
//    // 출근처리 메소드
//    public void setAttendance(long memberId) {
//        // "이 회원"의 기준일 값 검사를 사용하는 메소드가 많음을 생각
//        Optional<Attendance> findAttendance = attendanceRepository.findByDateBaseAndMember_Id(LocalDate.now(), memberId);
//        // member 레코드를 받아서 현재시간 기준으로 "이 회원"의 기준일 데이터가 있는지 확인해
//        if (findAttendance.isPresent()) throw new CAlreadyAtWorkException();
//        // 만약 데이터가 있다면 해당 예외를 던져
//        Attendance attendance = new Attendance.AttendanceBuilder(memberId).build();
//        // 처리 후 출근처리 빌더 실행
//        attendanceRepository.save(attendance);
//    }
//
//    // 조퇴, 퇴근처리 메소드
//    public void putAttendance(long memberId, AttendanceType attendanceType) {
//        Optional<Attendance> findAttendance = attendanceRepository.findByDateBaseAndMember_Id(LocalDate.now(), memberId);
//        // 출근 처리 없을 경우
//        if (findAttendance.isEmpty()) throw new CNoCheckWorkException();
//        // 중복 퇴근 예외처리
//        if (findAttendance.get().getAttendanceType().equals(AttendanceType.LEAVE_WORK)) throw new CAlreadyLeaveWorkException();
//        // 퇴근 후에는 다시 출근으로 변경 못한다
//        if (attendanceType.equals(AttendanceType.ATTENDANCE)) throw new CAlreadyAtWorkException();
//        // 같은 근태상태로 변경 시 예외처리
//        if (attendanceType.equals(findAttendance.get().getAttendanceType())) throw new CNoSameDataException();
//        // 중복 조퇴 예외처리
//        if (findAttendance.get().getAttendanceType().equals(AttendanceType.EARLY_LEAVE_WORK)) throw new CAlreadyEarlyLeaveWorkException();
//
//        Attendance attendance = findAttendance.get();
//        attendance.putAttendanceType(attendanceType);
//        attendanceRepository.save(attendance);
//
//    }
//
//    // 관리자 - 날짜별 조회
//    public ListResult<AttendanceItem> getDateCriteria(LocalDate dateCriteriaStart, LocalDate dateCriteriaEnd) {
//        LocalDate dateStart = LocalDate.of(
//                dateCriteriaStart.getYear(),
//                dateCriteriaStart.getMonthValue(),
//                dateCriteriaStart.getDayOfMonth()
//
//        );
//
//        LocalDate dateEnd = LocalDate.of(
//                dateCriteriaEnd.getYear(),
//                dateCriteriaEnd.getMonthValue(),
//                dateCriteriaEnd.getDayOfMonth()
//        );
//
//        List<Attendance> attendances =
//                attendanceRepository.findAllByDateBaseGreaterThanEqualAndDateBaseLessThanEqualOrderByIdDesc
//                        (dateStart, dateEnd);
//        List<AttendanceItem> result = new LinkedList<>();
//        attendances.forEach(attendance -> {
//            AttendanceItem attendanceUserItem = new AttendanceItem.AttendanceItemBuilder(attendance).build();
//            result.add(attendanceUserItem);
//        });
//        return ListConvertService.settingResult(result);
//    }
//
//    // 관리자 - 이름별 출퇴근 조회
//    public ListResult<AttendanceItem> getNameAttendances(String name) {
//        List<Attendance> attendances = attendanceRepository.findAllByMember_Name(name);
//
//        if (attendances.isEmpty()) throw new CMissingDataException();
//
//        List<AttendanceItem> result = new LinkedList<>();
//        attendances.forEach(attendance -> {
//            AttendanceItem attendanceItem = new AttendanceItem.AttendanceItemBuilder(attendance).build();
//            result.add(attendanceItem);
//        });
//        return ListConvertService.settingResult(result);
//    }
//
//    // 년 월을 주고 이달의 근무일수 출력
//    public long getMonthWork(Member member, int year, int month) {
//        LocalDate dateStart = LocalDate.of(year, month, 1);
//
//        Calendar cal = Calendar.getInstance();
//        cal.set(year, month, 0);
//        int maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
//        LocalDate dateEnd = LocalDate.of(year, month, maxDay);
//
//        return attendanceRepository.countByMember_IdAndDateBaseGreaterThanEqualAndDateBaseLessThanEqual
//                (member.getId(), dateStart, dateEnd);
//    }
//
//    // 년 월을 주지 않고 이 달의 근무일수 출력
//    public long getMonthWorkCopy(Member member) {
//        LocalDate dateStart = LocalDate.of(LocalDate.now().getYear(), LocalDate.now().getMonthValue(), 1);
//
//        Calendar cal = Calendar.getInstance();
//
//        int maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
//        LocalDate dateEnd = LocalDate.of(LocalDate.now().getYear(), LocalDate.now().getMonthValue(), maxDay);
//
//        return attendanceRepository.countByMember_IdAndDateBaseGreaterThanEqualAndDateBaseLessThanEqual
//                (member.getId(), dateStart, dateEnd);
//    }
//
//    // 전체 출퇴근 리스트 조회 (관리자용)
//    public ListResult<AttendanceItem> getListAttendance() {
//        List<Attendance> attendances = attendanceRepository.findAll();
//        List<AttendanceItem> result = new LinkedList<>();
//        attendances.forEach(attendance -> {
//            AttendanceItem attendanceItem = new AttendanceItem.AttendanceItemBuilder(attendance).build();
//            result.add(attendanceItem);
//        });
//        return ListConvertService.settingResult(result);
//    }
//
//    // 오늘의 출퇴근 시간 확인 (직원용)
//    public AttendanceUserItem getTodayAttendance(long memberId) {
//        LocalDate dateStart = LocalDate.now();
//        LocalDate dateEnd = LocalDate.now();
//        Attendance attendances = attendanceRepository.findAllByDateBaseGreaterThanEqualAndDateBaseLessThanEqualAndMember_Id(dateStart, dateEnd, memberId);
//
//        if (null == attendances) throw new CNoAttendanceRecordException();
//
//        return new AttendanceUserItem.AttendanceUserItemBuilder(attendances).build();
//    }
//}
