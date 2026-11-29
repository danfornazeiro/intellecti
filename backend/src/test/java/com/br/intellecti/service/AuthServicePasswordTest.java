package com.br.intellecti.service;

import com.br.intellecti.exception.BadRequestException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthServicePasswordTest {

    @ParameterizedTest
    @ValueSource(strings = {"Senha@123", "abcdefg!", "12345678#", "frase longa com espaço"})
    void acceptsPasswordsWithEightCharactersAndASpecialOne(String password) {
        assertThatCode(() -> AuthService.validatePassword(password)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "abc@1", "semEspecial1", "12345678"})
    void rejectsWeakPasswords(String password) {
        assertThatThrownBy(() -> AuthService.validatePassword(password))
                .isInstanceOf(BadRequestException.class);
    }
}
