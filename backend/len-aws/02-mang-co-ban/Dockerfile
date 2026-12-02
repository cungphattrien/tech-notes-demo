# Một máy Linux dùng một lần để thử mạng: Ubuntu + JDK 25 cùng các công cụ mạng (curl, dig, openssl, socat, tcpdump, iptables)
FROM eclipse-temurin:25-jdk
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl iproute2 dnsutils openssl socat tcpdump iptables netcat-openbsd less \
 && rm -rf /var/lib/apt/lists/* \
 && useradd --create-home --shell /bin/bash moc
COPY --chown=moc:moc ung-dung/ /home/moc/moc-app/
COPY kich-ban/ /kich-ban/
WORKDIR /home/moc
