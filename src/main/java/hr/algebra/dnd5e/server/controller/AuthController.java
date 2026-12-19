package hr.algebra.dnd5e.server.controller;


import hr.algebra.dnd5e.server.dto.account.AccountResponse;
import hr.algebra.dnd5e.server.dto.auth.LoginRequest;
import hr.algebra.dnd5e.server.dto.auth.RefreshRequest;
import hr.algebra.dnd5e.server.dto.auth.RegisterRequest;
import hr.algebra.dnd5e.server.dto.auth.TokenResponse;
import hr.algebra.dnd5e.server.model.Account;
import hr.algebra.dnd5e.server.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor

public class AuthController {

    private final AuthService authService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse register (@Valid @RequestBody RegisterRequest request){
        return authService.register(request);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request){
        return authService.login(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request){
        authService.logout(request);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request){
        return authService.refresh(request);
    }


    @PostMapping ("web/login")
    public AccountResponse webLogin(@Valid @RequestBody LoginRequest loginRequest,
                                    HttpServletRequest request, HttpServletResponse response){
        Account account = authService.checkCredentials(loginRequest);

        HttpSession oldSession = request.getSession(false);
        if(oldSession != null){
            oldSession.invalidate();
        }

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                account.getId(), null, List.of(new SimpleGrantedAuthority("ROLE_" + account.getRole())));

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        return new AccountResponse(account.getId(), account.getEmail(), account.getUsername());
    }

    @GetMapping ("/csrf")
    public CsrfToken csrf(CsrfToken token){
        return token;
    }

}
