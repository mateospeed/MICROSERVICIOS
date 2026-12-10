package com.microservicioHSest.api.repository;

import com.microservicioHSest.api.model.Cerdo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class CerdoRepositoryImpl implements CerdoRepository {

    private static final Logger logger = LoggerFactory.getLogger(CerdoRepositoryImpl.class);

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Cerdo> rowMapper = (rs, rowNum) -> new Cerdo(
            rs.getInt("id"),
            rs.getString("arete"),
            rs.getString("raza"),
            rs.getString("sexo"),
            rs.getDate("fecha_nacimiento") != null ? rs.getDate("fecha_nacimiento").toLocalDate() : null,
            rs.getDouble("peso"),
            rs.getString("etapa"),
            rs.getBoolean("estado")
    );

    public CerdoRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Cerdo> findAll(int page, int size) {
        int offset = page * size;
        String sql = "SELECT id, arete, raza, sexo, fecha_nacimiento, peso, etapa, estado FROM cerdo LIMIT ? OFFSET ?";
        logger.debug("Ejecutando SQL findAll: {} con LIMIT={} OFFSET={}", sql, size, offset);
        return jdbcTemplate.query(sql, rowMapper, size, offset);
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM cerdo";
        logger.debug("Ejecutando SQL count: {}", sql);
        Long total = jdbcTemplate.queryForObject(sql, Long.class);
        return (total != null) ? total : 0L;
    }

    @Override
    public Optional<Cerdo> findById(int id) {
        String sql = "SELECT id, arete, raza, sexo, fecha_nacimiento, peso, etapa, estado FROM cerdo WHERE id = ?";
        logger.debug("Ejecutando SQL findById: {} con id={}", sql, id);
        try {
            Cerdo cerdo = jdbcTemplate.queryForObject(sql, rowMapper, id);
            return Optional.ofNullable(cerdo);
        } catch (EmptyResultDataAccessException e) {
            logger.debug("No se encontró cerdo con id={}", id);
            return Optional.empty();
        }
    }

    @Override
    public boolean existsById(int id) {
        String sql = "SELECT COUNT(*) FROM cerdo WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public Cerdo save(Cerdo cerdo) {
        String sql = "INSERT INTO cerdo (arete, raza, sexo, fecha_nacimiento, peso, etapa, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
        logger.debug("Ejecutando SQL save: {} con arete={}", sql, cerdo.getArete());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, cerdo.getArete());
            ps.setString(2, cerdo.getRaza());
            ps.setString(3, cerdo.getSexo());
            ps.setDate(4, cerdo.getFechaNacimiento() != null ? java.sql.Date.valueOf(cerdo.getFechaNacimiento()) : null);
            ps.setDouble(5, cerdo.getPeso());
            ps.setString(6, cerdo.getEtapa());
            ps.setBoolean(7, cerdo.isEstado());
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            cerdo.setId(keyHolder.getKey().intValue());
        }
        return cerdo;
    }

    @Override
    public int update(Cerdo cerdo) {
        String sql = "UPDATE cerdo SET arete = ?, raza = ?, sexo = ?, fecha_nacimiento = ?, peso = ?, etapa = ?, estado = ? WHERE id = ?";
        logger.debug("Ejecutando SQL update: {} con id={}", sql, cerdo.getId());
        return jdbcTemplate.update(sql,
                cerdo.getArete(),
                cerdo.getRaza(),
                cerdo.getSexo(),
                cerdo.getFechaNacimiento() != null ? java.sql.Date.valueOf(cerdo.getFechaNacimiento()) : null,
                cerdo.getPeso(),
                cerdo.getEtapa(),
                cerdo.isEstado(),
                cerdo.getId());
    }

    @Override
    public int deleteById(int id) {
        String sql = "DELETE FROM cerdo WHERE id = ?";
        logger.debug("Ejecutando SQL deleteById: {} con id={}", sql, id);
        return jdbcTemplate.update(sql, id);
    }
}
