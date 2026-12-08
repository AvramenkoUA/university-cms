package com.ua.foxminded.universityscheduleproject.model.entity.composition;

import jakarta.persistence.*;

@Entity
@Table(name = "admins")
public class AdminEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "admin_id_seq")
    @SequenceGenerator(name = "admin_id_seq", sequenceName = "admin_id_seq",
        allocationSize = 1)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;

    protected AdminEntity() {
    }

    public AdminEntity(Long id, UserEntity user) {
        this.id = id;
        this.user = user;
    }

    public AdminEntity(UserEntity user) {
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
