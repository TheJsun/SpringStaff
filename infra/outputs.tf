output "public_ip" {
  value = aws_instance.springstaff.public_ip
}

output "github-deploy-arn" {
  value = aws_iam_role.springstaff-github-deploy.arn
}

output "ec2-instance-id" {
  value = aws_instance.springstaff.id
}