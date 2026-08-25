package delivery.production

default allow = false
allow if {
  input.security.critical_vulnerabilities == 0
  input.tests.pass_rate >= 0.95
  input.slo.error_rate < 1
  input.approval == true
}
