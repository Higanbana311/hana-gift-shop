package com.hana.giftshop.repository;

import com.hana.giftshop.model.User;
import com.hana.giftshop.model.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    Page<User> findByRole(UserRole role, Pageable pageable);

    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :kw, '%'))")
    Page<User> searchUsers(@Param("kw") String keyword, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.role = :role AND (" +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :kw, '%')))")
    Page<User> searchUsersByRole(@Param("kw") String keyword, @Param("role") UserRole role, Pageable pageable);

    long countByRole(UserRole role);

    @Query("SELECT u FROM User u WHERE MONTH(u.birthDate) = MONTH(:tomorrow) AND DAY(u.birthDate) = DAY(:tomorrow)")
    List<User> findUsersWithBirthdayTomorrow(LocalDate tomorrow);
}
