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
    private const string MetadataOnlyAudioObjectKey = "metadata-only";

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
        if (string.IsNullOrWhiteSpace(request.CallerNumber) || request.CallerNumber.Length > 40 ||
            request.CallerName?.Length > 160 || request.AudioObjectKey?.Length > 500 ||
            request.DurationSeconds is < 0 or > 7200 ||
            request.GreetingType is not ("TTS" or "PRERECORDED"))
            return ValidationProblem("Invalid voicemail metadata.");

        // A stable client-supplied ID makes retrying the same metadata sync idempotent.
        if (request.Id is Guid clientId) {
            var existing = await db.Voicemails.AsNoTracking()
                .FirstOrDefaultAsync(x => x.Id == clientId && x.UserId == DevUser, ct);
            if (existing is not null) return Ok(ToResponse(existing));
        }

        var row = new VoicemailRecord {
            Id = request.Id ?? Guid.NewGuid(),
            CallerNumber = request.CallerNumber.Trim(),
            CallerName = request.CallerName?.Trim(),
            // Android-local files are not uploaded by metadata sync. This marker is not a
            // downloadable audio key and must never be treated as one by a media endpoint.
            AudioObjectKey = string.IsNullOrWhiteSpace(request.AudioObjectKey)
                ? MetadataOnlyAudioObjectKey
                : request.AudioObjectKey.Trim(),
            DurationSeconds = request.DurationSeconds,
            GreetingType = request.GreetingType
        };
        db.Voicemails.Add(row);
        await db.SaveChangesAsync(ct);
        var dto = ToResponse(row);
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

    private static VoicemailResponse ToResponse(VoicemailRecord row) =>
        new(row.Id, row.CallerNumber, row.CallerName, row.AudioObjectKey,
            row.DurationSeconds, row.CreatedAt, row.IsRead, row.GreetingType);
}
