data "aws_iam_policy_document" "lambda_assume_role" {
  statement {
    effect  = "Allow"
    actions = ["sts:AssumeRole"]

    principals {
      type        = "Service"
      identifiers = ["lambda.amazonaws.com"]
    }
  }
}


resource "aws_iam_role" "springstaff-validate-upload-role" {
  name               = "springstaff-lambda-role-tf"
  assume_role_policy = data.aws_iam_policy_document.lambda_assume_role.json
}

resource "aws_iam_role_policy_attachment" "lambda_logs" {
  role       = aws_iam_role.springstaff-validate-upload-role.name
  policy_arn = "arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole"
}

resource "aws_iam_role_policy" "springstaff-lambda-role-policy" {
  name = "springstaff-lambda-policy"
  role = aws_iam_role.springstaff-validate-upload-role.id
  policy = jsonencode({
    "Version" = "2012-10-17",
    "Statement" = [
      {
        "Effect" = "Allow",
        "Action" = [
          "s3:GetObject", "s3:PutObjectTagging", "s3:DeleteObject"
        ],
        "Resource" = "${aws_s3_bucket.files.arn}/employees/*"
      },
      {
        "Effect"   = "Allow",
        "Action"   = ["s3:PutObject"],
        "Resource" = "${aws_s3_bucket.files.arn}/quarantine/*"
      }
    ]
  })
}

data "archive_file" "springstaff-zip-archive" {
  type        = "zip"
  source_dir  = "${path.module}/../lambda/validate_upload"
  output_path = "${path.module}/build/validate_upload.zip"
}

resource "aws_cloudwatch_log_group" "springstaff-cloudwatch-logs" {
  name = "/aws/lambda/springstaff-validate-upload"
  retention_in_days = 14
}

resource "aws_lambda_function" "springstaff-validate-upload" {
    function_name = "springstaff-validate-upload"
    role = aws_iam_role.springstaff-validate-upload-role.arn
    runtime = "python3.12"
    handler = "handler.handler"
    filename = data.archive_file.springstaff-zip-archive.output_path
    source_code_hash = data.archive_file.springstaff-zip-archive.output_base64sha256
    architectures = ["arm64"]
    memory_size = 128
    timeout = 10
    depends_on = [aws_cloudwatch_log_group.springstaff-cloudwatch-logs]
}