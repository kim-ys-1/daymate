public record UpdateTodoRequest(
        String title,
        Priority priority,
        String dueDate,
        String description
) {
}