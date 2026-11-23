package com.example.workspace.finance.service;

import com.example.workspace.auth.model.Role;
import com.example.workspace.auth.model.User;
import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.finance.exception.AccountAlreadyExistsException;
import com.example.workspace.finance.mapper.AccountMapper;
import com.example.workspace.finance.model.Account;
import com.example.workspace.finance.model.dto.AccountDetailsDto;
import com.example.workspace.finance.model.dto.AccountRequestDto;
import com.example.workspace.finance.model.dto.AccountResponseDto;
import com.example.workspace.finance.repository.AccountRepository;
import com.example.workspace.finance.repository.OperationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AccountService")
class AccountServiceTest {

    @Mock AccountRepository accountRepository;
    @Mock OperationRepository operationRepository;
    @Mock AccountMapper accountMapper;

    @InjectMocks AccountService accountService;

    private final User owner = new User(1L, "alice", "hash", Role.USER);
    private final AccountRequestDto request =
            new AccountRequestDto("Cash", new BigDecimal("100.00"), null);

    private Account account(Long id, String name, String money) {
        Account a = new Account();
        a.setId(id);
        a.setName(name);
        a.setMoney(new BigDecimal(money));
        a.setOwner(owner);
        return a;
    }

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("throws when name already exists for the owner")
        void throwsWhenNameExists() {
            when(accountRepository.existsByOwnerIdAndNameIgnoreCase(1L, "Cash"))
                    .thenReturn(true);

            assertThatThrownBy(() -> accountService.create(request, owner))
                    .isInstanceOf(AccountAlreadyExistsException.class);

            verify(accountRepository, never()).save(any());
        }

        @Test
        @DisplayName("trims name, sets owner and saves")
        void trimsAndSaves() {
            AccountRequestDto dto =
                    new AccountRequestDto("  Cash  ", new BigDecimal("100.00"), null);
            Account mapped = account(null, "Cash", "100.00");

            when(accountRepository.existsByOwnerIdAndNameIgnoreCase(1L, "Cash"))
                    .thenReturn(false);
            when(accountMapper.toEntity(dto)).thenReturn(mapped);
            when(accountRepository.save(mapped)).thenAnswer(_ -> {
                mapped.setId(10L);
                return mapped;
            });
            when(accountMapper.toDto(mapped))
                    .thenReturn(new AccountResponseDto(10L, "Cash", new BigDecimal("100.00"), true));

            AccountResponseDto result = accountService.create(dto, owner);

            assertThat(result.id()).isEqualTo(10L);
            ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
            verify(accountRepository).save(captor.capture());
            assertThat(captor.getValue().getName()).isEqualTo("Cash");
            assertThat(captor.getValue().getOwner()).isSameAs(owner);
        }

