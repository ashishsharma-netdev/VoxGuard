using Microsoft.EntityFrameworkCore;
using VoxGuard.Api.Data;

var builder = WebApplication.CreateBuilder(args);
builder.Services.AddControllers();
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

var connectionString = builder.Configuration.GetConnectionString("VoxGuard")
    ?? throw new InvalidOperationException(
        "Connection string 'VoxGuard' is missing. Configure ConnectionStrings__VoxGuard.");

builder.Services.AddDbContext<VoxGuardDbContext>(options =>
    options.UseSqlServer(connectionString));

var app = builder.Build();
if (app.Environment.IsDevelopment()) {
    app.UseSwagger();
    app.UseSwaggerUI();
    using var scope = app.Services.CreateScope();
    var db = scope.ServiceProvider.GetRequiredService<VoxGuardDbContext>();
    await db.Database.EnsureCreatedAsync();
} else {
    app.UseHttpsRedirection();
}
app.MapControllers();
app.MapGet("/health", () => Results.Ok(new { status = "ok", service = "VoxGuard API" }));
app.Run();
