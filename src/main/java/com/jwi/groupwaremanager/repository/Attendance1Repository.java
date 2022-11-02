//package com.jwi.groupwaremanager.repository;
//
//import com.jwi.groupwaremanager.entity.Attendance;
//import com.jwi.groupwaremanager.entity.Member;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.util.List;
//import java.util.Optional;
//
//
//public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
//    Optional<Attendance> findByDateBaseAndMember_Id(LocalDate dateCriteria, long memberId);
//
//    List<Attendance> findAllByDateBaseGreaterThanEqualAndDateBaseLessThanEqualOrderByIdDesc(LocalDate dateCriteriaStart, LocalDate dateCriteriaEnd);
//
//    List<Attendance> findAllByMember_Name(String name);
//
//    Optional<Attendance> findByDateBaseAndMember_Id(LocalDate dateCriteria, Long member_id);
//
//    long countByMember_IdAndDateBaseGreaterThanEqualAndDateBaseLessThanEqual(Long member_id, LocalDate dateCriteria, LocalDate dateCriteria2);
//
//    Attendance findAllByDateBaseGreaterThanEqualAndDateBaseLessThanEqualAndMember_Id(LocalDate dateStartCriteria, LocalDate dateEndCriteria, Long member_id);
//}
