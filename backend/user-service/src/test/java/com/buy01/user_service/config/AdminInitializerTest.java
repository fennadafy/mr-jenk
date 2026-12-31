package com.buy01.user_service.config;

import com.buy01.user_service.model.Role;
import com.buy01.user_service.model.User;
import com.buy01.user_service.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


class AdminInitializerTest {

    private static final String EMAIL = "admin@example.test";

    private static final String PASSWORD = "test1234";
    // fake, Simulated by Mockito Because we want to concentrate on the decision made by We don't need MongoDB or real BCrypt password encoding to test this decision.
    private final UserRepository repository =
        mock(UserRepository.class);

    private final PasswordEncoder encoder =
        mock(PasswordEncoder.class);

    @Test
    void skipsCreationWhenBothSettingsAreEmpty() {
        new AdminInitializer(repository, encoder, "", "").run(new DefaultApplicationArguments());
        verifyNoInteractions(repository, encoder);
    }

    @Test
    void skipsCreationWhenOnlyEmailIsMissing() {
        new AdminInitializer(repository, encoder, " ", PASSWORD).run(new DefaultApplicationArguments());
        verifyNoInteractions(repository, encoder);
    }

    @Test
    void skipsCreationWhenOnlyPasswordIsMissing() {
        new AdminInitializer(repository, encoder, EMAIL, " ").run(new DefaultApplicationArguments());
        verifyNoInteractions(repository, encoder);
    }

    @Test
    void rejectsSevenCharacterPasswordBeforeAccessingDatabase() {
        var initializer = new AdminInitializer(repository, encoder, EMAIL, "1234567");

        assertThrows(IllegalStateException.class, () -> initializer.run(new DefaultApplicationArguments()));
        verifyNoInteractions(repository, encoder);
    }
    // If an administrator already exists, will my application correctly avoid creating another one?
    @Test
    void doesNotSaveAnExistingAdmin() {
        when(repository.existsByEmail(EMAIL)).thenReturn(true);
        var initializer = new AdminInitializer(repository, encoder, EMAIL, PASSWORD);

        initializer.run(new DefaultApplicationArguments());

        verify(repository).existsByEmail(EMAIL);
        verify(repository, never()).save(any(User.class));
        verifyNoInteractions(encoder);
    }

    @Test
    void savesOneAdminWithNormalizedEmailAndEncodedPassword() {
        when(repository.existsByEmail(EMAIL)).thenReturn(false);
        when(encoder.encode(PASSWORD)).thenReturn("encoded-test-value");
        var initializer = new AdminInitializer(repository, encoder, "  Admin@Example.TEST  ", PASSWORD);

        initializer.run(new DefaultApplicationArguments());

        verify(repository).existsByEmail(EMAIL);
        verify(encoder).encode(PASSWORD);
        var captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        User admin = captor.getValue();
        assertEquals(EMAIL, admin.getEmail());
        assertEquals(Role.ADMIN, admin.getRole());
        assertEquals("encoded-test-value", admin.getPassword());
        assertNotNull(admin.getCreatedAt());
    }

    @Test
    void toleratesDuplicateKeyIfAnotherInstanceCreatesTheAdminFirst() {
        when(repository.existsByEmail(EMAIL)).thenReturn(false);
        when(encoder.encode(PASSWORD)).thenReturn("encoded-test-value");
        when(repository.save(any(User.class))).thenThrow(new DuplicateKeyException("Duplicate email"));
        var initializer = new AdminInitializer(repository, encoder, EMAIL, PASSWORD);

        assertDoesNotThrow(() -> initializer.run(new DefaultApplicationArguments()));

        verify(repository).existsByEmail(EMAIL);
        verify(repository).save(any(User.class));
    }
}
