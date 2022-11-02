package com.jwi.groupwaremanager.service;

import com.jwi.groupwaremanager.entity.Member;
import com.jwi.groupwaremanager.enums.member.Position;
import com.jwi.groupwaremanager.exception.*;
import com.jwi.groupwaremanager.model.common.ListResult;
import com.jwi.groupwaremanager.model.member.*;
import com.jwi.groupwaremanager.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberRepository memberRepository;

    /**
     * 사용자가 기입한 username 의 값 중복 갯수 확인
     * 중복된 데이터가 있는 경우, true 반환
     */
    private boolean isCount(String username) {
        long dupCount = memberRepository.countByUsername(username);

        return dupCount >= 1;
    }

    /**
     * 위 반환된 결과값(true)과 body로 받은 username이 같을 경우 Exception 처리
     * 중복이 없는 경우, 빌더를 통하여 DB에 데이터 전달 후 저장
     */
    public Member setMemberJoin(MemberJoinRequest request) {
        if (isCount(request.getUsername())) throw new COverlapUsernameException();

        Member member = new Member.MemberBuilder(request).build();
        return memberRepository.save(member);
    }

    /**
     * 받을 param이 없고, 전체 Member 리스트 출력
     * Member Entity의 형태로 받은 리스트 데이터를 forEach 반복문을 통해 데이터를 LinkedList 형식으로 재가공
     * @return result 객체에 추가 후 반환
     */
    public ListResult<MemberManageItem> getMembers() {
        List<Member> members = memberRepository.findAll();
        List<MemberManageItem> result = new LinkedList<>();

        members.forEach(member -> {
            MemberManageItem memberManageItem = new MemberManageItem.MemberManageItemBuilder(member).build();
            result.add(memberManageItem);

        });

        return ListConvertService.settingResult(result);
    }

    /**
     * @param name 을 받고,
     * 받은 name 중에 재직중인 직원 값만 추출
     * 위 조건에 맞지 않은 경우 Exception 처리
     * 이름은 중복되는 데이터로, List 데이터로 처리한다.
     */
    // 관리자가 직원 이름 검색
    public ListResult<MemberManagerItemDetail> getMembersName(String name) {
        List<Member> members = memberRepository.findAllByNameAndIsEnableTrue(name);

        if (members.isEmpty()) throw new CMissingDataException();

        List<MemberManagerItemDetail> result = new LinkedList<>();
        members.forEach(member -> {
            MemberManagerItemDetail memberManagerItem = new MemberManagerItemDetail.MemberManagerItemBuilder(member).build();
            result.add(memberManagerItem);
        });
        return ListConvertService.settingResult(result);
    }

    /**
     * 직원 상세보기 등에 필요한 메소드이다.
     * member 시퀀스를 Member 형태로 받은 후 데이터가 재가공된 model로 반환
     */
    // 관리자용(단수)
    public MemberManagerItemDetail getMemberDetail(long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow(CNoInformationException::new);
        return new MemberManagerItemDetail.MemberManagerItemBuilder(member).build();
    }



    /**
     * @param department
     * 받은 param 값과 일치하는 부서와 유효한 사원 추출 후 입사일 역순으로 정렬
     * @return 추출한 데이터를 LinkedList 형식으로 나열하여 result 객체에 담아 반환
     */
    //부서별(관리자용) 조회
    public ListResult<MemberManagerItemDetail> getMemberDepartment(String department) {
        List<Member> members = memberRepository.findAllByDepartmentAndIsEnableTrueOrderByDateInDesc(department);
        List<MemberManagerItemDetail> result = new LinkedList<>();

        members.forEach(member -> {
            MemberManagerItemDetail memberManagerItem = new MemberManagerItemDetail.MemberManagerItemBuilder(member).build();
            result.add(memberManagerItem);
        });

        return ListConvertService.settingResult(result);
    }

    /**
     * @enum position(직급) 변동성이 적은 필드.
     * @param position 값을 받아 유효한 사원과 직급이 동일한 데이터만 추출하여 입사일 역순으로 정렬
     * @return 위에 추출된 데이터를 LinkedList 형식으로 나열 후 result 객체 반환
     */
    //직급별(관리자용) 조회
    public ListResult<MemberManagerItemDetail> getMemberPosition(Position position) {
        List<Member> members = memberRepository.findAllByPositionAndIsEnableTrueOrderByDateInDesc(position);
        List<MemberManagerItemDetail> result = new LinkedList<>();
        members.forEach(member -> {
            MemberManagerItemDetail memberManagerItem = new MemberManagerItemDetail.MemberManagerItemBuilder(member).build();
            result.add(memberManagerItem);
        });

        return ListConvertService.settingResult(result);
    }

    /**
     *
     * @param memberId
     * @return
     */
    // 직원용
    public MemberUserItem getMyInfo(long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow(CMissingDataException::new);
        return new MemberUserItem.MemberUserItemBuilder(member).build();
    }

    // 관리자용 > 직원 정보수정
    public void putMember(long memberId, PutMemberRequest request) {
        Member member = memberRepository.findById(memberId).orElseThrow(CMissingDataException::new);
        member.putMember(request);
        memberRepository.save(member);
    }

    // 겸용 > 비밀번호 수정
    public void putPassword(long memberId, PutMemberPasswordRequest request) {
        Member member = memberRepository.findById(memberId).orElseThrow(CMissingDataException::new);
        member.putPassword(request);
        memberRepository.save(member);
    }

    // 관리자용 > 권한(관리자) 수정
    public void putIsAdminManager(long memberId, MemberIsAdminRequest request) {
        Member member = memberRepository.findById(memberId).orElseThrow(CMissingDataException::new);
        member.putIsAdminManager(request);
        memberRepository.save(member);
    }

    // 관리자용 > 권한(직원)수정
    public void putIsAdmin(long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow(CMissingDataException::new);
        member.putIsAdmin();
        memberRepository.save(member);
    }

    // 관리자용 > 퇴사처리
    public void putIsEnable(long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow(CMissingDataException::new);

        if (!member.getIsEnable()) throw new CMissingDataException();

        member.putIsEnable();
        memberRepository.save(member);
    }

    // 직원용 > 나의 정보 수정
    public void putUserInfo(long memberId, PutMemberUserRequest request) {
        Member member = memberRepository.findById(memberId).orElseThrow(CMissingDataException::new);
        member.putUserInfo(request);
        memberRepository.save(member);
    }

    public Member getMemberId(long memberId) {
        return memberRepository.findById(memberId).orElseThrow(CValidNotAccountException::new);
    }

    // 직급 수정 (관리자용)
    public void putMemberPosition (long memberId, PutMemberPositionRequest request) {
        Member member = memberRepository.findById(memberId).orElseThrow(CMissingDataException::new);

        if (!member.getIsEnable()) throw new CResignCompanyException();

        member.putPosition(request);
        memberRepository.save(member);
    }

    /**
     * 직원의 회사 내부정보 수정 메소드
     * @param memberId
     * @param request
     * 유효한 사원이 아닌 경우, 수정의 필요성이 없다고 판단, 퇴사한 직원 Exception 처리
     */
    public void putMemberCompanyInfo(long memberId, PutMemberCompanyInfoRequest request) {
        Member member = memberRepository.findById(memberId).orElseThrow(CMissingDataException::new);

        if (!member.getIsEnable()) throw new CResignCompanyException();

        member.putMemberCompanyInfo(request);
        memberRepository.save(member);
    }
}