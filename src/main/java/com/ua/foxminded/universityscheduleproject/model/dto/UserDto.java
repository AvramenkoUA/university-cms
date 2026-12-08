package com.ua.foxminded.universityscheduleproject.model.dto;

import com.ua.foxminded.universityscheduleproject.model.enums.Role;

public class UserDto {

    private final Long id;
    private final String firstName;
    private final String lastName;
    private final String login;
    private final Role role;

    public UserDto(Builder builder) {
        this.id = builder.id;
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.login = builder.login;
        this.role = builder.role;
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getLogin() {
        return login;
    }


    public Role getRole() {
        return role;
    }

    public static class Builder {
        private Long id;
        private String firstName;
        private String lastName;
        private String login;
        private Role role;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder login(String login) {
            this.login = login;
            return this;
        }

        public Builder role(Role role) {
            this.role = role;
            return this;
        }

        public UserDto build() {
            return new UserDto(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
