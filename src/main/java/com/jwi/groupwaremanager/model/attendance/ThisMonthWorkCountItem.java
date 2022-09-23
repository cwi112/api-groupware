package com.jwi.groupwaremanager.model.attendance;

import com.jwi.groupwaremanager.entity.Attendance;
import com.jwi.groupwaremanager.interfaces.CommonModelBuilder;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ThisMonthWorkCountItem {
    private String thisMonthWorkDay;

    private ThisMonthWorkCountItem(ThisMonthWorkCountItemBuilder builder) {
        this.thisMonthWorkDay = builder.thisMonthWorkDay;
    }

    public static class ThisMonthWorkCountItemBuilder implements CommonModelBuilder<ThisMonthWorkCountItem> {

        private final String thisMonthWorkDay;

        public ThisMonthWorkCountItemBuilder(Attendance attendance) {
            this.thisMonthWorkDay = attendance.getAttendanceTime() + "일";
        }

        @Override
        public ThisMonthWorkCountItem build() {
            return new ThisMonthWorkCountItem(this);
        }
    }
}
