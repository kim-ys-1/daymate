public record CreateTodoRequest (
    String title,
    Priority priority,
    String dueDate,
    String description
) {
}
