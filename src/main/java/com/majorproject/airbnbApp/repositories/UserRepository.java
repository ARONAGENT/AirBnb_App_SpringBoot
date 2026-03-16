package com.majorproject.airbnbApp.repositories;

import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByEmail(String email);
    List<User> findByRolesContaining(Role role);
}
