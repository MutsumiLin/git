package edu.green.integration;

import edu.green.SettlementTestSupport;
import edu.green.mall.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.*;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.assertj.core.api.Assertions.*;

@Import(SettlementConsistencyTest.Faults.class)
class SettlementConsistencyTest extends SettlementTestSupport {
    @Autowired SettlementService settlements;
    @Autowired Faults faults;
    @TestConfiguration static class Faults {
        final AtomicBoolean fail=new AtomicBoolean(false);
        @EventListener @Order(200) public void afterPosting(SettlementConfirmed event){if(fail.get())throw new IllegalStateException("test rollback after merchant ledger write");}
    }
    @Test void failedConfirmationRollsBackBatchLedgerAndAccountThenCanRetry()throws Exception {
        redeemed();var admin=login("operator");long id=draft(admin);faults.fail.set(true);
        try {postJson(admin,"/api/admin/settlements/"+id+"/confirm",null,500);}finally{faults.fail.set(false);}
        assertThat(jdbc.queryForObject("SELECT status FROM settlement_batch WHERE id=?",String.class,id)).isEqualTo("DRAFT");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM merchant_point_ledger",Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM merchant_point_account",Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM audit_log WHERE action='SETTLEMENT_CONFIRM'",Long.class)).isZero();
        postJson(admin,"/api/admin/settlements/"+id+"/confirm",null,200);
        assertThat(jdbc.queryForObject("SELECT balance FROM merchant_point_account WHERE merchant_id=?",Long.class,merchantId())).isEqualTo(100);
    }
    @Test void concurrentSameRequestCreatesOnlyOneBatch()throws Exception {
        redeemed();long actor=userId("operator"),merchant=merchantId();String key=UUID.randomUUID().toString();
        var input=new SettlementService.Input(merchant,key,LocalDate.now(ZoneOffset.UTC));
        try(var pool=Executors.newFixedThreadPool(6)) {
            var start=new CountDownLatch(1);var tasks=new ArrayList<Callable<Long>>();
            for(int i=0;i<6;i++)tasks.add(()->{start.await();return settlements.create(actor,input).batch().id();});
            var futures=tasks.stream().map(pool::submit).toList();start.countDown();var ids=new HashSet<Long>();
            for(var f:futures)ids.add(f.get(30,TimeUnit.SECONDS));assertThat(ids).hasSize(1);
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM settlement_item",Long.class)).isEqualTo(1);
    }
    @Test void concurrentDifferentRequestsCannotClaimTheSameOrder()throws Exception {
        redeemed();long actor=userId("operator"),merchant=merchantId();
        try(var pool=Executors.newFixedThreadPool(2)) {
            var start=new CountDownLatch(1);var tasks=new ArrayList<Callable<Boolean>>();
            for(int i=0;i<2;i++)tasks.add(()->{start.await();try{settlements.create(actor,new SettlementService.Input(merchant,UUID.randomUUID().toString(),LocalDate.now(ZoneOffset.UTC)));return true;}catch(edu.green.common.BusinessException e){return false;}});
            var futures=tasks.stream().map(pool::submit).toList();start.countDown();int success=0;
            for(var f:futures)if(f.get(30,TimeUnit.SECONDS))success++;assertThat(success).isEqualTo(1);
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM settlement_item",Long.class)).isEqualTo(1);
    }
    @Test void concurrentConfirmationsPostOnlyOneMerchantLedgerEntry()throws Exception {
        redeemed();long id=draft(login("operator")),actor=userId("operator");
        try(var pool=Executors.newFixedThreadPool(6)) {
            var start=new CountDownLatch(1);var tasks=new ArrayList<Callable<String>>();
            for(int i=0;i<6;i++)tasks.add(()->{start.await();return settlements.confirm(actor,id).status();});
            var futures=tasks.stream().map(pool::submit).toList();start.countDown();for(var f:futures)assertThat(f.get(30,TimeUnit.SECONDS)).isEqualTo("CONFIRMED");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM merchant_point_ledger",Long.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT balance FROM merchant_point_account WHERE merchant_id=?",Long.class,merchantId())).isEqualTo(100);
    }
}
