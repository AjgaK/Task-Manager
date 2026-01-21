package com.example.nbd_projekt.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "tasks")
@Data
@SuperBuilder
@NoArgsConstructor
@Getter
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = StudyTask.class, name = "STUDY"),
        @JsonSubTypes.Type(value = MeetingTask.class, name = "MEETING"),
        @JsonSubTypes.Type(value = HabitTask.class, name = "HABIT"),
        @JsonSubTypes.Type(value = ProjectTask.class, name = "PROJECT"),
        @JsonSubTypes.Type(value = ChoreTask.class, name = "CHORE"),
        @JsonSubTypes.Type(value = OtherTask.class, name = "OTHER")
})
public class Task {
    @Id
    private String id;

    @NotBlank(message = "Title is required")
    private String title;
    @NotNull(message = "Type is required")
    private TaskType type;
    @NotNull(message = "Priority is required")
    private TaskPriority priority;
    @NotNull(message = "Status is required")
    private TaskStatus status;
    private LocalDateTime lastUpdated;
    private List<String> tags;
    private LocalDateTime deadline;
}