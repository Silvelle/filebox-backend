package io.github.silvelle.filebox.auth.service;

import io.github.silvelle.filebox.account.Account;
import io.github.silvelle.filebox.account.AccountRepository;
import io.github.silvelle.filebox.auth.web.AccountResponse;
import io.github.silvelle.filebox.auth.web.RegisterRequest;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AccountResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);

        Account account = new Account(
                UUID.randomUUID().toString(),
                request.displayName(),
                email,
                passwordEncoder.encode(request.password())
        );

        if (!accountRepository.addEmailAbsent(account)) {
            throw new DuplicateEmailException();
        }

        return new AccountResponse(
                account.id(),
                account.email(),
                account.displayName()
        );
    }
}
