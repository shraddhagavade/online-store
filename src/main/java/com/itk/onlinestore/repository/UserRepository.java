package com.itk.onlinestore.repository;

import com.itk.onlinestore.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    boolean existsByIdentifier(String identifier);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByIdentifierAndIdNot(String identifier, Long id);

    @Query("""
            select distinct u
            from User u
            left join fetch u.orders o
            left join fetch o.products
            where u.id = :id
            """)
    Optional<User> findWithOrdersById(@Param("id") Long id);
}
