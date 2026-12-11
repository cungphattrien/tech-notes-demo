# A throwaway Linux machine to try Git teamwork: Ubuntu + Git, run by a normal user
FROM eclipse-temurin:25-jdk
RUN apt-get update \
 && apt-get install -y --no-install-recommends git \
 && rm -rf /var/lib/apt/lists/* \
 && useradd --create-home --shell /bin/bash moc
USER moc
WORKDIR /home/moc
COPY --chown=moc:moc scenario.sh /home/moc/scenario.sh
CMD ["bash", "/home/moc/scenario.sh"]
