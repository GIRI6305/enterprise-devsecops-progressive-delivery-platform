package com.enterprise.devsecops.controller;

import com.enterprise.devsecops.model.Models;
import com.enterprise.devsecops.service.PlatformService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "${FRONTEND_URL:http://localhost:5173}")
public class PlatformController {
  private final PlatformService service;
  public PlatformController(PlatformService service){this.service=service;}
  @GetMapping("/overview") public Models.Overview overview(){return service.overview();}
  @GetMapping("/pipelines") public List<Models.Pipeline> pipelines(){return service.pipelines();}
  @GetMapping("/deployments") public Collection<Models.Deployment> deployments(){return service.deployments();}
  @GetMapping("/deployments/{id}") public Models.DeploymentDetail detail(@PathVariable String id){return service.detail(id);}
  @PostMapping("/deployments/{id}/promote") public Models.Deployment promote(@PathVariable String id){return service.promote(id);}
  @PostMapping("/deployments/{id}/rollback") public Models.Deployment rollback(@PathVariable String id){return service.rollback(id);}
  @GetMapping("/services") public List<Models.Service> services(){return service.services();}
  @GetMapping("/audit-events") public List<Models.AuditEvent> audit(){return service.audit();}
  @PostMapping("/pipelines/{id}/rerun") public Models.Pipeline rerun(@PathVariable String id){return service.rerun(id);}
}
