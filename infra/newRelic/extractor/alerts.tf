# List required Alerts->conditions/widgets
locals {

  alerts = {

    "Missing ${var.service}  Info" = {
      title = "Missing ${var.service} Info"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='WARN' AND message LIKE '%Failing attribute%' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "jira"
      }
    }
    "ERROR at Extractor" = {
      title = "ERROR at Extractor"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "grp-esdataservcies@mnscorp.onmicrosoft.com"
      }
    }

  }

}
