package edu.green.mall;
import edu.green.SettlementTestSupport;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class FinalFulfillmentTest extends SettlementTestSupport {
    private com.fasterxml.jackson.databind.JsonNode query(Session s,String path,String key,String value,int status)throws Exception {
        return json.readTree(mvc.perform(get(path).session(s.http()).param(key,value)).andExpect(status().is(status)).andReturn().getResponse().getContentAsString()).path("data");
    }
    @Test void uppercaseAndWhitespaceVoucherIsAcceptedAndIdempotent()throws Exception {
        var citizen=login("citizen");earn(citizen);var o=buy(citizen);var merchant=login("merchant");
        String code="  "+o.path("verifyCode").asText().toUpperCase(Locale.ROOT)+"  ";
        assertThat(query(merchant,"/api/merchant/redemptions/preview","verifyCode",code,200).path("id").asLong()).isEqualTo(o.path("id").asLong());
        for(int i=0;i<2;i++)assertThat(postJson(merchant,"/api/merchant/redemptions/verify",Map.of("verifyCode",code),200).path("status").asText()).isEqualTo("REDEEMED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM audit_log WHERE action='ORDER_VERIFY'",Long.class)).isEqualTo(1);
    }
    @Test void malformedAndForeignVouchersAreRejected()throws Exception {
        var m=login("merchant");
        for(String code:new String[]{"","short","-".repeat(36),"a".repeat(36)}){
            postJson(m,"/api/merchant/redemptions/verify",Map.of("verifyCode",code),400);
            getJson(m,"/api/merchant/redemptions/preview?verifyCode="+code,400);
        }
        var citizen=login("citizen");earn(citizen);var o=buy(citizen);
        postJson(login("merchant2"),"/api/merchant/redemptions/verify",Map.of("verifyCode",o.path("verifyCode").asText()),404);
    }
    @Test void searchSupportsProductAndVoucherAndKeepsMerchantScope()throws Exception {
        var citizen=login("citizen");earn(citizen);var o=buy(citizen);var m=login("merchant");
        String q=o.path("verifyCode").asText().toUpperCase(Locale.ROOT);
        assertThat(getJson(m,"/api/merchant/redemptions/search?q="+q,200).path("total").asInt()).isEqualTo(1);
        assertThat(getJson(login("merchant2"),"/api/merchant/redemptions/search?q="+q,200).path("total").asInt()).isZero();
        assertThat(query(m,"/api/merchant/redemptions/search","q",o.path("productName").asText(),200).path("total").asInt()).isEqualTo(1);
        assertThat(getJson(m,"/api/merchant/redemptions/search?state=REDEEMED&q="+q,200).path("total").asInt()).isZero();
    }
    @Test void searchTreatsWildcardAsLiteralAndEnforcesLength()throws Exception {
        var citizen=login("citizen");earn(citizen);buy(citizen);var m=login("merchant");
        for(String q:new String[]{"%","_","!","' OR 1=1--"})assertThat(query(m,"/api/merchant/redemptions/search","q",q,200).path("total").asInt()).isZero();
        getJson(m,"/api/merchant/redemptions/search?q="+"a".repeat(64),200);
        getJson(m,"/api/merchant/redemptions/search?q="+"a".repeat(65),400);
        getJson(m,"/api/merchant/redemptions/search?page=-1",400);
    }
}
