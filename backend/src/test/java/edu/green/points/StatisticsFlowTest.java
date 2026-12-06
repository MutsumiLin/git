package edu.green.points;

import edu.green.SettlementTestSupport;
import edu.green.mall.SettlementConfirmed;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import static org.assertj.core.api.Assertions.*;

class StatisticsFlowTest extends SettlementTestSupport {
    @Autowired ApplicationEventPublisher events;
    @Autowired PlatformTransactionManager transactions;
    @Test void emptyPersonalStatisticsAreConsistent()throws Exception {
        var data=getJson(login("citizen"),"/api/me/statistics",200);
        assertThat(data.path("consistent").asBoolean()).isTrue();assertThat(data.path("tripCount").asLong()).isZero();assertThat(data.path("modes").size()).isZero();
    }
    @Test void personalStatisticsUseOwnSessionAndRealTrips()throws Exception {
        var user=login("citizen");earn(user);var data=getJson(user,"/api/me/statistics",200);
        assertThat(data.path("tripCount").asLong()).isEqualTo(1);assertThat(data.path("savedCarbonKg").decimalValue()).isEqualByComparingTo("20");
        assertThat(data.path("modes").get(0).path("mode").asText()).isEqualTo("BIKE");assertThat(data.path("days").size()).isEqualTo(1);
        assertThat(getJson(login("citizen2"),"/api/me/statistics?userId="+userId("citizen"),200).path("tripCount").asLong()).isZero();
    }
    @Test void corruptedBalanceIsReportedAsInconsistent()throws Exception {
        jdbc.update("UPDATE point_account SET balance=3 WHERE user_id=?",userId("citizen"));
        assertThat(getJson(login("citizen"),"/api/me/statistics",200).path("consistent").asBoolean()).isFalse();
    }
    @Test void platformFiguresTrackCancellationBatchingAndPosting()throws Exception {
        var user=login("citizen");earn(user);var redeemed=buy(user);var cancelled=buy(user);
        postJson(user,"/api/me/redemptions/"+cancelled.path("id").asLong()+"/cancel",null,200);
        postJson(login("merchant"),"/api/merchant/redemptions/verify",java.util.Map.of("verifyCode",redeemed.path("verifyCode").asText()),200);
        var admin=login("operator");var before=getJson(admin,"/api/admin/statistics",200);
        assertThat(before.path("orders").asLong()).isEqualTo(2);assertThat(before.path("cancelledOrders").asLong()).isEqualTo(1);
        assertThat(before.path("pendingSettlementPoints").asLong()).isEqualTo(100);
        long id=draft(admin);var during=getJson(admin,"/api/admin/statistics",200);
        assertThat(during.path("pendingSettlementPoints").asLong()).isZero();assertThat(during.path("draftSettlementPoints").asLong()).isEqualTo(100);
        postJson(admin,"/api/admin/settlements/"+id+"/confirm",null,200);
        assertThat(getJson(admin,"/api/admin/statistics",200).path("settledPoints").asLong()).isEqualTo(100);
        var merchant=getJson(login("merchant"),"/api/merchant/statistics",200);
        assertThat(merchant.path("account").path("consistent").asBoolean()).isTrue();assertThat(merchant.path("account").path("balance").asLong()).isEqualTo(100);
        assertThat(getJson(login("merchant2"),"/api/merchant/statistics",200).path("orders").asLong()).isZero();
        assertThat(getJson(login("merchant2"),"/api/merchant/point-ledger",200).path("total").asLong()).isZero();
    }
    @Test void replayedSettlementEventCannotDuplicateMerchantCredit()throws Exception {
        redeemed();var admin=login("operator");long id=draft(admin);postJson(admin,"/api/admin/settlements/"+id+"/confirm",null,200);
        new TransactionTemplate(transactions).executeWithoutResult(s->events.publishEvent(new SettlementConfirmed(merchantId(),id,100)));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM merchant_point_ledger",Long.class)).isEqualTo(1);
        assertThatThrownBy(()->new TransactionTemplate(transactions).executeWithoutResult(s->events.publishEvent(new SettlementConfirmed(merchantId(),id,101)))).isInstanceOf(RuntimeException.class);
        assertThat(jdbc.queryForObject("SELECT balance FROM merchant_point_account WHERE merchant_id=?",Long.class,merchantId())).isEqualTo(100);
    }
    @Test void statisticsAndAuditEnforceRoleBoundaries()throws Exception {
        var user=login("citizen");getJson(user,"/api/admin/statistics",403);getJson(user,"/api/merchant/statistics",403);getJson(user,"/api/admin/audit-logs",403);
        getJson(login("merchant"),"/api/me/statistics",403);getJson(login("merchant"),"/api/admin/audit-logs",403);
        var admin=login("operator");getJson(admin,"/api/admin/audit-logs?page=-1",400);getJson(admin,"/api/admin/audit-logs?size=101",400);
    }
    @Test void auditShowsVerificationAndSettlementActions()throws Exception {
        redeemed();var admin=login("operator");long id=draft(admin);postJson(admin,"/api/admin/settlements/"+id+"/confirm",null,200);
        var entries=getJson(admin,"/api/admin/audit-logs",200).path("items");
        assertThat(entries.toString()).contains("ORDER_VERIFY","SETTLEMENT_CREATE","SETTLEMENT_CONFIRM","operator");
    }
}
