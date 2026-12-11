# A throwaway "Linux server" to try commands: Ubuntu + JDK 25, run by a normal user (not root)
FROM eclipse-temurin:25-jdk
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl iproute2 less \
 && rm -rf /var/lib/apt/lists/* \
 && useradd --create-home --shell /bin/bash moc
USER moc
WORKDIR /home/moc
COPY --chown=moc:moc app/ moc-app/
CMD ["bash"]
