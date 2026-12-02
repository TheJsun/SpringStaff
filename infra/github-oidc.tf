resource "aws_iam_openid_connect_provider" "github" {
  url = "https://token.actions.githubusercontent.com"

  client_id_list = ["sts.amazonaws.com"]
}

data "aws_iam_policy_document" "github_trust" {
  statement {
    actions = ["sts:AssumeRoleWithWebIdentity"]
    principals {
      type        = "Federated"
      identifiers = [aws_iam_openid_connect_provider.github.arn]
    }
    condition {
      test     = "StringEquals"
      variable = "token.actions.githubusercontent.com:aud"
      values   = ["sts.amazonaws.com"]
    }
    condition {
      test     = "StringEquals"
      variable = "token.actions.githubusercontent.com:sub"
      values   = ["repo:TheJsun/SpringStaff:ref:refs/heads/main"]
    }
  }
}

resource "aws_iam_role" "springstaff-github-deploy" {
  name               = "springstaff-github-deploy"
  assume_role_policy = data.aws_iam_policy_document.github_trust.json
}

resource "aws_iam_role_policy" "springstaff-github-deploy-policy" {
  name = "springstaff-github-policy"
  role = aws_iam_role.springstaff-github-deploy.id
  policy = jsonencode({
    "Version" = "2012-10-17",
    "Statement" = [
      {
        "Effect" = "Allow",
        "Action" = [
          "ssm:SendCommand",
        ],
        "Resource" = [aws_instance.springstaff.arn, "arn:aws:ssm:${var.region}::document/AWS-RunShellScript"]
      },
      {
        "Effect"   = "Allow",
        "Action"   = ["ssm:GetCommandInvocation"],
        "Resource" = "*"
      }
    ]
  })
}