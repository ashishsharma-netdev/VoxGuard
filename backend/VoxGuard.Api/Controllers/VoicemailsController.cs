using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using VoxGuard.Api.Contracts;
using VoxGuard.Api.Data;
using VoxGuard.Api.Models;

namespace VoxGuard.Api.Controllers;

[ApiController]
[Route("api/voicemails")]
public sealed class VoicemailsController(VoxGuardDbContext db) : ControllerBase {
    private const string DevUser = "development-user";

    [HttpGet]
    public async Task<ActionResult<IReadOnlyList<VoicemailResponse>>> GetAll(CancellationToken ct) {
        var rows = await db.Voicemails.AsNoTracking().Where(x => x.UserId == DevUser)
            .OrderByDescending(x => x.CreatedAt)
            .Select(x => new VoicemailResponse(x.Id, x.CallerNumber, x.CallerName, x.AudioObjectKey,
                x.DurationSeconds, x.CreatedAt, x.IsRead, x.GreetingType)).ToListAsync(ct);
        return Ok(rows);
    }

    [HttpPost]
    public async Task<ActionResult<VoicemailResponse>> Create(CreateVoicemailRequest request, CancellationToken ct) {
        if (string.IsNullOrWhiteSpace(request.CallerNumber) || string.IsNullOrWhiteSpace(request.AudioObjectKey) ||
            request.DurationSeconds is < 0 or > 7200 || request.GreetingType is not ("TTS" or "PRERECORDED"))
            return ValidationProblem("Invalid voicemail metadata.");
        var row = new VoicemailRecord {
            CallerNumber = request.CallerNumber.Trim(), CallerName = request.CallerName?.Trim(),
            AudioObjectKey = request.AudioObjectKey.Trim(), DurationSeconds = request.DurationSeconds,
            GreetingType = request.GreetingType
        };
        db.Voicemails.Add(row);
        await db.SaveChangesAsync(ct);
        var dto = new VoicemailResponse(row.Id, row.CallerNumber, row.CallerName, row.AudioObjectKey,
            row.DurationSeconds, row.CreatedAt, row.IsRead, row.GreetingType);
        return CreatedAtAction(nameof(GetAll), new { id = row.Id }, dto);
    }

    [HttpPatch("{id:guid}/read")]
    public async Task<IActionResult> SetRead(Guid id, UpdateReadRequest request, CancellationToken ct) {
        var row = await db.Voicemails.FirstOrDefaultAsync(x => x.Id == id && x.UserId == DevUser, ct);
        if (row is null) return NotFound();
        row.IsRead = request.IsRead;
        await db.SaveChangesAsync(ct);
        return NoContent();
    }

    [HttpDelete("{id:guid}")]
    public async Task<IActionResult> Delete(Guid id, CancellationToken ct) {
        var row = await db.Voicemails.FirstOrDefaultAsync(x => x.Id == id && x.UserId == DevUser, ct);
        if (row is null) return NotFound();
        db.Voicemails.Remove(row);
        await db.SaveChangesAsync(ct);
        return NoContent();
    }
}
