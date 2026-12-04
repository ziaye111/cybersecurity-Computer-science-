import json
from django.conf import settings
from django.http import FileResponse
from django.shortcuts import render
from django.urls import path, re_path

def home(request):
    with (settings.BASE_DIR / "reviews.json").open(encoding="utf-8") as file:
        reviews = [entry for entry in json.load(file) if entry["rating"] == 5]
    return render(request, "index.html", {"reviews": reviews})

def asset(request, filename):
    return FileResponse((settings.BASE_DIR / "site" / filename).open("rb"))

def photo(request, filename):
    return FileResponse((settings.BASE_DIR / "Photos" / filename).open("rb"), content_type="image/jpeg")

urlpatterns = [
    path("", home),
    re_path(r"^(?P<filename>theme\.css|workshop\.js)$", asset),
    re_path(r"^photos/(?P<filename>workshop-(?:0[1-9]|1[0-9]|2[01])\.jpg)$", photo),
]
