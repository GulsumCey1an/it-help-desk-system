package com.helpdesk.persistence;

import com.helpdesk.domain.Role;
import com.helpdesk.domain.User;
import com.helpdesk.service.UserDirectory;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Fixed set of synthetic users (assumption A-07). No real personal data is stored (NFR-07). */
public class InMemoryUserDirectory implements UserDirectory {

    private final Map<Long, User> users;

    public InMemoryUserDirectory(List<User> users) {
        this.users = users.stream().collect(Collectors.toUnmodifiableMap(User::getId, Function.identity()));
    }

    public static InMemoryUserDirectory withSyntheticUsers() {
        return new InMemoryUserDirectory(List.of(
                new User(10L, "Elif Demir", "elif.demir@example.edu", Role.END_USER),
                new User(11L, "Can Aksoy", "can.aksoy@example.edu", Role.END_USER),
                new User(20L, "Selin Kara", "selin.kara@example.edu", Role.SUPERVISOR),
                new User(30L, "Mert Yildiz", "mert.yildiz@example.edu", Role.TECHNICIAN),
                new User(31L, "Deniz Acar", "deniz.acar@example.edu", Role.TECHNICIAN)));
    }

    @Override
    public Optional<User> findById(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(users.get(id));
    }

    @Override
    public List<User> findAll() {
        return users.values().stream().sorted(Comparator.comparing(User::getId)).toList();
    }
}
