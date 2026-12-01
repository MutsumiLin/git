package edu.green.common;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.time.*;

@RestController
public class AuditController {
    private final JdbcTemplate jdbc;
    public AuditController(JdbcTemplate jdbc){this.jdbc=jdbc;}
    public record Entry(long id,String actor,String action,String target,OffsetDateTime createdAt) { }
    @GetMapping("/api/admin/audit-logs")
    public ApiResponse<?> list(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size) {
        PageResult.validate(page,size);
        var entries=jdbc.query("SELECT a.*,u.username FROM audit_log a JOIN sys_user u ON u.id=a.actor_id ORDER BY a.id DESC LIMIT ? OFFSET ?",
            (r,n)->new Entry(r.getLong("id"),r.getString("username"),r.getString("action"),r.getString("target"),r.getObject("created_at",LocalDateTime.class).atOffset(ZoneOffset.UTC)),size,(long)page*size);
        return ApiResponse.ok(new PageResult<>(entries,page,size,jdbc.queryForObject("SELECT COUNT(*) FROM audit_log",Long.class)));
    }
}
