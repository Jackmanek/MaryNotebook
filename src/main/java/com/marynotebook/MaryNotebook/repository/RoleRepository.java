package com.marynotebook.MaryNotebook.repository;



import com.marynotebook.MaryNotebook.entity.ERole;
import com.marynotebook.MaryNotebook.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findFirstByName(ERole name);
    boolean existsByName(ERole name);
}
