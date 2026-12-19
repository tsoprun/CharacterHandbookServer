package hr.algebra.dnd5e.server.dto.auth;

public record TokenResponse(String accessToken, String refreshToken) {
}
