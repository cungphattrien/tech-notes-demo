# A throwaway Linux machine to try the network: Ubuntu + JDK 25 with the network tools (curl, dig, openssl, socat, tcpdump, iptables)
FROM eclipse-temurin:25-jdk
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl iproute2 dnsutils openssl socat tcpdump iptables netcat-openbsd less \
 && rm -rf /var/lib/apt/lists/* \
 && useradd --create-home --shell /bin/bash moc
COPY --chown=moc:moc app/ /home/moc/moc-app/
COPY scripts/ /scripts/
WORKDIR /home/moc
