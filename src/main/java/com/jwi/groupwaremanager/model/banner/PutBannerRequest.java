package com.jwi.groupwaremanager.model.banner;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;

@Getter
@Setter
public class PutBannerRequest {
    @NotNull
    @Length(min = 1, max = 150)
    private String imageUrl;

    @NotNull
    @Length(min = 1, max = 20)
    private String title;
}
