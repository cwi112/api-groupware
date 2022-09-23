package com.jwi.groupwaremanager.service;

import com.jwi.groupwaremanager.entity.Member;
import com.jwi.groupwaremanager.exception.CDoNotPasswordException;
import com.jwi.groupwaremanager.exception.CResignCompanyException;
import com.jwi.groupwaremanager.exception.CValidNotAccountException;
import com.jwi.groupwaremanager.model.login.MemberLoginRequest;
import com.jwi.groupwaremanager.model.login.MemberLoginResponse;
import com.jwi.groupwaremanager.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginService {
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
}
