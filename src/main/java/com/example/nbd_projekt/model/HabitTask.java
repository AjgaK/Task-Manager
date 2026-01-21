package com.example.nbd_projekt.model;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Getter
public class HabitTask extends Task {
    private String habitType;
}
