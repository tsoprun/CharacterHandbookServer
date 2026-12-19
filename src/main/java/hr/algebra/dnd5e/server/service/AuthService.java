package hr.algebra.dnd5e.server.service;

import hr.algebra.dnd5e.server.dto.account.AccountResponse;
import hr.algebra.dnd5e.server.dto.auth.LoginRequest;
import hr.algebra.dnd5e.server.dto.auth.RefreshRequest;
import hr.algebra.dnd5e.server.dto.auth.RegisterRequest;
import hr.algebra.dnd5e.server.dto.auth.TokenResponse;
import hr.algebra.dnd5e.server.model.Account;
import hr.algebra.dnd5e.server.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor

public class AuthService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;



    public AccountResponse register (RegisterRequest request){
        if(accountRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }

        Account account = new Account();
        account.setEmail(request.email());
        account.setUsername(request.username());
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        accountRepository.save(account);

        return new AccountResponse(account.getId(), account.getEmail(), account.getUsername());
    }


    public TokenResponse login(LoginRequest request){
        Account account = checkCredentials(request);
        return createTokens(account);
    }

    public TokenResponse refresh(RefreshRequest request){
        Account account = refreshTokenService.use(request.refreshToken());
        return createTokens(account);
    }

    public void logout(RefreshRequest request){
        refreshTokenService.delete(request.refreshToken());
    }

    private TokenResponse createTokens(Account account){
        return new TokenResponse(jwtService.generateToken(account), refreshTokenService.create(account));
    }

    public Account checkCredentials(LoginRequest request) {
        return accountRepository.findByEmail(request.email())
                .filter(account -> passwordEncoder.matches(request.password(), account.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
    }
}
