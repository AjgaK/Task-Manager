package com.example.nbd_projekt.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MeetingTask extends Task {
    private String location;
    private String agenda;
    private String meetingType;
}
