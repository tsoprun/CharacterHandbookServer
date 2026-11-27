package hr.algebra.dnd5e.server.service;


import hr.algebra.dnd5e.server.model.Account;
import hr.algebra.dnd5e.server.model.RefreshToken;
import hr.algebra.dnd5e.server.repository.AccountRepository;
import hr.algebra.dnd5e.server.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final SecureRandom random = new SecureRandom();

    public String create(Account account) {
        byte[] bytes = new byte[64];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setAccount(account);
        refreshToken.setTokenHash(hash(token));
        refreshToken.setExpiresAt(LocalDateTime.now(ZoneOffset.UTC).plusDays(30));
        refreshTokenRepository.save(refreshToken);

        return token;
    }

    @Transactional
    public Account use(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(hash(token))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        refreshTokenRepository.delete(refreshToken);

        if (refreshToken.getExpiresAt().isBefore(LocalDateTime.now(ZoneOffset.UTC))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return refreshToken.getAccount();
    }

    @Transactional
    public void delete(String token){
        refreshTokenRepository.findByTokenHash(hash(token))
                .ifPresent(refreshTokenRepository::delete);
    }

    private String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}