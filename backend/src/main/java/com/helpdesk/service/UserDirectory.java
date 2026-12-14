package com.helpdesk.service;

import com.helpdesk.domain.User;

import java.util.List;
import java.util.Optional;

/** Read-only directory of known users (synthetic in this project, NFR-07). */
public interface UserDirectory {

    Optional<User> findById(Long id);

    List<User> findAll();
}
