package edu.green.mall;

import edu.green.common.*;
import jakarta.validation.constraints.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.sql.Statement;
import java.time.*;
import java.util.*;

@Service
public class SettlementService {
    private final JdbcTemplate jdbc;
    private final ApplicationEventPublisher events;
    private final AuditService audit;
    private final Clock clock;
    public SettlementService(JdbcTemplate jdbc,ApplicationEventPublisher events,AuditService audit,Clock clock) {
        this.jdbc=jdbc;this.events=events;this.audit=audit;this.clock=clock;
    }
    public record Input(@Min(1) long merchantId,
                        @NotNull @Pattern(regexp="[a-zA-Z0-9][a-zA-Z0-9_-]{7,63}") String clientRequestId,
                        @NotNull LocalDate cutoffDay) { }
    public record Batch(long id,long merchantId,String merchantName,LocalDate cutoffDay,String status,
                        long totalPoints,int orderCount,OffsetDateTime createdAt,OffsetDateTime confirmedAt) { }
    public record Created(boolean duplicate,Batch batch) { }
    public record Item(long orderId,String productName,int quantity,long points) { }
    public record Detail(Batch batch,List<Item> items) { }
    private OffsetDateTime time(java.sql.ResultSet rs,String column)throws java.sql.SQLException {
        LocalDateTime value=rs.getObject(column,LocalDateTime.class);
        return value==null?null:value.atOffset(ZoneOffset.UTC);
    }
    private List<Batch> rows(String tail,Object...args) {
        return jdbc.query("SELECT b.*,m.name AS merchant_name FROM settlement_batch b JOIN merchant m ON m.id=b.merchant_id "+tail,
            (r,n)->new Batch(r.getLong("id"),r.getLong("merchant_id"),r.getString("merchant_name"),
                r.getObject("cutoff_day",LocalDate.class),r.getString("status"),r.getLong("total_points"),
                r.getInt("order_count"),time(r,"created_at"),time(r,"confirmed_at")),args);
    }
    public Batch owned(long id,Long merchantId) {
        return rows("WHERE b.id=?"+(merchantId==null?"":" AND b.merchant_id=?"),
            merchantId==null?new Object[]{id}:new Object[]{id,merchantId}).stream().findFirst()
            .orElseThrow(()->BusinessException.notFound("清算批次不存在"));
    }
    public PageResult<Batch> list(Long merchantId,int page,int size) {
        PageResult.validate(page,size);
        String filter=merchantId==null?"":" WHERE b.merchant_id=?";
        Object[] args=merchantId==null?new Object[]{size,(long)page*size}:new Object[]{merchantId,size,(long)page*size};
        long total=merchantId==null?jdbc.queryForObject("SELECT COUNT(*) FROM settlement_batch",Long.class):
            jdbc.queryForObject("SELECT COUNT(*) FROM settlement_batch WHERE merchant_id=?",Long.class,merchantId);
        return new PageResult<>(rows(filter+" ORDER BY b.id DESC LIMIT ? OFFSET ?",args),page,size,total);
    }
    public Detail detail(long id,Long merchantId) {
        Batch batch=owned(id,merchantId);
        return new Detail(batch,jdbc.query("SELECT i.order_id,o.product_name,o.quantity,i.points FROM settlement_item i JOIN redemption_order o ON o.id=i.order_id WHERE i.batch_id=? ORDER BY i.order_id",
            (r,n)->new Item(r.getLong(1),r.getString(2),r.getInt(3),r.getLong(4)),id));
    }
    public record MerchantOption(long id,String name) { }
    public List<MerchantOption> merchants() {
        return jdbc.query("SELECT id,name FROM merchant WHERE status='ACTIVE' ORDER BY id",(r,n)->new MerchantOption(r.getLong(1),r.getString(2)));
    }
    private void lockMerchant(long id) {
        if(jdbc.queryForList("SELECT id FROM merchant WHERE id=? AND status='ACTIVE' FOR UPDATE",id).isEmpty())
            throw BusinessException.notFound("商户不存在或不可用");
    }
    @Transactional(rollbackFor=Exception.class,isolation=Isolation.READ_COMMITTED)
    public Created create(long actor,Input input) {
        if(input.cutoffDay().isAfter(LocalDate.now(clock.withZone(ZoneOffset.UTC))))
            throw BusinessException.badRequest("截止日期不能晚于今天（UTC）");
        // Every batch operation locks the merchant first, serializing claims for that merchant.
        lockMerchant(input.merchantId());
        String key=input.clientRequestId().toLowerCase(Locale.ROOT);
        var existing=rows("WHERE b.merchant_id=? AND b.client_request_id=?",input.merchantId(),key);
        if(!existing.isEmpty()) {
            Batch old=existing.getFirst();
            if(!old.cutoffDay().equals(input.cutoffDay()))throw BusinessException.conflict("重复请求编号的截止日期不同");
            return new Created(true,old);
        }
        LocalDateTime end=input.cutoffDay().plusDays(1).atStartOfDay();
        var orders=jdbc.query("SELECT o.id,o.total_points FROM redemption_order o WHERE o.merchant_id=? AND o.status='REDEEMED' AND o.redeemed_at<? AND NOT EXISTS(SELECT 1 FROM settlement_item i WHERE i.order_id=o.id) ORDER BY o.id LIMIT 500 FOR UPDATE",
            (r,n)->new long[]{r.getLong(1),r.getLong(2)},input.merchantId(),end);
        if(orders.isEmpty())throw BusinessException.conflict("截止日期内没有可清算的已核销订单");
        long total=0;for(long[] order:orders)total=Math.addExact(total,order[1]);
        final long points=total;
        var keys=new GeneratedKeyHolder();
        jdbc.update(c->{var p=c.prepareStatement("INSERT INTO settlement_batch(merchant_id,client_request_id,cutoff_day,status,total_points,order_count,created_by,created_at) VALUES(?,?,?,'DRAFT',?,?,?,?)",Statement.RETURN_GENERATED_KEYS);
            p.setLong(1,input.merchantId());p.setString(2,key);p.setObject(3,input.cutoffDay());p.setLong(4,points);
            p.setInt(5,orders.size());p.setLong(6,actor);p.setObject(7,now());return p;},keys);
        long id=Objects.requireNonNull(keys.getKey()).longValue();
        for(long[] order:orders)jdbc.update("INSERT INTO settlement_item(batch_id,order_id,points) VALUES(?,?,?)",id,order[0],order[1]);
        audit.record(actor,"SETTLEMENT_CREATE",Long.toString(id));
        return new Created(false,owned(id,null));
    }
    @Transactional(rollbackFor=Exception.class,isolation=Isolation.READ_COMMITTED)
    public Batch confirm(long actor,long id) {
        Batch before=owned(id,null);
        lockMerchant(before.merchantId());
        jdbc.queryForList("SELECT id FROM settlement_batch WHERE id=? FOR UPDATE",id);
        Batch current=owned(id,null);
        if("CONFIRMED".equals(current.status()))return current;
        var totals=jdbc.queryForMap("SELECT COUNT(*) AS item_count,COALESCE(SUM(points),0) AS points FROM settlement_item WHERE batch_id=?",id);
        if(((Number)totals.get("item_count")).intValue()!=current.orderCount() || ((Number)totals.get("points")).longValue()!=current.totalPoints())
            throw BusinessException.conflict("清算明细与批次合计不一致，请核查");
        jdbc.update("UPDATE settlement_batch SET status='CONFIRMED',confirmed_by=?,confirmed_at=? WHERE id=?",actor,now(),id);
        events.publishEvent(new SettlementConfirmed(current.merchantId(),id,current.totalPoints()));
        audit.record(actor,"SETTLEMENT_CONFIRM",Long.toString(id));
        return owned(id,null);
    }
    private LocalDateTime now(){return LocalDateTime.ofInstant(clock.instant(),ZoneOffset.UTC);}
}
