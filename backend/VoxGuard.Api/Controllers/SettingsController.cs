using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using VoxGuard.Api.Contracts;
using VoxGuard.Api.Data;
using VoxGuard.Api.Models;

namespace VoxGuard.Api.Controllers;

[ApiController]
[Route("api/settings")]
public sealed class SettingsController(VoxGuardDbContext db) : ControllerBase {
    private const string DevUser = "development-user";

    [HttpGet]
    public async Task<ActionResult<SettingsResponse>> Get(CancellationToken ct) {
        var row = await db.UserSettings.AsNoTracking().FirstOrDefaultAsync(x => x.UserId == DevUser, ct)
            ?? new UserSettings();
        return Ok(ToResponse(row));
    }

    [HttpPut]
    public async Task<ActionResult<SettingsResponse>> Update(UpdateSettingsRequest request, CancellationToken ct) {
        if (request.AnswerDelaySeconds is not (10 or 15 or 20 or 30) ||
            request.ReminderIntervalMinutes is < 5 or > 120)
            return ValidationProblem("Invalid answer delay or reminder interval.");
        var row = await db.UserSettings.FirstOrDefaultAsync(x => x.UserId == DevUser, ct);
        if (row is null) { row = new UserSettings { UserId = DevUser }; db.UserSettings.Add(row); }
        row.AnswerDelaySeconds = request.AnswerDelaySeconds;
        row.ReminderIntervalMinutes = request.ReminderIntervalMinutes;
        row.RemindersEnabled = request.RemindersEnabled;
        row.UpdatedAt = DateTimeOffset.UtcNow;
        await db.SaveChangesAsync(ct);
        return Ok(ToResponse(row));
    }

    private static SettingsResponse ToResponse(UserSettings x) =>
        new(x.AnswerDelaySeconds, x.ReminderIntervalMinutes, x.RemindersEnabled);
}
