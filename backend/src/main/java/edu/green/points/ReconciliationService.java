package edu.green.points;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

/** Read a single database snapshot. Report anomalies, never rewrite a ledger. */
@Service
public class ReconciliationService {
    private final JdbcTemplate jdbc;
    private final Clock clock;
    public ReconciliationService(JdbcTemplate jdbc, Clock clock) { this.jdbc=jdbc;this.clock=clock; }
    public record Issue(long id, String reason) {}
    public record Check(long checked, long issues, List<Issue> examples) {}
    public record Report(Instant checkedAt, boolean consistent, Check citizens, Check merchants, Check batches) {}

    private Check check(String table, String sql, String reason) {
        long checked=jdbc.queryForObject("SELECT COUNT(*) FROM "+table,Long.class);
        long count=jdbc.queryForObject("SELECT COUNT(*) FROM ("+sql+") findings",Long.class);
        var examples=jdbc.query(sql+" ORDER BY id LIMIT 20",(rs,n)->new Issue(rs.getLong("id"),reason));
        return new Check(checked,count,examples);
    }
    @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public Report inspect() {
        Check citizens=check("sys_user WHERE role='USER'", """
            SELECT u.id FROM sys_user u LEFT JOIN point_account a ON a.user_id=u.id
            LEFT JOIN (SELECT user_id,SUM(delta) amount FROM point_ledger GROUP BY user_id) l ON l.user_id=u.id
            WHERE u.role='USER' AND (a.user_id IS NULL OR a.balance<>COALESCE(l.amount,0))
            """, "市民账户缺失或余额与积分流水不一致");
        Check merchants=check("merchant", """
            SELECT m.id FROM merchant m LEFT JOIN merchant_point_account a ON a.merchant_id=m.id
            LEFT JOIN (SELECT merchant_id,SUM(delta) amount FROM merchant_point_ledger GROUP BY merchant_id) l ON l.merchant_id=m.id
            LEFT JOIN (SELECT merchant_id,SUM(total_points) amount FROM settlement_batch WHERE status='CONFIRMED' GROUP BY merchant_id) b ON b.merchant_id=m.id
            WHERE COALESCE(a.balance,0)<>COALESCE(l.amount,0) OR COALESCE(a.balance,0)<>COALESCE(b.amount,0)
            """, "商户余额、流水或已确认批次合计不一致");
        Check batches=check("settlement_batch", """
            SELECT b.id FROM settlement_batch b
            LEFT JOIN (SELECT batch_id,COUNT(*) n,SUM(points) amount FROM settlement_item GROUP BY batch_id) i ON i.batch_id=b.id
            LEFT JOIN merchant_point_ledger l ON l.batch_id=b.id
            WHERE b.order_count<>COALESCE(i.n,0) OR b.total_points<>COALESCE(i.amount,0)
            OR (b.status='CONFIRMED' AND (l.batch_id IS NULL OR l.merchant_id<>b.merchant_id OR l.delta<>b.total_points))
            OR (b.status<>'CONFIRMED' AND l.batch_id IS NOT NULL)
            OR EXISTS (SELECT 1 FROM settlement_item si JOIN redemption_order o ON o.id=si.order_id
                       WHERE si.batch_id=b.id AND (o.status<>'REDEEMED' OR o.merchant_id<>b.merchant_id OR o.total_points<>si.points))
            """, "批次合计、订单归属状态或清算入账不一致");
        return new Report(clock.instant(), citizens.issues()+merchants.issues()+batches.issues()==0,citizens,merchants,batches);
    }
}
