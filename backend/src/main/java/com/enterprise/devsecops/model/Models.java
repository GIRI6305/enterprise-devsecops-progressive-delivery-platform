package com.enterprise.devsecops.model;

import java.time.Instant;
import java.util.List;

public final class Models {
  private Models() {}
  public record Pipeline(String id,String repository,String branch,String commit,String status,int qualityScore,String environment,String startedAt) {}
  public record Deployment(String id,String service,String version,String environment,int traffic,String phase,String risk,String health,double errorRate,double latency,String updatedAt) {}
  public record Service(String name,String version,String environment,String status,double availability,double errorRate,double latency,int replicas,String strategy) {}
  public record AuditEvent(String id,String action,String actor,String resource,String severity,String message,String timestamp) {}
  public record Overview(int deployments,int healthyServices,int totalServices,int activePipelines,int incidents,double availability,double errorRate,double latency) {}
  public record Gate(String name,String category,String status,String detail,int score) {}
  public record DeploymentDetail(Deployment deployment,List<Gate> gates) {}
  public static String now(){ return Instant.now().toString(); }
}
