package com.enterprise.devsecops.service;

import com.enterprise.devsecops.model.Models;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PlatformService {
  private final Map<String,Models.Deployment> deployments = new ConcurrentHashMap<>();
  private final List<Models.AuditEvent> audit = Collections.synchronizedList(new ArrayList<>());

  public PlatformService(){
    deployments.put("dep-1042", new Models.Deployment("dep-1042","payments-api","v2.8.1","production",25,"CANARY","LOW","HEALTHY",0.12,148,"2026-08-25T12:30:00Z"));
    deployments.put("dep-1041", new Models.Deployment("dep-1041","orders-api","v1.19.4","production",100,"STABLE","LOW","HEALTHY",0.08,121,"2026-08-25T11:55:00Z"));
    deployments.put("dep-1039", new Models.Deployment("dep-1039","catalog-api","v4.3.0","staging",100,"STABLE","MEDIUM","HEALTHY",0.31,189,"2026-08-25T10:12:00Z"));
    audit.add(new Models.AuditEvent("evt-1","PROMOTE","release-bot","payments-api","INFO","Canary started at 25% traffic","2026-08-25T12:30:00Z"));
    audit.add(new Models.AuditEvent("evt-2","POLICY_PASS","ci-bot","payments-api","INFO","All mandatory security gates passed","2026-08-25T12:24:00Z"));
    audit.add(new Models.AuditEvent("evt-3","SCAN","security-bot","orders-api","INFO","Dependency and container scans clean","2026-08-25T11:50:00Z"));
  }
  public List<Models.Pipeline> pipelines(){ return List.of(
    new Models.Pipeline("pipe-8821","acme/payments-api","main","8f2a91c","PASS",94,"production","2026-08-25T12:18:00Z"),
    new Models.Pipeline("pipe-8820","acme/orders-api","main","0d91b42","PASS",98,"production","2026-08-25T11:41:00Z"),
    new Models.Pipeline("pipe-8819","acme/catalog-api","release/4.3","e31c9a7","RUNNING",87,"staging","2026-08-25T10:05:00Z"),
    new Models.Pipeline("pipe-8818","acme/identity-api","main","4ab88de","BLOCKED",61,"production","2026-08-25T09:32:00Z")); }
  public Collection<Models.Deployment> deployments(){ return deployments.values(); }
  public List<Models.Service> services(){ return List.of(
    new Models.Service("payments-api","v2.8.1","production","HEALTHY",99.96,0.12,148,6,"CANARY"),
    new Models.Service("orders-api","v1.19.4","production","HEALTHY",99.99,0.08,121,8,"BLUE_GREEN"),
    new Models.Service("catalog-api","v4.3.0","staging","HEALTHY",99.81,0.31,189,4,"ROLLING"),
    new Models.Service("identity-api","v7.1.2","production","DEGRADED",98.72,1.94,322,6,"CANARY")); }
  public List<Models.AuditEvent> audit(){ return List.copyOf(audit); }
  public Models.Overview overview(){ return new Models.Overview(3,3,4,1,1,99.67,0.64,195); }
  public Models.DeploymentDetail detail(String id){
    var d=deployments.get(id); if(d==null) throw new NoSuchElementException("Deployment not found: "+id);
    int security=d.service().equals("payments-api")?96:99;
    return new Models.DeploymentDetail(d,List.of(
      new Models.Gate("SAST","Security","PASS","No critical static-analysis findings",96),
      new Models.Gate("Dependencies","Security","PASS","0 critical / 1 low dependency findings",93),
      new Models.Gate("Container Scan","Security","PASS","Image contains no critical CVEs",98),
      new Models.Gate("Policy","Governance","PASS","OPA production policy satisfied",100),
      new Models.Gate("SLO Guard","Reliability",d.errorRate()<1?"PASS":"WARN","Error budget within configured threshold",d.errorRate()<1?98:70)
    ));
  }
  public Models.Deployment promote(String id){
    var d=deployments.get(id); if(d==null) throw new NoSuchElementException("Deployment not found: "+id);
    var n=new Models.Deployment(d.id(),d.service(),d.version(),d.environment(),Math.min(100,d.traffic()+25),d.traffic()>=75?"STABLE":"CANARY",d.risk(),d.health(),d.errorRate(),d.latency(),Models.now());
    deployments.put(id,n); audit.add(new Models.AuditEvent(UUID.randomUUID().toString(),"PROMOTE","operator",d.service(),"INFO","Traffic advanced to "+n.traffic()+"%",Models.now())); return n;
  }
  public Models.Deployment rollback(String id){
    var d=deployments.get(id); if(d==null) throw new NoSuchElementException("Deployment not found: "+id);
    var n=new Models.Deployment(d.id(),d.service(),d.version(),d.environment(),0,"ROLLED_BACK",d.risk(),"HEALTHY",d.errorRate(),d.latency(),Models.now());
    deployments.put(id,n); audit.add(new Models.AuditEvent(UUID.randomUUID().toString(),"ROLLBACK","operator",d.service(),"WARN","Automated safety rollback executed",Models.now())); return n;
  }
  public Models.Pipeline rerun(String id){ return pipelines().stream().filter(p->p.id().equals(id)).findFirst().orElseThrow(); }
}
