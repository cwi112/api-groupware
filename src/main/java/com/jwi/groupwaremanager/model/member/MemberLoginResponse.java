package com.jwi.groupwaremanager.model.member;

import com.jwi.groupwaremanager.entity.Member;
import com.jwi.groupwaremanager.interfaces.CommonModelBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberLoginResponse {
    @ApiModelProperty(notes = "사원 등록번호")
    private Long memberId;

    @ApiModelProperty(notes = "아이디")
    private String userName;

    @ApiModelProperty(notes = "생년월일")
    private LocalDate birth;

    @ApiModelProperty(notes = "입사일")
    private LocalDate dateIn;

    private MemberLoginResponse(MemberLoginResponseBuilder builder) {
        this.memberId = builder.memberId;
        this.userName = builder.userName;
        this.birth = builder.birth;
        this.dateIn = builder.dateIn;
    }

    public static class MemberLoginResponseBuilder implements CommonModelBuilder<MemberLoginResponse> {

        private final Long memberId;
        private final String userName;
        private final LocalDate birth;
        private final LocalDate dateIn;

        public MemberLoginResponseBuilder(Member member) {
            this.memberId = member.getId();
            this.userName = member.getUsername();
            this.birth = member.getBirth();
            this.dateIn = member.getDateIn();
        }

        @Override
        public MemberLoginResponse build() {
            return new MemberLoginResponse(this);
        }
    }

}
