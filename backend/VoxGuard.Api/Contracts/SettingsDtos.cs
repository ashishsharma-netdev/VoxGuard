namespace VoxGuard.Api.Contracts;
public sealed record SettingsResponse(int AnswerDelaySeconds, int ReminderIntervalMinutes, bool RemindersEnabled);
public sealed record UpdateSettingsRequest(int AnswerDelaySeconds, int ReminderIntervalMinutes, bool RemindersEnabled);
