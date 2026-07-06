package com.agendador.back.repository;


import com.agendador.back.entity.ConfigEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfigRepository extends JpaRepository<ConfigEntity, Long> {

    Optional<ConfigEntity> findByEmailChave(String emailChave);

    // Query Nativa do Postgres para salvar ou atualizar o token de vez
    @Transactional
    @Modifying
    @Query(value = "INSERT INTO configuracoes (email_chave, google_refresh_token) " +
            "VALUES (:email, :token) " +
            "ON CONFLICT (email_chave) " +
            "DO UPDATE SET google_refresh_token = EXCLUDED.google_refresh_token",
            nativeQuery = true)
    void salvarOuAtualizarToken(@Param("email") String email, @Param("token") String token);
}
