data "pagerduty_vendor" "newrelic" {
  name = "New Relic"
}

resource "pagerduty_service_integration" "newrelic-web" {
  name    = "purchase-order WebService New Relic Channel"
  service = pagerduty_service.purchase-order-service-web.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-ext" {
  name    = "purchase-order Extractor New Relic Channel"
  service = pagerduty_service.purchase-order-service-ext.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-dex" {
  name    = "purchase-order DataExtract New Relic Channel"
  service = pagerduty_service.purchase-order-service-dex.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-jms" {
  name    = "purchase-order JMSBridge New Relic Channel"
  service = pagerduty_service.purchase-order-service-jms.id
  vendor  = data.pagerduty_vendor.newrelic.id
}
