package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class NotificationPreferenceFormModel {
    private boolean notify24h = true;
    private boolean notify2h = true;
    private boolean notify1h = true;
    private boolean notifyOverdue = true;
}
