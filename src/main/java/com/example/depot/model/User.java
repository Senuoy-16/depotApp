package com.example.depot.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 80)
    private String lastName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;            // stores the hash, never the raw password

    @Column(length = 30)
    private String phone;

    @Column(name = "is_seeker", nullable = false)
    private boolean is_seeker;

    @Column(name = "is_offer", nullable = false)
    private boolean is_offer;

    @PrePersist
    void onCreate() {
        LocalDateTime createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean is_seeker() { return is_seeker; }
    public void setIsSeeker(boolean is_seeker) { this.is_seeker = is_seeker; }

    public boolean is_offer() { return is_offer; }
    public void setIsOffer(boolean is_offer) { this.is_offer = is_offer; }
}
