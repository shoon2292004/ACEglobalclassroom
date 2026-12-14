package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class NotificationPreferenceDto {
    private boolean notify24h;
    private boolean notify2h;
    private boolean notify1h;
    private boolean notifyOverdue;
}
