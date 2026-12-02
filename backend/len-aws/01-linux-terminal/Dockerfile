# Một "máy chủ Linux" dùng một lần để thử lệnh: Ubuntu + JDK 25, chạy bằng người dùng thường (không phải root)
FROM eclipse-temurin:25-jdk
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl iproute2 less \
 && rm -rf /var/lib/apt/lists/* \
 && useradd --create-home --shell /bin/bash moc
USER moc
WORKDIR /home/moc
COPY --chown=moc:moc ung-dung/ moc-app/
CMD ["bash"]
