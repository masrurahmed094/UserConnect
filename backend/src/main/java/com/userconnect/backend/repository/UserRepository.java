package com.userconnect.backend.repository;

import com.userconnect.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository // Indicates that this interface is a Spring Data repository
public interface UserRepository extends JpaRepository<User, Long> {
    // JpaRepository<T, ID> where T is the Entity type (User) and ID is the type of its primary key (Long)

    // Spring Data JPA automatically provides methods like:
    // save(User user)
    // findAll()
    // findById(Long id)
    // deleteById(Long id)
    // ... and many more!

    // You can add custom query methods here if needed, for example:
    // Optional<User> findByEmail(String email);
    // List<User> findByNameContainingIgnoreCase(String name);
}