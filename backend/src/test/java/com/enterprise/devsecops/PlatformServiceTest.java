package com.enterprise.devsecops;

import com.enterprise.devsecops.service.PlatformService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlatformServiceTest {
  private final PlatformService service=new PlatformService();
  @Test void overviewIsAvailable(){assertEquals(4,service.overview().totalServices());}
  @Test void deploymentCanBePromoted(){var d=service.promote("dep-1042");assertEquals(50,d.traffic());}
  @Test void deploymentCanBeRolledBack(){var d=service.rollback("dep-1042");assertEquals("ROLLED_BACK",d.phase());}
  @Test void detailContainsSecurityGates(){assertTrue(service.detail("dep-1042").gates().size()>=5);}
}
