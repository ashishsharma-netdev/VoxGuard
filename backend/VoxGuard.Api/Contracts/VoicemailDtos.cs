namespace VoxGuard.Api.Contracts;

public sealed record CreateVoicemailRequest(
    string CallerNumber,
    string? CallerName,
    string? AudioObjectKey,
    int DurationSeconds,
    string GreetingType,
    Guid? Id = null);

public sealed record VoicemailResponse(
    Guid Id,
    string CallerNumber,
    string? CallerName,
    string AudioObjectKey,
    int DurationSeconds,
    DateTimeOffset CreatedAt,
    bool IsRead,
    string GreetingType);

public sealed record UpdateReadRequest(bool IsRead);
