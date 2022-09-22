package com.jwi.groupwaremanager.model.banner;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Getter
@Setter
public class PutBannerDateRequest {
    @NotNull
    private LocalDate postStart;

    @NotNull
    private LocalDate postEnd;
}
