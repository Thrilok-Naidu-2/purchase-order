
data "pagerduty_escalation_policy" "escalation_policy" {
  name = "ES Escalation Policy"
}

resource "pagerduty_service" "purchase-order-service-web" {
  name                    = var.purchase-order-service-web-service
  description             = "A restful web app written in Spring Boot for exposing purchase-order-service domain and deployed in k8s"
  acknowledgement_timeout = 400
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "purchase-order-service-dex" {
  name                    = var.purchase-order-service-dex-service
  description             = "A restful web app for purchase-order-service domain deployed in k8s to push filtered database dumps to blobstorage"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}


resource "pagerduty_service" "purchase-order-service-ext" {
  name                    = var.purchase-order-service-ext-service
  description             = "A Spring Boot Kafka consumer to enrich and transform purchase-order-service domain data from SAP with MongoAtlas as backend. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "purchase-order-ext-send-events-service-service" {
  name                    = var.purchase-order-ext-send-events-service
  description             = "A Spring Boot Kafka consumer to enrich and transform purchase-order-service domain data from SAP with MongoAtlas as backend. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}


resource "pagerduty_service" "purchase-order-service-jms" {
  name                    = var.purchase-order-service-jms-service
  description             = "A dumb bridge between a MQ queue (refer dependentService) and a kafka topic"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}


data "pagerduty_business_service" "es-business-service" {
  name = "Enterprise Services"
}

// ext -> web
resource "pagerduty_service_dependency" "serving_supplier_web" {
  dependency {
    dependent_service {
      id   = pagerduty_service.purchase-order-service-web.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.purchase-order-service-ext.id
      type = "service"
    }
  }
}

// ext -> web
resource "pagerduty_service_dependency" "serving_supplier_dex" {
  dependency {
    dependent_service {
      id   = pagerduty_service.purchase-order-service-dex.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.purchase-order-service-ext.id
      type = "service"
    }
  }
}

// ext -> jms bridge
resource "pagerduty_service_dependency" "serving_supplier_ext" {
  dependency {
    dependent_service {
      id   = pagerduty_service.purchase-order-service-ext.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.purchase-order-service-jms.id
      type = "service"
    }
  }
}

// dex -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_01" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.purchase-order-service-dex.id
      type = "service"
    }
  }
}

// web -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_02" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.purchase-order-service-web.id
      type = "service"
    }
  }
}

resource "pagerduty_service_dependency" "serving_end_internal_consumer_01" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.purchase-order-ext-send-events-service-service.id
      type = "service"
    }
  }
}



