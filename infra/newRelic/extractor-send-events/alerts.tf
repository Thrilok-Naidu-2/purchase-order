# List required Alerts->conditions/widgets
locals {

  alerts = {

    "Missing ${var.service}  Info" = {
      title = "Missing ${var.service} Info"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='WARN' AND message LIKE '%Failing attribute%' SINCE 1 day ago TIMESERIES"
    }
    "ERROR at ${var.service}" = {
      title = "ERROR at ${var.service}"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
      threshold = 5
      threshold_duration = 120
    }

  }

}
