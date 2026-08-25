package devsecops.production

# Production Kubernetes workloads must not run privileged.
deny[msg] {
  input.kind == "Deployment"
  c := input.spec.template.spec.containers[_]
  c.securityContext.privileged == true
  msg := sprintf("container %q must not run privileged", [c.name])
}

# Containers must not allow privilege escalation.
deny[msg] {
  input.kind == "Deployment"
  c := input.spec.template.spec.containers[_]
  c.securityContext.allowPrivilegeEscalation != false
  msg := sprintf("container %q must disable privilege escalation", [c.name])
}

# Production containers must drop Linux capabilities.
deny[msg] {
  input.kind == "Deployment"
  c := input.spec.template.spec.containers[_]
  not c.securityContext.capabilities.drop
  msg := sprintf("container %q must drop Linux capabilities", [c.name])
}

# Production pods must use RuntimeDefault seccomp.
deny[msg] {
  input.kind == "Deployment"
  input.spec.template.spec.securityContext.seccompProfile.type != "RuntimeDefault"
  msg := "pod must use RuntimeDefault seccomp profile"
}

# Production pods must run as non-root.
deny[msg] {
  input.kind == "Deployment"
  input.spec.template.spec.securityContext.runAsNonRoot != true
  msg := "pod must enforce runAsNonRoot"
}
