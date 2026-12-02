# Một máy Linux dùng một lần để thử Git làm việc nhóm: Ubuntu + Git, chạy bằng người dùng thường
FROM eclipse-temurin:25-jdk
RUN apt-get update \
 && apt-get install -y --no-install-recommends git \
 && rm -rf /var/lib/apt/lists/* \
 && useradd --create-home --shell /bin/bash moc
USER moc
WORKDIR /home/moc
COPY --chown=moc:moc kich-ban.sh /home/moc/kich-ban.sh
CMD ["bash", "/home/moc/kich-ban.sh"]
