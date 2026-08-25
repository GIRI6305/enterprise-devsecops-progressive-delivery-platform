package com.enterprise.devsecops;

import com.enterprise.devsecops.controller.PlatformController;
import com.enterprise.devsecops.service.PlatformService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlatformControllerTest {
  @Test void endpointsReturnData(){var c=new PlatformController(new PlatformService());assertFalse(c.services().isEmpty());assertFalse(c.pipelines().isEmpty());assertFalse(c.deployments().isEmpty());}
}
