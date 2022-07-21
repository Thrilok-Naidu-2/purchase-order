# List required Alerts->conditions/widgets
locals {

  alerts = {

    "Missing Idocs in ${var.service}" = {
      title = "Missing Idocs in ${var.service}"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' AND message LIKE '%IDocs missing:%' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "grp-esdataservcies@mnscorp.onmicrosoft.com"
      }
    }

  }

}
