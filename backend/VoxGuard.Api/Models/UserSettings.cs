namespace VoxGuard.Api.Models;

public sealed class UserSettings {
    public int Id { get; set; }
    public string UserId { get; set; } = "development-user";
    public int AnswerDelaySeconds { get; set; } = 15;
    public int ReminderIntervalMinutes { get; set; } = 10;
    public bool RemindersEnabled { get; set; } = true;
    public DateTimeOffset UpdatedAt { get; set; } = DateTimeOffset.UtcNow;
}
