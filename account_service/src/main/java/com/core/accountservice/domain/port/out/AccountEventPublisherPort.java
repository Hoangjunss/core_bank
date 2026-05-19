package com.core.accountservice.domain.port.out;

import com.core.accountservice.domain.model.Account;

public interface AccountEventPublisherPort {
    void publishAccountOpened(Account account);
    void publishAccountClosed(Account account);
    void publishAccountFrozen(Account account);
    void publishAccountUnfrozen(Account account);
}
