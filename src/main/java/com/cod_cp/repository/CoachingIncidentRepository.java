package com.cod_cp.repository;

import com.cod_cp.model.CoachingIncident;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public class CoachingIncidentRepository {

    private static final String FIND_BY_MANAGER = """
            SELECT issue_key,
                   coaching_recipient,
                   coaching_manager,
                   created,
                   updated,
                   status_name,
                   dclca_key,
                   notified_dt,
                   due_dt,
                   l3_name,
                   l4_name
              FROM jsm_coaching_master
             WHERE coaching_manager = ?
             ORDER BY created DESC
            """;

    private static final RowMapper<CoachingIncident> ROW_MAPPER = (rs, rowNum) -> new CoachingIncident(
            rs.getString("issue_key"),
            rs.getString("coaching_recipient"),
            rs.getString("coaching_manager"),
            rs.getObject("created", OffsetDateTime.class),
            rs.getObject("updated", OffsetDateTime.class),
            rs.getString("status_name"),
            rs.getString("dclca_key"),
            rs.getObject("notified_dt", OffsetDateTime.class),
            rs.getObject("due_dt", LocalDate.class),
            rs.getString("l3_name"),
            rs.getString("l4_name")
    );

    private final JdbcTemplate jdbc;

    public CoachingIncidentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<CoachingIncident> findByCoachingManager(String coachingManager) {
        return jdbc.query(FIND_BY_MANAGER, ROW_MAPPER, coachingManager);
    }




}
