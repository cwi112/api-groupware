package com.jwi.groupwaremanager.model.notice;

import com.jwi.groupwaremanager.enums.notice.NoticeStatus;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class PutNoticeRequest {
    @NotNull
    @Length(min = 1, max = 20)
    private String title;

    @NotNull
    @Length(min = 1, max = 200)
    private String content;

    @NotNull
    @Length(min = 2, max = 20)
    private String writer;
}
