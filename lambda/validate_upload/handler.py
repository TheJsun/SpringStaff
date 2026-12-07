import urllib.parse
import boto3

s3 = boto3.client("s3")
MAX_BYTES = 10 * 1024 * 1024

CONTENT_TYPE_SIGNATURES = {
    "application/pdf": b"%PDF-",
    "image/png": b"\x89PNG\r\n\x1a\n",
    "image/jpeg": b"\xff\xd8\xff",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document": b"PK\x03\x04"
}

def handler(event, context):
    for record in event["Records"]:
        bucket = record["s3"]["bucket"]["name"]
        key = urllib.parse.unquote_plus(record["s3"]["object"]["key"])
        size = record["s3"]["object"]["size"]

        response = s3.get_object(Bucket=bucket, Key=key, Range="bytes=0-7")
        first = response["Body"].read()
        content_type = response["ContentType"]
        ok = content_type in CONTENT_TYPE_SIGNATURES and first.startswith(CONTENT_TYPE_SIGNATURES[content_type]) and size <= MAX_BYTES
        print({"key": key, "size": size, "ok": ok, "content_type": content_type})

        if ok:
            s3.put_object_tagging(
                Bucket=bucket, Key=key,
                Tagging={"TagSet": [{"Key": "scan", "Value": "clean"}]},
            )
        else:
            s3.copy_object(
                Bucket=bucket, Key=f"quarantine/{key}",
                CopySource={"Bucket": bucket, "Key": key},
            )
            s3.delete_object(Bucket=bucket, Key=key)

