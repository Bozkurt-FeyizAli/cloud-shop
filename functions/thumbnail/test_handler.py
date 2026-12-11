"""Local tests (no AWS): python3 -m pytest functions/thumbnail"""
import io

from PIL import Image

import handler


class FakeS3:
    def __init__(self, objects):
        self.objects = dict(objects)

    def get_object(self, Bucket, Key):
        return {"Body": io.BytesIO(self.objects[Key])}

    def put_object(self, Bucket, Key, Body, ContentType):
        assert ContentType == "image/jpeg"
        self.objects[Key] = Body


def png(w, h, mode="RGBA"):
    buf = io.BytesIO()
    Image.new(mode, (w, h), (200, 30, 30, 128) if mode == "RGBA" else (200, 30, 30)).save(buf, format="PNG")
    return buf.getvalue()


def event(key, size=1000):
    return {"Records": [{"s3": {"bucket": {"name": "b"}, "object": {"key": key, "size": size}}}]}


def test_thumb_key():
    assert handler.thumb_key("uploads/products/7/a b.png") == "thumbs/products/7/a b.jpg"


def test_creates_small_jpeg(monkeypatch):
    fake = FakeS3({"uploads/products/1/x.png": png(1200, 800)})
    monkeypatch.setattr(handler, "_s3", fake)
    out = handler.handler(event("uploads/products/1/x.png"), None)
    assert out == {"thumbnails": ["thumbs/products/1/x.jpg"]}
    thumb = Image.open(io.BytesIO(fake.objects["thumbs/products/1/x.jpg"]))
    assert thumb.format == "JPEG" and max(thumb.size) == 320 and thumb.size[0] == 320


def test_ignores_other_prefixes_and_large_files(monkeypatch):
    fake = FakeS3({})
    monkeypatch.setattr(handler, "_s3", fake)
    assert handler.handler(event("thumbs/products/1/x.jpg"), None) == {"thumbnails": []}
    assert handler.handler(event("uploads/big.png", size=50 * 1024 * 1024), None) == {"thumbnails": []}


def test_url_encoded_key(monkeypatch):
    fake = FakeS3({"uploads/products/2/a b.png": png(100, 50, "RGB")})
    monkeypatch.setattr(handler, "_s3", fake)
    assert handler.handler(event("uploads/products/2/a+b.png"), None) == {"thumbnails": ["thumbs/products/2/a b.jpg"]}
