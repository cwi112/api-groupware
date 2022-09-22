package com.jwi.groupwaremanager.model.notice;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Getter
@Setter
public class PutNoticeDateRequest {
    @NotNull
    private LocalDate noticeStart;

    @NotNull
    private LocalDate noticeEnd;
}
