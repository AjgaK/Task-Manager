package com.example.nbd_projekt.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ChoreTask extends Task {
    private String choreType;
    private String estimatedEffort;
    private Integer frequency;
}
