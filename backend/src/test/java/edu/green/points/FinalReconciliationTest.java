package edu.green.points;

import edu.green.SettlementTestSupport;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class FinalReconciliationTest extends SettlementTestSupport {
    @Test void emptyAndCompletedBusinessBothReconcile() throws Exception {
        var admin=login("operator");
        assertThat(getJson(admin,"/api/admin/reconciliation",200).path("consistent").asBoolean()).isTrue();
        redeemed();long id=draft(admin);postJson(admin,"/api/admin/settlements/"+id+"/confirm",null,200);
        var report=getJson(admin,"/api/admin/reconciliation",200);
        assertThat(report.path("consistent").asBoolean()).isTrue();
        assertThat(report.path("batches").path("checked").asLong()).isEqualTo(1);
    }
    @Test void corruptedCitizenBalanceIsReportedWithoutRepair() throws Exception {
        jdbc.update("UPDATE point_account SET balance=1 WHERE user_id=?",userId("citizen"));
        var result=getJson(login("operator"),"/api/admin/reconciliation",200);
        assertThat(result.path("consistent").asBoolean()).isFalse();
        assertThat(result.path("citizens").path("issues").asLong()).isEqualTo(1);
        assertThat(balance("citizen")).isEqualTo(1);
    }
    @Test void missingCitizenAccountIsReportedAndRestoredByTestOnly() throws Exception {
        long user=userId("citizen");jdbc.update("DELETE FROM point_account WHERE user_id=?",user);
        try {assertThat(getJson(login("operator"),"/api/admin/reconciliation",200).path("citizens").path("issues").asInt()).isEqualTo(1);}
        finally {jdbc.update("INSERT INTO point_account(user_id,balance,updated_at) VALUES(?,0,CURRENT_TIMESTAMP)",user);}
    }
    @Test void merchantBalanceAndBatchItemsCanBeDiagnosed() throws Exception {
        redeemed();var admin=login("operator");long id=draft(admin);
        postJson(admin,"/api/admin/settlements/"+id+"/confirm",null,200);
        jdbc.update("UPDATE merchant_point_account SET balance=101 WHERE merchant_id=?",merchantId());
        jdbc.update("UPDATE settlement_item SET points=99 WHERE batch_id=?",id);
        var report=getJson(admin,"/api/admin/reconciliation",200);
        assertThat(report.path("merchants").path("issues").asInt()).isEqualTo(1);
        assertThat(report.path("batches").path("issues").asInt()).isEqualTo(1);
    }
    @Test void missingConfirmedLedgerIsReported() throws Exception {
        redeemed();var admin=login("operator");long id=draft(admin);
        postJson(admin,"/api/admin/settlements/"+id+"/confirm",null,200);
        jdbc.update("DELETE FROM merchant_point_ledger WHERE batch_id=?",id);
        var report=getJson(admin,"/api/admin/reconciliation",200);
        assertThat(report.path("batches").path("issues").asInt()).isEqualTo(1);
        assertThat(report.path("merchants").path("issues").asInt()).isEqualTo(1);
    }
    @Test void previewIsLimitedButCountIncludesAllAnomalies() throws Exception {
        // Existing demo users are insufficient to establish a >20 count boundary.
        for(int i=0;i<21;i++) jdbc.update("INSERT INTO merchant(name,status,created_at) VALUES(?,'ACTIVE',CURRENT_TIMESTAMP)","TEST-check-"+i);
        try {
            jdbc.update("INSERT INTO merchant_point_account(merchant_id,balance,updated_at) SELECT id,1,CURRENT_TIMESTAMP FROM merchant WHERE name LIKE 'TEST-check-%'");
            var checks=getJson(login("operator"),"/api/admin/reconciliation",200).path("merchants");
            assertThat(checks.path("issues").asInt()).isEqualTo(21);assertThat(checks.path("examples").size()).isEqualTo(20);
        } finally {
            jdbc.update("DELETE FROM merchant_point_account WHERE merchant_id IN (SELECT id FROM merchant WHERE name LIKE 'TEST-check-%')");
            jdbc.update("DELETE FROM merchant WHERE name LIKE 'TEST-check-%'");
        }
    }
    @Test void reconciliationIsRestrictedToAdmin() throws Exception {
        mvc.perform(get("/api/admin/reconciliation")).andExpect(status().isUnauthorized());
        getJson(login("citizen"),"/api/admin/reconciliation",403);
        getJson(login("merchant"),"/api/admin/reconciliation",403);
    }
}
