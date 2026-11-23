package com.example.workspace.finance.service;

import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.core.model.dto.PageResponse;
import com.example.workspace.finance.exception.InsufficientFundsException;
import com.example.workspace.finance.exception.SameAccountTransferException;
import com.example.workspace.finance.mapper.TransferMapper;
import com.example.workspace.finance.model.Account;
import com.example.workspace.finance.model.Transfer;
import com.example.workspace.finance.model.dto.TransferRequestDto;
import com.example.workspace.finance.model.dto.TransferResponseDto;
import com.example.workspace.finance.repository.AccountRepository;
import com.example.workspace.finance.repository.TransferRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransferService")
class TransferServiceTest {

    @Mock AccountRepository accountRepository;
    @Mock TransferRepository transferRepository;
    @Mock TransferMapper transferMapper;

    @InjectMocks TransferService transferService;

    private Account account(Long id, String money) {
        Account a = new Account();
        a.setId(id);
        a.setMoney(new BigDecimal(money));
        return a;
    }

    @Nested
    @DisplayName("transfer")
    class TransferOp {

        @Test
        @DisplayName("moves money between two accounts")
        void movesMoney() {
            Account from = account(1L, "100.00");
            Account to = account(2L, "50.00");
            TransferRequestDto req = new TransferRequestDto(
                    1L, 2L, new BigDecimal("30.00"), "rent");

            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.of(from));
            when(accountRepository.findByIdAndOwnerIdForUpdate(2L, 7L)).thenReturn(Optional.of(to));

            Transfer mapped = new Transfer();
            when(transferMapper.toEntity(req)).thenReturn(mapped);
            when(transferRepository.save(mapped)).thenAnswer(_ -> {
                mapped.setId(99L);
                return mapped;
            });
            when(transferMapper.toDto(mapped))
                    .thenReturn(new TransferResponseDto(99L, 1L, 2L,
                            new BigDecimal("30.00"), "rent", null));

            TransferResponseDto result = transferService.transfer(req, 7L);

            assertThat(result.id()).isEqualTo(99L);
            assertThat(from.getMoney()).isEqualByComparingTo("70.00");
            assertThat(to.getMoney()).isEqualByComparingTo("80.00");
            assertThat(mapped.getFromAccount()).isSameAs(from);
            assertThat(mapped.getToAccount()).isSameAs(to);
        }

        @Test
        @DisplayName("locks accounts in ascending id order regardless of request order")
        void locksInAscendingOrder() {
            Account from = account(5L, "100.00");
            Account to = account(2L, "100.00");
            TransferRequestDto req = new TransferRequestDto(
                    5L, 2L, new BigDecimal("10.00"), null);

            when(accountRepository.findByIdAndOwnerIdForUpdate(2L, 7L)).thenReturn(Optional.of(to));
            when(accountRepository.findByIdAndOwnerIdForUpdate(5L, 7L)).thenReturn(Optional.of(from));

            Transfer mapped = new Transfer();
            when(transferMapper.toEntity(req)).thenReturn(mapped);
            when(transferRepository.save(mapped)).thenReturn(mapped);
            when(transferMapper.toDto(mapped))
                    .thenReturn(new TransferResponseDto(1L, 5L, 2L,
                            new BigDecimal("10.00"), null, null));

            transferService.transfer(req, 7L);

            var inOrder = inOrder(accountRepository);
            inOrder.verify(accountRepository).findByIdAndOwnerIdForUpdate(2L, 7L);
            inOrder.verify(accountRepository).findByIdAndOwnerIdForUpdate(5L, 7L);
        }

        @Test
        @DisplayName("throws when source and target are the same")
        void throwsOnSameAccount() {
            TransferRequestDto req = new TransferRequestDto(1L, 1L, new BigDecimal("10.00"), null);

            assertThatThrownBy(() -> transferService.transfer(req, 7L))
                    .isInstanceOf(SameAccountTransferException.class);

            verifyNoInteractions(accountRepository, transferRepository);
        }

        @Test
        @DisplayName("throws when balance is insufficient")
        void throwsOnInsufficientFunds() {
            Account from = account(1L, "10.00");
            Account to = account(2L, "0.00");
            TransferRequestDto req = new TransferRequestDto(1L, 2L, new BigDecimal("50.00"), null);

            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.of(from));
            when(accountRepository.findByIdAndOwnerIdForUpdate(2L, 7L)).thenReturn(Optional.of(to));

            assertThatThrownBy(() -> transferService.transfer(req, 7L))
                    .isInstanceOf(InsufficientFundsException.class);

            assertThat(from.getMoney()).isEqualByComparingTo("10.00");
            assertThat(to.getMoney()).isEqualByComparingTo("0.00");
            verify(transferRepository, never()).save(any());
        }

        @Test
        @DisplayName("throws NotFound when account not owned")
        void throwsWhenAccountMissing() {
            TransferRequestDto req = new TransferRequestDto(1L, 2L, new BigDecimal("10.00"), null);

            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> transferService.transfer(req, 7L))
                    .isInstanceOf(NotFoundException.class);
        }

    }

    @Nested
    @DisplayName("read operations")
    class Reads {

        @Test
        @DisplayName("getAll returns paged result")
        void getAllPaged() {
            Transfer t = new Transfer();
            t.setId(1L);
            Page<Transfer> page = new PageImpl<>(List.of(t), PageRequest.of(0, 20), 1);

            when(transferRepository.findAllByOwnerId(eq(7L), any())).thenReturn(page);
            when(transferMapper.toDto(t))
                    .thenReturn(new TransferResponseDto(1L, 1L, 2L,
                            new BigDecimal("10.00"), null, null));

            PageResponse<TransferResponseDto> result = transferService.getAll(7L, 1, 20);

            assertThat(result.content()).hasSize(1);
        }

        @Test
        @DisplayName("get returns mapped transfer")
        void getMaps() {
            Transfer t = new Transfer();
            t.setId(1L);
            when(transferRepository.findByIdAndOwnerId(1L, 7L)).thenReturn(Optional.of(t));
            when(transferMapper.toDto(t))
                    .thenReturn(new TransferResponseDto(1L, 1L, 2L,
                            new BigDecimal("10.00"), null, null));

            assertThat(transferService.get(1L, 7L).id()).isEqualTo(1L);
        }

        @Test
        @DisplayName("get throws NotFound when missing or foreign")
        void getThrows() {
            when(transferRepository.findByIdAndOwnerId(1L, 7L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> transferService.get(1L, 7L))
                    .isInstanceOf(NotFoundException.class);
        }

    }

}