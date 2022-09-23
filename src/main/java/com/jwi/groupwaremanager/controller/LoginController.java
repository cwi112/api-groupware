package com.jwi.groupwaremanager.controller;

import com.jwi.groupwaremanager.model.common.SingleResult;
import com.jwi.groupwaremanager.model.login.MemberLoginRequest;
import com.jwi.groupwaremanager.model.login.MemberLoginResponse;
import com.jwi.groupwaremanager.service.LoginService;
import com.jwi.groupwaremanager.service.MemberService;
import com.jwi.groupwaremanager.service.ResponseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@Api(tags = "로그인")
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/login")
public class LoginController {
    private final LoginService loginService;

    @ApiOperation(value = "관리자 로그인")
    @PostMapping("/account-manager")
    public SingleResult<MemberLoginResponse> doLoginManager(@RequestBody @Valid MemberLoginRequest request) {
        return ResponseService.getSingleResult(loginService.doLoginManager(request));
    }

    @ApiOperation(value = "직원 로그인")
    @PostMapping("/account-user")
    public SingleResult<MemberLoginResponse> doLoginUser(@RequestBody @Valid MemberLoginRequest request) {
        return ResponseService.getSingleResult(loginService.doLoginUser(request));
    }
}
