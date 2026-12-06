package edu.green.points;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

@Service
public class StatisticsService {
    private final JdbcTemplate jdbc;private final Clock clock;private final MerchantPointService merchants;
    public StatisticsService(JdbcTemplate jdbc,Clock clock,MerchantPointService merchants){this.jdbc=jdbc;this.clock=clock;this.merchants=merchants;}
    private long n(String sql,Object...args){return jdbc.queryForObject(sql,Long.class,args);}
    public record Mode(String mode,long trips,BigDecimal savedCarbonKg,long points) { }
    public record Day(String day,long trips,BigDecimal savedCarbonKg) { }
    public record Personal(long balance,long ledgerBalance,boolean consistent,long tripCount,BigDecimal savedCarbonKg,List<Mode> modes,List<Day> days) { }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Personal personal(long user) {
        long balance=n("SELECT balance FROM point_account WHERE user_id=?",user);
        long ledger=n("SELECT COALESCE(SUM(delta),0) FROM point_ledger WHERE user_id=?",user);
        var modes=jdbc.query("SELECT mode,COUNT(*),COALESCE(SUM(saved_carbon_kg),0),COALESCE(SUM(earned_points),0) FROM trip_record WHERE user_id=? GROUP BY mode ORDER BY mode",
            (r,i)->new Mode(r.getString(1),r.getLong(2),r.getBigDecimal(3),r.getLong(4)),user);
        var days=jdbc.query("SELECT CAST(completed_at AS DATE),COUNT(*),COALESCE(SUM(saved_carbon_kg),0) FROM trip_record WHERE user_id=? AND completed_at>=? GROUP BY CAST(completed_at AS DATE) ORDER BY CAST(completed_at AS DATE)",
            (r,i)->new Day(r.getObject(1,LocalDate.class).toString(),r.getLong(2),r.getBigDecimal(3)),user,LocalDate.now(clock.withZone(ZoneOffset.UTC)).minusDays(6).atStartOfDay());
        return new Personal(balance,ledger,balance==ledger,n("SELECT COUNT(*) FROM trip_record WHERE user_id=?",user),
            jdbc.queryForObject("SELECT COALESCE(SUM(saved_carbon_kg),0) FROM trip_record WHERE user_id=?",BigDecimal.class,user),modes,days);
    }
    public record Overview(long tripCount,BigDecimal savedCarbonKg,long users,long orders,long pendingOrders,long redeemedOrders,long cancelledOrders,long pendingSettlementPoints,long draftSettlementPoints,long settledPoints) { }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Overview platform() {
        return new Overview(n("SELECT COUNT(*) FROM trip_record"),jdbc.queryForObject("SELECT COALESCE(SUM(saved_carbon_kg),0) FROM trip_record",BigDecimal.class),n("SELECT COUNT(*) FROM sys_user WHERE role='USER'"),
            n("SELECT COUNT(*) FROM redemption_order"),n("SELECT COUNT(*) FROM redemption_order WHERE status='PENDING'"),n("SELECT COUNT(*) FROM redemption_order WHERE status='REDEEMED'"),n("SELECT COUNT(*) FROM redemption_order WHERE status='CANCELLED'"),
            n("SELECT COALESCE(SUM(o.total_points),0) FROM redemption_order o WHERE o.status='REDEEMED' AND NOT EXISTS(SELECT 1 FROM settlement_item i WHERE i.order_id=o.id)"),
            n("SELECT COALESCE(SUM(total_points),0) FROM settlement_batch WHERE status='DRAFT'"),n("SELECT COALESCE(SUM(delta),0) FROM merchant_point_ledger"));
    }
    public record Merchant(long orders,long pendingOrders,long redeemedOrders,long cancelledOrders,long unbatchedPoints,MerchantPointService.Reconciliation account) { }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Merchant merchant(long id) {
        return new Merchant(n("SELECT COUNT(*) FROM redemption_order WHERE merchant_id=?",id),n("SELECT COUNT(*) FROM redemption_order WHERE merchant_id=? AND status='PENDING'",id),
            n("SELECT COUNT(*) FROM redemption_order WHERE merchant_id=? AND status='REDEEMED'",id),n("SELECT COUNT(*) FROM redemption_order WHERE merchant_id=? AND status='CANCELLED'",id),
            n("SELECT COALESCE(SUM(o.total_points),0) FROM redemption_order o WHERE merchant_id=? AND status='REDEEMED' AND NOT EXISTS(SELECT 1 FROM settlement_item i WHERE i.order_id=o.id)",id),merchants.reconcile(id));
    }
}
