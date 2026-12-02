resource "aws_cloudwatch_log_group" "app" {
  name              = "/springstaff/app"
  retention_in_days = 14
}

resource "aws_cloudwatch_log_metric_filter" "filter" {
  log_group_name = aws_cloudwatch_log_group.app.name
  pattern        = "ERROR"
  name           = "springstaff-metric-filter"

  metric_transformation {
    name          = "AppErrors"
    namespace     = "SpringStaff"
    value         = "1"
    default_value = "0"
  }
}