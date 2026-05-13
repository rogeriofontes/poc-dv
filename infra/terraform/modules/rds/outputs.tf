output "db_endpoint" {
  value = split(":", aws_db_instance.main.endpoint)[0]
}

output "db_port" {
  value = aws_db_instance.main.port
}

output "db_security_group_id" {
  value = aws_security_group.rds.id
}
