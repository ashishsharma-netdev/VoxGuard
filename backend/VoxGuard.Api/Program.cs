using Microsoft.EntityFrameworkCore;
using VoxGuard.Api.Data;

var builder = WebApplication.CreateBuilder(args);
builder.Services.AddControllers();
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();
builder.Services.AddDbContext<VoxGuardDbContext>(options =>
    options.UseSqlServer(builder.Configuration.GetConnectionString("VoxGuard")
        ?? "Server=localhost,1433;Database=VoxGuard;User Id=sa;Password=ChangeThis_StrongPassword_123!;TrustServerCertificate=True;"));

var app = builder.Build();
if (app.Environment.IsDevelopment()) {
    app.UseSwagger();
    app.UseSwaggerUI();
    using var scope = app.Services.CreateScope();
    var db = scope.ServiceProvider.GetRequiredService<VoxGuardDbContext>();
    await db.Database.EnsureCreatedAsync();
}
app.UseHttpsRedirection();
app.MapControllers();
app.MapGet("/health", () => Results.Ok(new { status = "ok", service = "VoxGuard API" }));
app.Run();
