
package com.example.datlichkhambenh.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.datlichkhambenh.entities.Account;

public interface AccountRepository extends JpaRepository<Account, Integer> {

    Optional<Account> findByEmail(String email);

    List<Account> findByRole_Name(String roleName);

    List<Account> findByFaculty_IdAndRole_Name(Integer facultyId, String roleName);

    boolean existsByEmail(String email);
    boolean existsByFaculty_Id(Integer facultyId);
}
