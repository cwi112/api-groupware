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

    // 관리자 로그인
    public MemberLoginResponse doLoginManager(MemberLoginRequest request) {
        Member member = memberRepository.findByUsernameAndIsAdminTrue(request.getUserName()).orElseThrow(CValidNotAccountException::new);

        if (!member.getPassword().equals(request.getPassword())) throw new CDoNotPasswordException();
        if (!member.getIsEnable()) throw new CResignCompanyException();

        return new MemberLoginResponse.MemberLoginResponseBuilder(member).build();
    }
    // 직원 로그인
    public MemberLoginResponse doLoginUser(MemberLoginRequest request) {
        Member member = memberRepository.findByUsernameAndIsAdminFalse(request.getUserName()).orElseThrow(CValidNotAccountException::new);

        if (!member.getPassword().equals(request.getPassword())) throw new CDoNotPasswordException();
        if (!member.getIsEnable()) throw new CResignCompanyException();

        return new MemberLoginResponse.MemberLoginResponseBuilder(member).build();
    }

    public Member setMemberJoin(MemberJoinRequest request) {
        Member member = new Member.MemberBuilder(request).build();
        return memberRepository.save(member);
    }

    // 부서별(관리자용) 조회
    public ListResult<MemberManagerItem> getMemberDepartment(String department) {
        List<Member> members = memberRepository.findAllByDepartmentAndIsEnableTrueOrderByDateInDesc(department);
        List<MemberManagerItem> result = new LinkedList<>();

        members.forEach(member -> {
            MemberManagerItem memberManagerItem = new MemberManagerItem.MemberManagerItemBuilder(member).build();
            result.add(memberManagerItem);
        });

        return ListConvertService.settingResult(result);
    }

    // 직급별(관리자용) 조회
    public ListResult<MemberManagerItem> getMemberPosition(Position position) {
        List<Member> members = memberRepository.findAllByPositionAndIsEnableTrueOrderByDateInDesc(position);
        List<MemberManagerItem> result = new LinkedList<>();
        members.forEach(member -> {
            MemberManagerItem memberManagerItem = new MemberManagerItem.MemberManagerItemBuilder(member).build();
            result.add(memberManagerItem);
        });

        return ListConvertService.settingResult(result);
    }

    // 관리자가 직원 이름 검색
    public ListResult<MemberManagerItem> getMembersName(String name) {
        List<Member> members = memberRepository.findAllByNameAndIsEnableTrue(name);

        if (members.isEmpty()) throw new CMissingDataException();

        List<MemberManagerItem> result = new LinkedList<>();
        members.forEach(member -> {
            MemberManagerItem memberManagerItem = new MemberManagerItem.MemberManagerItemBuilder(member).build();
            result.add(memberManagerItem);
        });
        return ListConvertService.settingResult(result);
    }

    // 관리자용(단수)
    public MemberManagerItem getMember(long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow(CNoInformationException::new);
        MemberManagerItem result = new MemberManagerItem.MemberManagerItemBuilder(member).build();

        return result;
    }

    // 관리자용(전체)
    public ListResult<MemberManagerItem> getMembers() {
        List<Member> members = memberRepository.findAll();
        List<MemberManagerItem> result = new LinkedList<>();
        members.forEach(member -> {
            MemberManagerItem memberManagerItem = new MemberManagerItem.MemberManagerItemBuilder(member).build();
            result.add(memberManagerItem);
        });

        return ListConvertService.settingResult(result);
    }

    // 직원용
    public MemberUserItem getMyInfo(long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow(CMissingDataException::new);
        MemberUserItem result = new MemberUserItem.MemberUserItemBuilder(member).build();

        return result;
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
    public void putIsAdminManager(long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow(CMissingDataException::new);
        member.putIsAdminManager();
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

}