        @Test
        @DisplayName("applies includeInTotalBalance when provided")
        void appliesIncludeFlag() {
            AccountRequestDto dto =
                    new AccountRequestDto("Cash", new BigDecimal("10.00"), false);
            Account mapped = account(null, "Cash", "10.00");

            when(accountRepository.existsByOwnerIdAndNameIgnoreCase(1L, "Cash"))
                    .thenReturn(false);
            when(accountMapper.toEntity(dto)).thenReturn(mapped);
            when(accountRepository.save(mapped)).thenReturn(mapped);
            when(accountMapper.toDto(mapped)).thenReturn(
                    new AccountResponseDto(1L, "Cash", new BigDecimal("10.00"), false));

            accountService.create(dto, owner);

            assertThat(mapped.isIncludeInTotalBalance()).isFalse();
        }

    }

    @Nested
    @DisplayName("get")
    class Get {

        @Test
        @DisplayName("returns details with operations count")
        void returnsDetails() {
            Account acc = account(5L, "Cash", "50.00");
            when(accountRepository.findByIdAndOwnerIdForUpdate(5L, 1L))
                    .thenReturn(Optional.of(acc));
            when(operationRepository.countByAccountId(5L)).thenReturn(3L);
            when(accountMapper.toDetailsDto(acc, 3L))
                    .thenReturn(new AccountDetailsDto(5L, "Cash", new BigDecimal("50.00"), 3L, true));

            AccountDetailsDto result = accountService.get(5L, 1L);

            assertThat(result.operationsCount()).isEqualTo(3L);
        }

        @Test
        @DisplayName("throws NotFound when account is missing or foreign")
        void throwsWhenNotFound() {
            when(accountRepository.findByIdAndOwnerIdForUpdate(99L, 1L))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> accountService.get(99L, 1L))
                    .isInstanceOf(NotFoundException.class);
        }

    }

    @Nested
    @DisplayName("getByOwnerId")
    class GetByOwnerId {

        @Test
        @DisplayName("maps every account to dto")
        void mapsAll() {
            Account a1 = account(1L, "Cash", "10.00");
            Account a2 = account(2L, "Bank", "20.00");
            when(accountRepository.findAllByOwnerId(eq(1L), any()))
                    .thenReturn(List.of(a1, a2));
            when(accountMapper.toDto(a1)).thenReturn(
                    new AccountResponseDto(1L, "Cash", new BigDecimal("10.00"), true));
            when(accountMapper.toDto(a2)).thenReturn(
                    new AccountResponseDto(2L, "Bank", new BigDecimal("20.00"), true));

            List<AccountResponseDto> result = accountService.getByOwnerId(1L);

            assertThat(result).hasSize(2);
            assertThat(result).extracting(AccountResponseDto::name)
                    .containsExactly("Cash", "Bank");
        }

    }

    @Nested
    @DisplayName("getTotalBalance")
    class GetTotalBalance {

        @Test
        @DisplayName("delegates to repository sum")
        void delegatesToRepo() {
            when(accountRepository.sumMoneyByOwnerId(1L))
                    .thenReturn(new BigDecimal("123.45"));

            assertThat(accountService.getTotalBalance(1L))
                    .isEqualByComparingTo("123.45");
        }

    }

    @Nested
    @DisplayName("edit")
    class Edit {

        @Test
        @DisplayName("changes name when case-insensitively different and free")
        void renamesWhenFree() {
            Account acc = account(1L, "Old", "10.00");
            AccountRequestDto dto = new AccountRequestDto("New", new BigDecimal("99.00"), null);

            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 1L))
                    .thenReturn(Optional.of(acc));
            when(accountRepository.existsByOwnerIdAndNameIgnoreCase(1L, "New"))
                    .thenReturn(false);
            when(accountMapper.toDto(acc)).thenReturn(
                    new AccountResponseDto(1L, "New", new BigDecimal("99.00"), true));

            accountService.edit(1L, dto, 1L);

            assertThat(acc.getName()).isEqualTo("New");
            assertThat(acc.getMoney()).isEqualByComparingTo("99.00");
        }

        @Test
        @DisplayName("throws when renaming to an existing name")
        void throwsOnNameConflict() {
            Account acc = account(1L, "Old", "10.00");
            AccountRequestDto dto =
                    new AccountRequestDto("Taken", new BigDecimal("10.00"), null);

            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 1L))
                    .thenReturn(Optional.of(acc));
            when(accountRepository.existsByOwnerIdAndNameIgnoreCase(1L, "Taken"))
                    .thenReturn(true);

            assertThatThrownBy(() -> accountService.edit(1L, dto, 1L))
                    .isInstanceOf(AccountAlreadyExistsException.class);
        }

        @Test
        @DisplayName("skips existence check when name unchanged (case-insensitive)")
        void skipsCheckWhenSameName() {
            Account acc = account(1L, "Cash", "10.00");
            AccountRequestDto dto = new AccountRequestDto("cash", new BigDecimal("10.00"), null);

            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 1L))
                    .thenReturn(Optional.of(acc));
            when(accountMapper.toDto(acc)).thenReturn(
                    new AccountResponseDto(1L, "Cash", new BigDecimal("10.00"), true));

            accountService.edit(1L, dto, 1L);

            verify(accountRepository, never()).existsByOwnerIdAndNameIgnoreCase(anyLong(), anyString());
        }

    }

    @Nested
    @DisplayName("delete")
    class Delete {

        @Test
        @DisplayName("removes operations then the account")
        void removesOperationsAndAccount() {
            Account acc = account(7L, "Cash", "0.00");
            when(accountRepository.findByIdAndOwnerIdForUpdate(7L, 1L))
                    .thenReturn(Optional.of(acc));

            accountService.delete(7L, 1L);

            verify(operationRepository).deleteByAccountId(7L);
            verify(accountRepository).delete(acc);
        }

        @Test
        @DisplayName("throws when account is not owned")
        void throwsWhenForeign() {
            when(accountRepository.findByIdAndOwnerIdForUpdate(7L, 1L))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> accountService.delete(7L, 1L))
                    .isInstanceOf(NotFoundException.class);

            verify(accountRepository, never()).delete(any());
        }

    }

}