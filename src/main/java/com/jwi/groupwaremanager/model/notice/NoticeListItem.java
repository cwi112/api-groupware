//package com.jwi.groupwaremanager.model.notice;
//
//import com.jwi.groupwaremanager.entity.Notice;
//import com.jwi.groupwaremanager.interfaces.CommonModelBuilder;
//import io.swagger.annotations.ApiModelProperty;
//import lombok.AccessLevel;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//
//@Getter
//@NoArgsConstructor(access = AccessLevel.PROTECTED)
//public class NoticeListItem {
//    @ApiModelProperty(notes = "공지사항 등록번호")
//    private Long id;
//
//    @ApiModelProperty(notes = "제목")
//    private String title;
//
//    @ApiModelProperty(notes = "작성자")
//    private String writer;
//
//    private NoticeListItem(NoticeListItemBuilder builder) {
//        this.id = builder.id;
//        this.title = builder.title;
//        this.writer = builder.writer;
//    }
//
//    public static class NoticeListItemBuilder implements CommonModelBuilder<NoticeListItem> {
//
//        private final Long id;
//        private final String title;
//        private final String writer;
//
//        public NoticeListItemBuilder(Notice notice) {
//            this.id = notice.getId();
//            this.title = notice.getTitle();
//            this.writer = notice.getWriter();
//        }
//
//        @Override
//        public NoticeListItem build() {
//            return new NoticeListItem(this);
//        }
//    }
//}
