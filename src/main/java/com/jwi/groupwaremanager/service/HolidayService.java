package com.jwi.groupwaremanager.service;

import com.jwi.groupwaremanager.entity.HolidayCount;
import com.jwi.groupwaremanager.entity.HolidayHistory;
import com.jwi.groupwaremanager.entity.HolidayUpload;
import com.jwi.groupwaremanager.entity.Member;
import com.jwi.groupwaremanager.enums.holiday.ApprovalState;
import com.jwi.groupwaremanager.exception.*;
import com.jwi.groupwaremanager.model.common.ListResult;
import com.jwi.groupwaremanager.model.holiday.HolidaySimpleList;
import com.jwi.groupwaremanager.model.holiday.HolidayUploadItem;
import com.jwi.groupwaremanager.model.holiday.HolidayUserRequest;
import com.jwi.groupwaremanager.repository.HolidayCountRepository;
import com.jwi.groupwaremanager.repository.HolidayHistoryRepository;
import com.jwi.groupwaremanager.repository.HolidayUploadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HolidayService {
    private final HolidayCountRepository holidayCountRepository;
    private final HolidayHistoryRepository holidayHistoryRepository;
    private final HolidayUploadRepository holidayUploadRepository;


    // ------관리자가 직원 등록 후 휴가 초기값 등록 해줄 때
    public void setCount(long memberId, LocalDate dateIn) {
        HolidayCount holidayCount = new HolidayCount.HolidayCountBuilder(memberId, dateIn).build();
        holidayCountRepository.save(holidayCount);
    }

    /**
     *
     * @return
     */
    public ListResult<HolidaySimpleList> getUploadSimpleList() {
        List<HolidayUpload> holidayUploads = holidayUploadRepository.findAll();
        List<HolidaySimpleList> result = new LinkedList<>();

        holidayUploads.forEach(holidayUpload -> {
            HolidaySimpleList holidaySimpleList = new HolidaySimpleList.HolidaySimpleListBuilder(holidayUpload).build();
            result.add(holidaySimpleList);
        });
        return ListConvertService.settingResult(result);
    }

    // 직원 자신이 올린 휴가리스트를 보고 싶을 때
    public HolidayUploadItem getUserUpload(long memberId) {
        HolidayUpload holidayUpload = holidayUploadRepository.findById(memberId).orElseThrow(CMissingDataException::new);

        return new HolidayUploadItem.HolidayUploadItemBuilder(holidayUpload).build();
    }

    // 관리자가 전직원 휴가 신청 리스트를 볼 때
    public HolidayUploadItem getUserUploads(long memberId) {
        HolidayUpload holidayUpload = holidayUploadRepository.findById(memberId).orElseThrow(CMissingDataException::new);
        return new HolidayUploadItem.HolidayUploadItemBuilder(holidayUpload).build();
    }

    // 관리자가 날짜별로 휴가 신청 리스트를 볼 때
    public ListResult<HolidayUploadItem> getDateUserUpload(LocalDate dateStart, LocalDate dateEnd) {
        LocalDateTime dateStartTime = LocalDateTime.of(
                dateStart.getYear(),
                dateStart.getMonthValue(),
                dateStart.getDayOfMonth(),
                0, 0, 0
        );

        LocalDateTime dateEndTime = LocalDateTime.of(
                dateEnd.getYear(),
                dateEnd.getMonthValue(),
                dateEnd.getDayOfMonth(),
                23, 59, 59
        );
        List<HolidayUpload> holidayUploads = holidayUploadRepository.findAllByStartHolidayGreaterThanEqualAndStartHolidayLessThanEqualOrderByIdDesc
                (dateStartTime, dateEndTime);
        List<HolidayUploadItem> result = new LinkedList<>();
        holidayUploads.forEach(holidayUpload -> {
            HolidayUploadItem holidayUploadItem = new HolidayUploadItem.HolidayUploadItemBuilder(holidayUpload).build();
            result.add(holidayUploadItem);
        });
        return ListConvertService.settingResult(result);
    }


    // 연차 생성 및 차감
    public void putHolidayCount(Member member, boolean isGive, float increaseOrDecreaseValue) {
        HolidayCount holidayCount = holidayCountRepository.findById(member.getId()).orElseThrow(CValidNotAccountException::new);

        if (isGive) holidayCount.plusCountUse(increaseOrDecreaseValue);
        else holidayCount.plusCountTotal(increaseOrDecreaseValue);
        holidayCountRepository.save(holidayCount);

        HolidayHistory holidayHistory = new HolidayHistory.HolidayHistoryBuilder(member, isGive, increaseOrDecreaseValue).build();
        holidayHistoryRepository.save(holidayHistory);
    }
    // 관리자 반려결재
    public void putCompanion(long uploadId, Member member) {
        Optional<HolidayUpload> findHolidayUpload = holidayUploadRepository.findByIdAndMember_Id(uploadId, member.getId());

        if (findHolidayUpload.get().getApprovalState().equals(ApprovalState.RETURN_APPROVAL)) throw new CAlreadyReturnApprovalException();

        HolidayUpload holidayUpload = findHolidayUpload.get();
        holidayUpload.putCompanion();
        holidayUploadRepository.save(holidayUpload);
    }

    // ------사용자가 휴가 결재 신청할 때
    // 보유 일 수 보다 신청일 수가 더 많으면 예외처리
    public void setHolidayUser(Member member, HolidayUserRequest request) {
        HolidayCount holidayCount = holidayCountRepository.findById(member.getId()).orElseThrow(CMissingDataException::new);

        if (holidayCount.getHaveHoliday() < request.getUseHoliday()) throw new CCheckHolidayException();

        HolidayUpload holidayUpload = new HolidayUpload.HolidayUploadBuilder(member, request).build();
        holidayUploadRepository.save(holidayUpload);
    }

    // 사용자가 년도별로 연차 조회할 때
    public ListResult<HolidayUploadItem> getYearUploads(long memberId, int selectYear) {
        LocalDateTime dateStart = LocalDateTime.of(selectYear, 1, 1, 0, 0, 0);
        LocalDateTime dateEnd = LocalDateTime.of(selectYear, 12, 31, 23, 59, 59);
        List<HolidayUpload> holidayUploads = holidayUploadRepository.findAllByDateCreateGreaterThanEqualAndDateCreateLessThanEqualAndMember_Id
                (dateStart, dateEnd, memberId);
        List<HolidayUploadItem> result = new LinkedList<>();
        holidayUploads.forEach(holidayUpload -> {
            HolidayUploadItem holidayUploadItem = new HolidayUploadItem.HolidayUploadItemBuilder(holidayUpload).build();
            result.add(holidayUploadItem);
        });
        return ListConvertService.settingResult(result);
    }

    // 관리자가 휴가를 승인 처리할 때
    public void putUserHolidayCompleted(Member member, HolidayUpload holidayUpload) {
        HolidayCount holidayCount = holidayCountRepository.findById(member.getId()).orElseThrow(CMissingDataException::new);
        HolidayUpload holidayUploadId = holidayUploadRepository.findById(holidayUpload.getId()).orElseThrow(CDoNotPasswordException::new);

        // 승인 완료가 되면 해당 일수만큼 차감되게

        holidayCount.plusCountUse(holidayUpload.getUseHoliday());
        holidayUpload.putApprovalState();
        holidayUploadRepository.save(holidayUploadId);
        holidayCountRepository.save(holidayCount);


        HolidayHistory holidayHistory = new HolidayHistory.HolidayHistoryUploadBuilder(member, holidayUpload).build();
        holidayHistoryRepository.save(holidayHistory);
    }

    // 해당 엔티티 시퀀스를 반환해주는 메소드
    public HolidayUpload getUploadId(long uploadId) {
        return holidayUploadRepository.findById(uploadId).orElseThrow(CMissingDataException::new);
    }

    public void putHolidayState(Member member, boolean isEnable, HolidayUpload holidayUpload) {
        Optional<HolidayUpload> findHolidayUpload = holidayUploadRepository.findByIdAndMember_Id(holidayUpload.getId(), member.getId());
        //HolidayUpload findUpload = holidayUploadRepository.findById(uploadId).orElseThrow(CMissingDataException::new);
        HolidayCount holidayCount = holidayCountRepository.findById(member.getId()).orElseThrow(CMissingDataException::new);
        HolidayUpload holidayUploadId = holidayUploadRepository.findById(holidayUpload.getId()).orElseThrow(CDoNotPasswordException::new);

        if (isEnable) {
            holidayCount.plusCountUse(holidayUpload.getUseHoliday());
            holidayUpload.putApprovalState();
            holidayUploadRepository.save(holidayUploadId);
            holidayCountRepository.save(holidayCount);


            HolidayHistory holidayHistory = new HolidayHistory.HolidayHistoryUploadBuilder(member, holidayUpload).build();
            holidayHistoryRepository.save(holidayHistory);
        } else {
            HolidayUpload holidayUploads = findHolidayUpload.get();
            holidayUploads.putCompanion();
            holidayUploadRepository.save(holidayUploads);
        }
    }

}
