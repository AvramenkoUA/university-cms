package com.ua.foxminded.universityscheduleproject.model.dto;

public class AdminDto {

    private final Long id;
    private final String firstName;
    private final String lastName;
    private final String password;
    private final String login;
    private final UserDto user;

    public AdminDto(Builder builder) {
        this.id = builder.id;
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.login = builder.login;
        this.password = builder.password;
        this.user = builder.user;
    }

    public Long getId() {
        return id;
    }

    public String getFistName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public UserDto getUser() {
        return user;
    }

    public static class Builder {
        private Long id;
        private String firstName;
        private String lastName;
        private String password;
        private String login;
        private UserDto user;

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

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder user(UserDto user) {
            this.user = user;
            return this;
        }

        public AdminDto build() {
            return new AdminDto(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
