package edu.green;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.*;
import java.util.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public abstract class SettlementTestSupport extends TestSupport {
    protected JsonNode postJson(Session s,String path,Object body,int expected)throws Exception {
        var request=post(path).session(s.http()).header(s.header(),s.token()).contentType("application/json");
        if(body!=null)request.content(json.writeValueAsBytes(body));
        return json.readTree(mvc.perform(request).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString()).path("data");
    }
    protected JsonNode getJson(Session s,String path,int expected)throws Exception {
        return json.readTree(mvc.perform(get(path).session(s.http())).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString()).path("data");
    }
    protected long merchantId(){return users.findByUsername("merchant").orElseThrow().merchantId();}
    protected long productId(){return jdbc.queryForObject("SELECT id FROM product WHERE sku='ECO-BAG'",Long.class);}
    protected void earn(Session citizen)throws Exception {report(citizen,trip(UUID.randomUUID().toString(),"BIKE","100.00"),201);}
    protected JsonNode buy(Session citizen)throws Exception {
        return postJson(citizen,"/api/me/redemptions",Map.of("clientRequestId",UUID.randomUUID().toString(),"productId",productId(),"quantity",1,"expectedPointsPrice",100),201).path("order");
    }
    protected JsonNode redeemed()throws Exception {
        Session citizen=login("citizen");earn(citizen);JsonNode order=buy(citizen);
        return postJson(login("merchant"),"/api/merchant/redemptions/verify",Map.of("verifyCode",order.path("verifyCode").asText()),200);
    }
    protected Map<String,Object> batchInput(String key){return Map.of("merchantId",merchantId(),"clientRequestId",key,"cutoffDay",LocalDate.now(ZoneOffset.UTC).toString());}
    protected long draft(Session admin)throws Exception {
        return postJson(admin,"/api/admin/settlements",batchInput(UUID.randomUUID().toString()),201).path("batch").path("id").asLong();
    }
}
