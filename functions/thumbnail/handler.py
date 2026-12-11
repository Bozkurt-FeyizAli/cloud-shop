"""AWS Lambda: make a thumbnail when a product image is uploaded.

Trigger: S3 "ObjectCreated" events for keys under uploads/ (configured in Terraform).
Output:  a JPEG of at most THUMB_SIZE x THUMB_SIZE pixels under thumbs/, same path, .jpg.

    uploads/products/7/3f2a.png  ->  thumbs/products/7/3f2a.jpg

The API derives the same thumbnail key, so no callback from AWS to Azure is needed.
"""
import io
import json
import os
import urllib.parse

import boto3
from PIL import Image, ImageOps

THUMB_SIZE = int(os.environ.get("THUMB_SIZE", "320"))
MAX_BYTES = 10 * 1024 * 1024  # ignore anything larger than 10 MB

_s3 = None


def s3():
    global _s3
    if _s3 is None:
        _s3 = boto3.client("s3")
    return _s3


def thumb_key(key: str) -> str:
    """uploads/a/b.png -> thumbs/a/b.jpg"""
    if not key.startswith("uploads/"):
        raise ValueError(f"not an upload key: {key}")
    base, _ = os.path.splitext(key[len("uploads/"):])
    return f"thumbs/{base}.jpg"


def make_thumbnail(data: bytes, size: int = THUMB_SIZE) -> bytes:
    img = Image.open(io.BytesIO(data))
    img = ImageOps.exif_transpose(img)  # respect phone camera rotation
    img.thumbnail((size, size))
    if img.mode not in ("RGB", "L"):
        img = img.convert("RGB")  # JPEG has no alpha channel
    out = io.BytesIO()
    img.save(out, format="JPEG", quality=85, optimize=True)
    return out.getvalue()


def handler(event, context):
    results = []
    for record in event.get("Records", []):
        bucket = record["s3"]["bucket"]["name"]
        key = urllib.parse.unquote_plus(record["s3"]["object"]["key"])
        size = record["s3"]["object"].get("size", 0)

        if not key.startswith("uploads/"):
            continue
        if size > MAX_BYTES:
            print(json.dumps({"event": "skipped_too_large", "key": key, "size": size}))
            continue

        original = s3().get_object(Bucket=bucket, Key=key)["Body"].read()
        thumb = make_thumbnail(original)
        target = thumb_key(key)
        s3().put_object(Bucket=bucket, Key=target, Body=thumb, ContentType="image/jpeg")

        # One JSON line per image: easy to find in CloudWatch Logs during the demo.
        print(json.dumps({"event": "thumbnail_created", "source": key, "thumbnail": target,
                          "original_bytes": len(original), "thumbnail_bytes": len(thumb)}))
        results.append(target)
    return {"thumbnails": results}
