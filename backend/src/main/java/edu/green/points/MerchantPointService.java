package edu.green.points;

import edu.green.common.*;
import edu.green.mall.SettlementConfirmed;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.time.*;

@Service
public class MerchantPointService {
    private final JdbcTemplate jdbc;private final Clock clock;
    public MerchantPointService(JdbcTemplate jdbc,Clock clock){this.jdbc=jdbc;this.clock=clock;}
    @EventListener
    @Order(100)
    @Transactional(propagation=Propagation.MANDATORY)
    public void post(SettlementConfirmed event) {
        if(event.points()<=0)throw new IllegalArgumentException("清算积分必须为正数");
        var batches=jdbc.queryForList("SELECT merchant_id,total_points,status FROM settlement_batch WHERE id=?",event.batchId());
        if(batches.isEmpty() || !"CONFIRMED".equals(batches.getFirst().get("status")) ||
            ((Number)batches.getFirst().get("merchant_id")).longValue()!=event.merchantId() ||
            ((Number)batches.getFirst().get("total_points")).longValue()!=event.points())
            throw BusinessException.conflict("清算事件与已确认批次不一致");
        jdbc.queryForList("SELECT id FROM merchant WHERE id=? FOR UPDATE",event.merchantId());
        var accounts=jdbc.queryForList("SELECT balance FROM merchant_point_account WHERE merchant_id=? FOR UPDATE",event.merchantId());
        if(accounts.isEmpty())jdbc.update("INSERT INTO merchant_point_account(merchant_id,balance,updated_at) VALUES(?,0,?)",event.merchantId(),now());
        var previous=jdbc.queryForList("SELECT merchant_id,delta FROM merchant_point_ledger WHERE batch_id=?",event.batchId());
        if(!previous.isEmpty()) {
            var old=previous.getFirst();
            if(((Number)old.get("merchant_id")).longValue()!=event.merchantId() || ((Number)old.get("delta")).longValue()!=event.points())
                throw BusinessException.conflict("清算批次已入账且内容不同");
            return;
        }
        long balance=jdbc.queryForObject("SELECT balance FROM merchant_point_account WHERE merchant_id=? FOR UPDATE",Long.class,event.merchantId());
        long after=Math.addExact(balance,event.points());
        jdbc.update("UPDATE merchant_point_account SET balance=?,updated_at=? WHERE merchant_id=?",after,now(),event.merchantId());
        jdbc.update("INSERT INTO merchant_point_ledger(batch_id,merchant_id,delta,balance_after,created_at) VALUES(?,?,?,?,?)",event.batchId(),event.merchantId(),event.points(),after,now());
    }
    public record Reconciliation(long balance,long ledgerBalance,long confirmedBatchPoints,boolean consistent) { }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Reconciliation reconcile(long merchant) {
        long balance=jdbc.queryForObject("SELECT COALESCE((SELECT balance FROM merchant_point_account WHERE merchant_id=?),0)",Long.class,merchant);
        long ledger=jdbc.queryForObject("SELECT COALESCE(SUM(delta),0) FROM merchant_point_ledger WHERE merchant_id=?",Long.class,merchant);
        long batches=jdbc.queryForObject("SELECT COALESCE(SUM(total_points),0) FROM settlement_batch WHERE merchant_id=? AND status='CONFIRMED'",Long.class,merchant);
        return new Reconciliation(balance,ledger,batches,balance==ledger&&ledger==batches);
    }
    public record Entry(long batchId,long delta,long balanceAfter,OffsetDateTime createdAt) { }
    public PageResult<Entry> ledger(long merchant,int page,int size) {
        PageResult.validate(page,size);
        var rows=jdbc.query("SELECT * FROM merchant_point_ledger WHERE merchant_id=? ORDER BY created_at DESC,batch_id DESC LIMIT ? OFFSET ?",
            (r,n)->new Entry(r.getLong("batch_id"),r.getLong("delta"),r.getLong("balance_after"),r.getObject("created_at",LocalDateTime.class).atOffset(ZoneOffset.UTC)),merchant,size,(long)page*size);
        return new PageResult<>(rows,page,size,jdbc.queryForObject("SELECT COUNT(*) FROM merchant_point_ledger WHERE merchant_id=?",Long.class,merchant));
    }
    private LocalDateTime now(){return LocalDateTime.ofInstant(clock.instant(),ZoneOffset.UTC);}
}
