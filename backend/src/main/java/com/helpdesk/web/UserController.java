package com.helpdesk.web;

import com.helpdesk.service.UserDirectory;
import com.helpdesk.web.ApiDtos.UserView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Lists the synthetic users that can be selected in the simulated sign-in. */
@RestController
@RequestMapping("/api")
public class UserController {

    private final UserDirectory users;
    private final CurrentUserResolver currentUser;

    public UserController(UserDirectory users, CurrentUserResolver currentUser) {
        this.users = users;
        this.currentUser = currentUser;
    }

    @GetMapping("/users")
    public List<UserView> users() {
        return users.findAll().stream().map(UserView::of).toList();
    }

    @GetMapping("/me")
    public UserView me(@RequestHeader(value = CurrentUserResolver.HEADER, required = false) String userId) {
        return UserView.of(currentUser.resolve(userId));
    }
}
