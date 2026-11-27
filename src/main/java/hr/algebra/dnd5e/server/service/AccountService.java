package hr.algebra.dnd5e.server.service;

import hr.algebra.dnd5e.server.dto.AccountResponse;
import hr.algebra.dnd5e.server.model.Account;
import hr.algebra.dnd5e.server.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountResponse getById(Integer Id){
        Account account = accountRepository.findById(Id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new AccountResponse(account.getId(), account.getEmail(), account.getUsername());
    }
}
