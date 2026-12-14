# Part 15: a domain name and HTTPS for order-api (Route 53 and ACM)

Two separate things, kept apart on purpose:

1. **Simulation (moto + AWS CLI)**: `setup-dns-tls.sh` creates a hosted zone, requests an ACM certificate with DNS validation, adds the validation record, adds an alias record to an ALB, and creates an HTTPS listener (with the certificate) and an HTTP listener that redirects. Moto stores the configuration; it serves no DNS, checks no domain and speaks no TLS.
2. **Real lab (Docker + HAProxy + openssl)**: `make-certs.sh` makes a throw-away CA and a certificate for `api.moc-shop.example`; HAProxy terminates TLS in front of the real `order-api`; `try-it.sh` shows what a client sees with a good certificate, an untrusted issuer, a wrong name, a plain HTTP request and the days left on the certificate. The local CA is not ACM and HAProxy is not an ALB. `--resolve` replaces DNS.

No real AWS account and no real domain are used (`moc-shop.example` is a reserved example name).

## Run

```sh
# 1. the simulation
docker compose up -d moto
docker compose --profile setup run --rm setup
docker compose down -v

# 2. the real lab (builds the image from ../05-docker-multi-stage, a few minutes the first time; needs openssl and curl)
bash try-it.sh
docker compose --profile lab down -v && rm -rf certs
```

Output of the simulation: `setup-output.txt`. Output of the lab: `sample-output.txt`.
