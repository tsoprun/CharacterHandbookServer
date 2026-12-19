package hr.algebra.dnd5e.server.controller;

import hr.algebra.dnd5e.server.dto.account.AccountResponse;
import hr.algebra.dnd5e.server.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    public AccountResponse get(@AuthenticationPrincipal Integer accountId){
        return accountService.getById(accountId);
    }
}
