package com.agendador.back.repository;

import com.agendador.back.entity.PatientEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientRepository extends JpaRepository<PatientEntity, Long> {
    List<PatientEntity> findAllByOrderByIdDesc();

    @Transactional
    @Modifying
    @Query("UPDATE PatientEntity p SET p.googleRefreshToken = :token WHERE p.email = :email")
    int atualizarGoogleRefreshToken(@Param("email") String email, @Param("token") String token);
}
