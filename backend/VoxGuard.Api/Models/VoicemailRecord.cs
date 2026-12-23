namespace VoxGuard.Api.Models;
public sealed class VoicemailRecord {
    public Guid Id { get; set; } = Guid.NewGuid();
    public string UserId { get; set; } = "development-user";
    public string CallerNumber { get; set; } = "";
    public string? CallerName { get; set; }
    public string AudioObjectKey { get; set; } = "";
    public int DurationSeconds { get; set; }
    public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.UtcNow;
    public bool IsRead { get; set; }
    public string GreetingType { get; set; } = "TTS";
}
