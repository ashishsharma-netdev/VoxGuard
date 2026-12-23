using Microsoft.EntityFrameworkCore;
using VoxGuard.Api.Models;

namespace VoxGuard.Api.Data;

public sealed class VoxGuardDbContext(DbContextOptions<VoxGuardDbContext> options) : DbContext(options) {
    public DbSet<VoicemailRecord> Voicemails => Set<VoicemailRecord>();
    public DbSet<UserSettings> UserSettings => Set<UserSettings>();

    protected override void OnModelCreating(ModelBuilder modelBuilder) {
        modelBuilder.Entity<VoicemailRecord>(e => {
            e.HasKey(x => x.Id);
            e.Property(x => x.CallerNumber).HasMaxLength(40).IsRequired();
            e.Property(x => x.CallerName).HasMaxLength(160);
            e.Property(x => x.AudioObjectKey).HasMaxLength(500).IsRequired();
            e.Property(x => x.GreetingType).HasMaxLength(30).IsRequired();
        });
        modelBuilder.Entity<UserSettings>(e => {
            e.HasKey(x => x.Id);
            e.Property(x => x.UserId).HasMaxLength(100).IsRequired();
            e.HasIndex(x => x.UserId).IsUnique();
        });
    }
}
