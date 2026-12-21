import java.time.LocalDate;
import java.time.LocalDateTime;

public class Todo {
    private final String id;
    private String title;
    private boolean completed;
    private final LocalDateTime createdAt;
    private LocalDate dueDate;
    private Priority priority;
    private String description;
    private boolean hidden;

    public Todo(String id, String title, Priority priority,
                LocalDate dueDate, String description) {

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("제목은 비어있을 수 없습니다.");
        }

        if (priority == null) {
            throw new IllegalArgumentException("우선순위는 비어있을 수 없습니다.");
        }

        this.id = id;
        this.title = title.trim();
        this.createdAt = LocalDateTime.now();
        this.completed = false;
        this.hidden = false;
        this.priority = priority;
        this.dueDate = dueDate;
        this.description = description;
    }

    public Todo(String id, String title, boolean completed,
                LocalDateTime createdAt, LocalDate dueDate,
                Priority priority, String description, boolean hidden) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID는 비어있을 수 없습니다.");
        }

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("제목은 비어있을 수 없습니다.");
        }

        if (createdAt == null) {
            throw new IllegalArgumentException("생성일은 비어있을 수 없습니다.");
        }

        if (priority == null) {
            throw new IllegalArgumentException("우선순위는 비어있을 수 없습니다.");
        }

        this.id = id;
        this.title = title.trim();
        this.completed = completed;
        this.createdAt = createdAt;
        this.dueDate = dueDate;
        this.priority = priority;
        this.description = description;
        this.hidden = hidden;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("제목은 비어있을 수 없습니다.");
        }

        this.title = title.trim();
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        if (priority == null)
            throw new IllegalArgumentException("우선순위는 비어있을 수 없습니다.");
        this.priority = priority;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isHidden() {
        return hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
