package com.jwi.groupwaremanager.model.banner;

import com.jwi.groupwaremanager.entity.Banner;
import com.jwi.groupwaremanager.interfaces.CommonModelBuilder;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BannerDetailItem {
    private Long id;
    private String title;
    private LocalDate postStart;
    private LocalDate postEnd;
    private LocalDateTime dateCreate;

    private BannerDetailItem(BannerDetailItemBuilder builder) {
        this.id = builder.id;
        this.title = builder.title;
        this.postStart = builder.postStart;
        this.postEnd = builder.postEnd;
        this.dateCreate = builder.dateCreate;
    }

    public static class BannerDetailItemBuilder implements CommonModelBuilder<BannerDetailItem> {

        private final Long id;
        private final String title;
        private final LocalDate postStart;
        private final LocalDate postEnd;
        private final LocalDateTime dateCreate;

        public BannerDetailItemBuilder(Banner banner) {
            this.id = banner.getId();
            this.title = banner.getTitle();
            this.postStart = banner.getPostStart();
            this.postEnd = banner.getPostEnd();
            this.dateCreate = banner.getDateCreate();
        }

        @Override
        public BannerDetailItem build() {
            return new BannerDetailItem(this);
        }
    }
}
