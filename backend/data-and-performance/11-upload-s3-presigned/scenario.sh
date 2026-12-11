#!/bin/sh
# Run after `docker compose up -d` has finished and the app has started. Needs curl.
APP=http://localhost:8084
json() { sed "s/.*\"$1\":\"\([^\"]*\)\".*/\1/"; }   # get the value of one string field of a flat JSON
status() { curl -s -o /dev/null -w "%{http_code}" "$@"; }   # print only the HTTP status
printf 'pretend these are the bytes of a JPEG image' > /tmp/item.jpg

echo "=== 1. Ask for an upload URL (valid for 60 seconds, type image/jpeg) ==="
R=$(curl -s -X POST "$APP/api/images/upload-url?type=image/jpeg&seconds=60")
KEY=$(echo "$R" | json key); URL=$(echo "$R" | json url | sed 's/\\u0026/\&/g')
echo "object key: $KEY"
echo "the URL starts with: $(echo "$URL" | cut -d'?' -f1)"
echo "parameters in the URL: $(echo "$URL" | cut -d'?' -f2 | tr '&' '\n' | cut -d= -f1 | tr '\n' ' ')"

echo
echo "=== 2. Upload the image straight to the file store with that URL (not through the application) ==="
echo "PUT with the right type: HTTP $(status -X PUT -H "Content-Type: image/jpeg" --data-binary @/tmp/item.jpg "$URL")"

echo
echo "=== 3. View the image: the bucket is private, only a presigned URL can view it ==="
echo "GET without a signature: HTTP $(status "http://localhost:8333/moc-item-images/$KEY")"
V=$(curl -s "$APP/api/images/view-url?key=$KEY&seconds=60" | json url | sed 's/\\u0026/\&/g')
echo "GET with a presigned URL: HTTP $(curl -s -o /tmp/downloaded.jpg -w "%{http_code}" "$V")"
cmp -s /tmp/item.jpg /tmp/downloaded.jpg && echo "the downloaded content is identical to the uploaded file"

echo
echo "=== 4. The wrong ways are rejected ==="
echo "change the content type (image/png instead of image/jpeg): HTTP $(status -X PUT -H "Content-Type: image/png" --data-binary @/tmp/item.jpg "$URL")"
OTHER=$(echo "$URL" | sed "s#item-images/[^?]*#item-images/other.jpg#")
echo "change the object name in the URL: HTTP $(status -X PUT -H "Content-Type: image/jpeg" --data-binary @/tmp/item.jpg "$OTHER")"
R2=$(curl -s -X POST "$APP/api/images/upload-url?type=image/jpeg&seconds=2")
U2=$(echo "$R2" | json url | sed 's/\\u0026/\&/g')
sleep 4
echo "expired URL (valid for 2 seconds, waited 4 seconds): HTTP $(status -X PUT -H "Content-Type: image/jpeg" --data-binary @/tmp/item.jpg "$U2")"
