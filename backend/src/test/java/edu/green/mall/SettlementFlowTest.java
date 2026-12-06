package edu.green.mall;

import edu.green.SettlementTestSupport;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SettlementFlowTest extends SettlementTestSupport {
    @Test void redeemedOrderIsBatchedAndConfirmedExactlyOnce()throws Exception {
        var order=redeemed();var admin=login("operator");String key=UUID.randomUUID().toString();
        var first=postJson(admin,"/api/admin/settlements",batchInput(key),201);long id=first.path("batch").path("id").asLong();
        assertThat(first.path("batch").path("totalPoints").asLong()).isEqualTo(100);
        var replay=postJson(admin,"/api/admin/settlements",batchInput(key.toUpperCase(Locale.ROOT)),200);
        assertThat(replay.path("duplicate").asBoolean()).isTrue();assertThat(replay.path("batch").path("id").asLong()).isEqualTo(id);
        assertThat(getJson(admin,"/api/admin/settlements/"+id,200).path("items").get(0).path("orderId").asLong()).isEqualTo(order.path("id").asLong());
        postJson(admin,"/api/admin/settlements/"+id+"/confirm",null,200);
        postJson(admin,"/api/admin/settlements/"+id+"/confirm",null,200);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM merchant_point_ledger",Long.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT balance FROM merchant_point_account WHERE merchant_id=?",Long.class,merchantId())).isEqualTo(100);
        postJson(admin,"/api/admin/settlements",batchInput(UUID.randomUUID().toString()),409);
    }
    @Test void pendingAndCancelledOrdersCannotBeSettled()throws Exception {
        var citizen=login("citizen");earn(citizen);var pending=buy(citizen);var cancelled=buy(citizen);
        postJson(citizen,"/api/me/redemptions/"+cancelled.path("id").asLong()+"/cancel",null,200);
        postJson(login("operator"),"/api/admin/settlements",batchInput(UUID.randomUUID().toString()),409);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM settlement_batch",Long.class)).isZero();
        assertThat(pending.path("status").asText()).isEqualTo("PENDING");
    }
    @Test void cutoffExcludesLaterRedemptionAndRejectsFutureDates()throws Exception {
        redeemed();var admin=login("operator");var input=new HashMap<>(batchInput(UUID.randomUUID().toString()));
        input.put("cutoffDay",LocalDate.now(ZoneOffset.UTC).minusDays(1).toString());postJson(admin,"/api/admin/settlements",input,409);
        input.put("cutoffDay",LocalDate.now(ZoneOffset.UTC).plusDays(1).toString());postJson(admin,"/api/admin/settlements",input,400);
    }
    @Test void sameRequestWithDifferentCutoffConflicts()throws Exception {
        redeemed();var admin=login("operator");String key=UUID.randomUUID().toString();postJson(admin,"/api/admin/settlements",batchInput(key),201);
        var input=new HashMap<>(batchInput(key));input.put("cutoffDay",LocalDate.now(ZoneOffset.UTC).minusDays(1).toString());postJson(admin,"/api/admin/settlements",input,409);
    }
    @Test void invalidInputsAreRejectedBeforeCreatingRows()throws Exception {
        var admin=login("operator");postJson(admin,"/api/admin/settlements",Map.of("merchantId",0,"clientRequestId","short","cutoffDay","2026-01-01"),400);
        postJson(admin,"/api/admin/settlements",Map.of("merchantId",merchantId(),"clientRequestId","valid-key-123"),400);
        var bad=new HashMap<>(batchInput(UUID.randomUUID().toString()));bad.put("merchantId",999999);postJson(admin,"/api/admin/settlements",bad,404);
        getJson(admin,"/api/admin/settlements?page=-1",400);getJson(admin,"/api/admin/settlements?size=101",400);
        getJson(admin,"/api/admin/settlements?size=0",400);getJson(admin,"/api/admin/settlements?size=1",200);getJson(admin,"/api/admin/settlements?size=100",200);
        for(String key:new String[]{"a".repeat(7),"a".repeat(65),"bad key 123",""}) {
            var input=new HashMap<>(batchInput(key));postJson(admin,"/api/admin/settlements",input,400);
        }
        for(String key:new String[]{"a".repeat(8),"a".repeat(64)}) {
            var input=new HashMap<>(batchInput(key));input.put("merchantId",999999);postJson(admin,"/api/admin/settlements",input,404);
        }
    }
    @Test void missingBatchReturns404WithoutPostingAnything()throws Exception {
        var admin=login("operator");getJson(admin,"/api/admin/settlements/999999",404);
        postJson(admin,"/api/admin/settlements/999999/confirm",null,404);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM merchant_point_ledger",Long.class)).isZero();
    }
    @Test void merchantCanReadOnlyOwnBatchAndCannotConfirm()throws Exception {
        redeemed();var admin=login("operator");long id=draft(admin);var merchant=login("merchant");var other=login("merchant2");
        assertThat(getJson(merchant,"/api/merchant/settlements/"+id,200).path("batch").path("id").asLong()).isEqualTo(id);
        getJson(other,"/api/merchant/settlements/"+id,404);
        assertThat(getJson(other,"/api/merchant/settlements",200).path("total").asLong()).isZero();
        postJson(merchant,"/api/admin/settlements/"+id+"/confirm",null,403);
        postJson(login("citizen"),"/api/admin/settlements",batchInput(UUID.randomUUID().toString()),403);
        mvc.perform(post("/api/admin/settlements/"+id+"/confirm").session(admin.http())).andExpect(status().isForbidden());
    }
    @Test void inconsistentBatchTotalCannotBePosted()throws Exception {
        redeemed();var admin=login("operator");long id=draft(admin);jdbc.update("UPDATE settlement_item SET points=points+1 WHERE batch_id=?",id);
        postJson(admin,"/api/admin/settlements/"+id+"/confirm",null,409);
        assertThat(jdbc.queryForObject("SELECT status FROM settlement_batch WHERE id=?",String.class,id)).isEqualTo("DRAFT");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM merchant_point_ledger",Long.class)).isZero();
    }
    @Test void batchContainsAtMostFiveHundredDistinctOrders()throws Exception {
        var now=LocalDateTime.now(ZoneOffset.UTC).minusSeconds(1);long product=productId(),owner=userId("citizen"),merchant=merchantId();
        var args=new ArrayList<Object[]>();for(int i=0;i<503;i++)args.add(new Object[]{owner,merchant,product,"batch-limit-"+i,"边界测试商品",100,1,100,UUID.randomUUID().toString(),now,now});
        jdbc.batchUpdate("INSERT INTO redemption_order(user_id,merchant_id,product_id,client_request_id,product_name,points_price,quantity,total_points,status,verify_code,created_at,redeemed_at) VALUES(?,?,?,?,?,?,?,?,'REDEEMED',?,?,?)",args);
        var admin=login("operator");long first=draft(admin),second=draft(admin);
        assertThat(getJson(admin,"/api/admin/settlements/"+first,200).path("items").size()).isEqualTo(500);
        assertThat(getJson(admin,"/api/admin/settlements/"+second,200).path("items").size()).isEqualTo(3);
        assertThat(jdbc.queryForObject("SELECT COUNT(DISTINCT order_id) FROM settlement_item",Long.class)).isEqualTo(503);
    }
    @Test void previewAndPagedSearchRespectMerchantAndState()throws Exception {
        var citizen=login("citizen");earn(citizen);var order=buy(citizen);String code=order.path("verifyCode").asText();var merchant=login("merchant");
        var preview=getJson(merchant,"/api/merchant/redemptions/preview?verifyCode="+code,200);
        assertThat(preview.path("status").asText()).isEqualTo("PENDING");
        getJson(login("merchant2"),"/api/merchant/redemptions/preview?verifyCode="+code,404);
        assertThat(getJson(merchant,"/api/merchant/redemptions/search?state=PENDING&size=1",200).path("total").asLong()).isEqualTo(1);
        getJson(merchant,"/api/merchant/redemptions/search?state=UNKNOWN",400);
        getJson(merchant,"/api/merchant/redemptions/search?size=101",400);
    }
}
