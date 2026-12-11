package io.github.silvelle.filebox.account;

import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryAccountRepository implements AccountRepository {

    private final ConcurrentHashMap<String, Account> accountsByEmail = new ConcurrentHashMap<>();
    @Override
    public boolean addEmailAbsent(Account account) {
        return accountsByEmail.putIfAbsent(account.email(), account) == null;
    }
}
